package cn.ksmcbrigade.ma.platform;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.spongepowered.asm.service.IClassTracker;
import org.spongepowered.asm.service.IMixinAuditTrail;

import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class NeoForgeTrackerUtils {

    private static final String FML_CLASS_TRACKER = "net.neoforged.fml.loading.mixin.FMLClassTracker";
    private static final String FML_AUDIT_TRAIL = "net.neoforged.fml.loading.mixin.FMLAuditTrail";
    private static final String DELEGATE_FIELD = "ma$delegate";

    private static final Map<String, Class<?>> GENERATED_CLASSES = new HashMap<>();

    private NeoForgeTrackerUtils() {
    }

    public static IClassTracker processClassTracker(IClassTracker classTracker) {
        if (classTracker == null) return null;
        return (IClassTracker) process(classTracker, IClassTracker.class, FML_CLASS_TRACKER);
    }

    public static IMixinAuditTrail processAuditTrail(IMixinAuditTrail auditTrail) {
        if (auditTrail == null) return null;
        return (IMixinAuditTrail) process(auditTrail, IMixinAuditTrail.class, FML_AUDIT_TRAIL);
    }

    private static Object process(Object delegate, Class<?> serviceInterface, String baseClassName) {
        try {
            Class<?> baseClass = Class.forName(baseClassName);
            if (baseClass.isInstance(delegate)) {
                return delegate;
            }
            String key = baseClassName + '#' + delegate.getClass().getName();
            Class<?> generatedClass;
            synchronized (GENERATED_CLASSES) {
                generatedClass = GENERATED_CLASSES.get(key);
                if (generatedClass == null) {
                    generatedClass = generateClass(baseClass, delegate.getClass(), serviceInterface);
                    GENERATED_CLASSES.put(key, generatedClass);
                }
            }
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(baseClass, MethodHandles.lookup());
            MethodHandle constructor = lookup.findConstructor(
                    generatedClass, MethodType.methodType(void.class, serviceInterface));
            return constructor.invoke(delegate);
        } catch (Throwable e) {
            throw new RuntimeException("Failed to generate the FML " + serviceInterface.getSimpleName()
                    + " for " + delegate.getClass().getName(), e);
        }
    }

    private static Class<?> generateClass(Class<?> baseClass, Class<?> sourceClass, Class<?> serviceInterface) throws Exception {
        String baseInternal = Type.getInternalName(baseClass);
        String generatedInternal = baseInternal.substring(0, baseInternal.lastIndexOf('/') + 1)
                + "MAGenerated" + baseClass.getSimpleName() + "_"
                + Integer.toUnsignedString(sourceClass.getName().hashCode(), 36);

        ClassNode node = readClassNode(sourceClass);
        List<MethodNode> sourceMethods = node.methods;

        // Keep the template generated from the given class, but move it into the FML package
        // and make it inherit from the FML base class instead of the Mixin base class.
        node.name = generatedInternal;
        node.superName = baseInternal;
        node.access = Opcodes.ACC_PUBLIC | Opcodes.ACC_SUPER;
        node.interfaces = new ArrayList<>();
        node.signature = null;
        node.sourceFile = null;
        node.sourceDebug = null;
        node.module = null;
        node.outerClass = null;
        node.innerClasses = new ArrayList<>();
        node.nestHostClass = null;
        node.nestMembers = null;
        node.permittedSubclasses = new ArrayList<>();
        node.visibleAnnotations = null;
        node.invisibleAnnotations = null;
        node.visibleTypeAnnotations = null;
        node.invisibleTypeAnnotations = null;
        node.attrs = null;
        node.recordComponents = null;
        node.fields = new ArrayList<>();
        node.methods = new ArrayList<>();

        String apiInternal = Type.getInternalName(serviceInterface);
        String delegateDesc = Type.getDescriptor(serviceInterface);

        node.fields.add(new FieldNode(
                Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL, DELEGATE_FIELD, delegateDesc, null, null));

        node.methods.add(createConstructor(generatedInternal, baseInternal, delegateDesc));

        Set<String> apiMethods = getInterfaceMethods(serviceInterface);
        Set<String> baseMethods = getOverridableMethods(baseClass);
        Set<String> written = new HashSet<>();
        for (MethodNode sourceMethod : sourceMethods) {
            if (sourceMethod.name.startsWith("<")) continue;
            if ((sourceMethod.access & (Opcodes.ACC_STATIC | Opcodes.ACC_ABSTRACT | Opcodes.ACC_PRIVATE)) != 0) {
                continue;
            }
            String id = sourceMethod.name + sourceMethod.desc;
            if (!apiMethods.contains(id) || !written.add(id)) {
                continue;
            }
            node.methods.add(createForwarder(generatedInternal, baseInternal, apiInternal, delegateDesc,
                    sourceMethod, baseMethods.contains(id)));
        }

        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        byte[] bytes = writer.toByteArray();

        MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(baseClass, MethodHandles.lookup());
        return lookup.defineClass(bytes);
    }

    private static MethodNode createConstructor(String generatedInternal, String baseInternal, String delegateDesc) {
        MethodNode constructor = new MethodNode(Opcodes.ACC_PUBLIC, "<init>", "(" + delegateDesc + ")V", null, null);
        InsnList code = constructor.instructions;
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, baseInternal, "<init>", "()V", false));
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new VarInsnNode(Opcodes.ALOAD, 1));
        code.add(new FieldInsnNode(Opcodes.PUTFIELD, generatedInternal, DELEGATE_FIELD, delegateDesc));
        code.add(new InsnNode(Opcodes.RETURN));
        constructor.maxStack = 0;
        constructor.maxLocals = 0;
        return constructor;
    }

    private static MethodNode createForwarder(String generatedInternal, String baseInternal, String apiInternal,
                                              String delegateDesc, MethodNode sourceMethod, boolean hasBaseMethod) {
        MethodNode forwarder = new MethodNode(
                Opcodes.ACC_PUBLIC, sourceMethod.name, sourceMethod.desc, null, null);
        Type[] arguments = Type.getArgumentTypes(sourceMethod.desc);
        Type returnType = Type.getReturnType(sourceMethod.desc);
        InsnList code = forwarder.instructions;

        // Preserve the FML base class behavior for void hooks (e.g. FML's own audit/class tracking).
        if (returnType.getSort() == Type.VOID && hasBaseMethod) {
            code.add(new VarInsnNode(Opcodes.ALOAD, 0));
            addArgumentLoads(code, arguments);
            code.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, baseInternal,
                    sourceMethod.name, sourceMethod.desc, false));
        }

        // Delegate to the given tracker/trail so its behavior (and its events) stay unchanged.
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new FieldInsnNode(Opcodes.GETFIELD, generatedInternal, DELEGATE_FIELD, delegateDesc));
        addArgumentLoads(code, arguments);
        code.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE, apiInternal,
                sourceMethod.name, sourceMethod.desc, true));
        code.add(new InsnNode(returnType.getOpcode(Opcodes.IRETURN)));
        forwarder.maxStack = 0;
        forwarder.maxLocals = 0;
        return forwarder;
    }

    private static void addArgumentLoads(InsnList code, Type[] arguments) {
        int slot = 1;
        for (Type argument : arguments) {
            code.add(new VarInsnNode(argument.getOpcode(Opcodes.ILOAD), slot));
            slot += argument.getSize();
        }
    }

    private static ClassNode readClassNode(Class<?> clazz) throws IOException {
        String resource = "/" + clazz.getName().replace('.', '/') + ".class";
        try (InputStream in = clazz.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IOException("Cannot find class bytes for " + clazz.getName());
            }
            ClassNode node = new ClassNode();
            new ClassReader(in).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            return node;
        }
    }

    private static Set<String> getInterfaceMethods(Class<?> serviceInterface) {
        Set<String> methods = new HashSet<>();
        for (Method method : serviceInterface.getMethods()) {
            if (Modifier.isStatic(method.getModifiers())) continue;
            methods.add(method.getName() + Type.getMethodDescriptor(method));
        }
        return methods;
    }

    private static Set<String> getOverridableMethods(Class<?> baseClass) {
        Set<String> methods = new HashSet<>();
        for (Class<?> clazz = baseClass; clazz != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
            for (Method method : clazz.getDeclaredMethods()) {
                int modifiers = method.getModifiers();
                if (Modifier.isStatic(modifiers) || Modifier.isPrivate(modifiers)
                        || Modifier.isAbstract(modifiers) || method.isBridge()) {
                    continue;
                }
                methods.add(method.getName() + Type.getMethodDescriptor(method));
            }
        }
        return methods;
    }
}
