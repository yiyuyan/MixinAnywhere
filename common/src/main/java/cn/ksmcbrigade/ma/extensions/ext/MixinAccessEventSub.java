package cn.ksmcbrigade.ma.extensions.ext;

import cn.ksmcbrigade.ma.events.extensions.ExtensionApplyEvent;
import cn.ksmcbrigade.ma.extensions.MAExtension;
import cn.ksmcbrigade.ma.utils.ReflectionUtils;
import com.google.common.eventbus.Subscribe;
import org.jetbrains.annotations.NotNull;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.extensibility.IMixinConfig;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;

import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * mixin access feat
 * it will generate new mixin coprocessor and add it into the mixin processor to avoid crashes about the invalid class when it is loaded first.
 */
public class MixinAccessEventSub {

    private static boolean firstLoad = true;

    @SuppressWarnings("unchecked")
    @Subscribe
    public void onPreApply(ExtensionApplyEvent event) throws Exception {
        if (event.phase() != ExtensionApplyEvent.Phase.POST_APPLY) return;
        if (!firstLoad) return;
        firstLoad = false;

        Class<?> base = Class.forName("org.spongepowered.asm.mixin.transformer.MixinCoprocessor");
        byte[] bytes = generateSubclassBytecode();
        MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(base, MethodHandles.lookup());
        Class<?> sub = lookup.defineClass(bytes);
        Object instance = sub.getDeclaredConstructor().newInstance();

        Object transformerObj = MixinEnvironment.getDefaultEnvironment().getActiveTransformer();
        if (transformerObj instanceof IMixinTransformer transformer) {
            Object mixinProcessor = ReflectionUtils.getFieldValue(transformer, "processor", Object.class);
            ArrayList<Object> coprocessors = ReflectionUtils.getFieldValue(Objects.requireNonNull(mixinProcessor), "coprocessors", ArrayList.class);
            Objects.requireNonNull(coprocessors).add(instance);
            MAExtension.LOGGER.info("Installed the MixinCoprocessor for mixin access: {}", instance);
        } else {
            throw new RuntimeException("Mixin transformer is not an instance of IMixinTransformer.");
        }
    }

    /**
     * It will be copied into MACoprocessorImpl, and renamed to \"mixinProcess\"
     * 0=NONE, 1=TRANSFORMED, 2=PASSTHROUGH_NONE, 3=PASSTHROUGH_TRANSFORMED
     */
    @SuppressWarnings("unused")
    private static int process(String className) {
        Object transformerObj = MixinEnvironment.getDefaultEnvironment().getActiveTransformer();
        if (transformerObj instanceof IMixinTransformer transformer) {
            try {
                Field fieldProcessor = transformer.getClass().getDeclaredField("processor");
                fieldProcessor.setAccessible(true);
                Object mixinProcessor = fieldProcessor.get(transformerObj);

                Field fieldConfigs = mixinProcessor.getClass().getDeclaredField("configs");
                fieldConfigs.setAccessible(true);
                for (Object o : ((List<?>) fieldConfigs.get(mixinProcessor))) {
                    String pkg = ((IMixinConfig) o).getMixinPackage();
                    if (pkg != null && !pkg.isEmpty() && className.startsWith(pkg)) {
                        return 2;
                    }
                }
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException("Failed to get configs or process class node", e);
            }
        } else {
            throw new RuntimeException("Mixin transformer is not an instance of IMixinTransformer.");
        }
        return 0;
    }

    private static byte[] generateSubclassBytecode() throws Exception {
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cw.visit(Opcodes.V21, Opcodes.ACC_PUBLIC,
                "org/spongepowered/asm/mixin/transformer/MACoprocessorImpl", null,
                "org/spongepowered/asm/mixin/transformer/MixinCoprocessor", null);

        // <init>()V
        MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitMethodInsn(Opcodes.INVOKESPECIAL,
                "org/spongepowered/asm/mixin/transformer/MixinCoprocessor",
                "<init>", "()V", false);
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(0, 0);
        mv.visitEnd();

        // getName()
        mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "getName", "()Ljava/lang/String;", null, null);
        mv.visitCode();
        mv.visitLdcInsn("MACoprocessor");
        mv.visitInsn(Opcodes.ARETURN);
        mv.visitMaxs(0, 0);
        mv.visitEnd();

        copyMixinProcess(cw);
        generateAdapter(cw);

        cw.visitEnd();
        return cw.toByteArray();
    }

    private static void copyMixinProcess(ClassWriter cw) throws IOException {
        String selfPath = "/" + MixinAccessEventSub.class.getName().replace('.', '/') + ".class";
        byte[] selfBytes;
        try (InputStream in = MixinAccessEventSub.class.getResourceAsStream(selfPath)) {
            if (in == null) throw new IOException("Cannot find self class bytes: " + selfPath);
            selfBytes = in.readAllBytes();
        }

        ClassNode src = new ClassNode();
        new ClassReader(selfBytes).accept(src, ClassReader.SKIP_DEBUG);

        MethodNode copy = getMethodNode(src, selfPath);
        copy.access = Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC;
        copy.accept(cw);
    }

    private static @NotNull MethodNode getMethodNode(ClassNode src, String selfPath) {
        MethodNode found = null;
        for (MethodNode mn : src.methods) {
            if (mn.name.equals("process") && mn.desc.equals("(Ljava/lang/String;)I")) {
                found = mn;
                break;
            }
        }
        if (found == null) {
            throw new IllegalStateException("Method process(String)I not found in " + selfPath);
        }

        MethodNode copy = new MethodNode(
                Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC,
                "mixinProcess", "(Ljava/lang/String;)I",
                null, null);
        found.accept(copy);
        return copy;
    }

    private static void generateAdapter(ClassWriter cw) {
        MethodVisitor mv = cw.visitMethod(
                Opcodes.ACC_PUBLIC,
                "process",
                "(Ljava/lang/String;Lorg/objectweb/asm/tree/ClassNode;)"
                        + "Lorg/spongepowered/asm/mixin/transformer/MixinCoprocessor$ProcessResult;",
                null, null);
        mv.visitCode();

        // int code = mixinProcess(className)
        mv.visitVarInsn(Opcodes.ALOAD, 1);
        mv.visitMethodInsn(Opcodes.INVOKESTATIC,
                "org/spongepowered/asm/mixin/transformer/MACoprocessorImpl",
                "mixinProcess", "(Ljava/lang/String;)I", false);
        mv.visitVarInsn(Opcodes.ISTORE, 3);

        // passthrough = (code & 2) >> 1
        mv.visitVarInsn(Opcodes.ILOAD, 3);
        mv.visitInsn(Opcodes.ICONST_2);
        mv.visitInsn(Opcodes.IAND);
        mv.visitInsn(Opcodes.ICONST_1);
        mv.visitInsn(Opcodes.ISHR);

        // transformed = code & 1
        mv.visitVarInsn(Opcodes.ILOAD, 3);
        mv.visitInsn(Opcodes.ICONST_1);
        mv.visitInsn(Opcodes.IAND);

        // return ProcessResult.of(passthrough, transformed)
        mv.visitMethodInsn(Opcodes.INVOKESTATIC,
                "org/spongepowered/asm/mixin/transformer/MixinCoprocessor$ProcessResult",
                "of",
                "(ZZ)Lorg/spongepowered/asm/mixin/transformer/MixinCoprocessor$ProcessResult;",
                false);
        mv.visitInsn(Opcodes.ARETURN);

        mv.visitMaxs(0, 0);
        mv.visitEnd();
    }
}