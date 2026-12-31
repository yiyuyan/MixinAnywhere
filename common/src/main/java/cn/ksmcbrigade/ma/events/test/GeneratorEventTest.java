package cn.ksmcbrigade.ma.events.test;

import cn.ksmcbrigade.ma.events.generators.ClassGenerateEvent;
import cn.ksmcbrigade.ma.extensions.MAGenerator;
import com.google.common.eventbus.Subscribe;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.spongepowered.asm.util.Bytecode;

public class GeneratorEventTest {

    private static final String CALLBACK_INFO_INTERNAL =
            "org/spongepowered/asm/mixin/injection/callback/CallbackInfo";

    @Subscribe
    public void onGenerate(ClassGenerateEvent event) {
        if(!event.getName().endsWith("CallbackInfo")) return;

        ClassNode cn = event.getClassNode();
        Bytecode.textify(cn,System.err);

        MAGenerator.LOGGER.info("methods={}", cn.methods.stream()
                .map(m -> m.name + m.desc).toList());

        boolean modified = false;
        boolean foundMethod = false;

        // 2. 找 cancel()V
        for (MethodNode m : cn.methods) {
            if (!"cancel".equals(m.name) || !"()V".equals(m.desc)) {
                continue;
            }
            foundMethod = true;

            for (AbstractInsnNode insn : m.instructions.toArray()) {
                if (insn.getOpcode() != Opcodes.RETURN) {
                    continue;
                }

                InsnList print = new InsnList();
                print.add(new FieldInsnNode(Opcodes.GETSTATIC,
                        "java/lang/System", "out", "Ljava/io/PrintStream;"));
                print.add(new VarInsnNode(Opcodes.ALOAD, 0));
                print.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,
                        CALLBACK_INFO_INTERNAL,
                        "toString", "()Ljava/lang/String;", false));
                print.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,
                        "java/io/PrintStream", "println", "(Ljava/lang/String;)V", false));

                m.instructions.insertBefore(insn, print);
                modified = true;
            }
        }

        if (!foundMethod) {
            MAGenerator.LOGGER.warn(
                    "CallbackInfo matched but cancel()V not found. methods={}",
                    cn.methods.stream().map(m -> m.name + m.desc).toList());
        } else if (!modified) {
            MAGenerator.LOGGER.warn("cancel()V found but no RETURN instruction?");
        }

        MAGenerator.LOGGER.info("--- generated {} ---", event.getName());
        if (modified) {
            event.setGenerated();
        }
    }
}