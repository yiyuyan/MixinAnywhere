package cn.ksmcbrigade.ma.events.test;

import cn.ksmcbrigade.ma.events.generators.ClassGenerateEvent;
import cn.ksmcbrigade.ma.extensions.MAGenerator;
import com.google.common.eventbus.Subscribe;
import org.jetbrains.annotations.NotNull;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Simple Tests for the ClassGenerateEvent
 *
 * In most cases,only available in Fabric
 * For (Neo)Forge, please use the CoreMod/SPI such as
 * ITransformationService(maybe outdated)
 * , ClassProcessor
 */
public class GeneratorEventTest {

    private static final String TEST_CLASS = "cn.ksmcbrigade.ma.generated.GeneratorEventTestGenerated";

    private static boolean triggered = false;

    /**
     * Generated a new class test when loading the CallbackInfo class.
     *
     * @param event the event
     */
    @Subscribe
    public void onGenerate(ClassGenerateEvent event) {
        if (TEST_CLASS.equals(event.getName())) {
            ClassNode cn = event.getClassNode();
            cn.access = Opcodes.ACC_PUBLIC;

            MethodNode testM = new MethodNode(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
                    "testCG", "()Ljava/lang/String;", null, null);
            testM.instructions.add(new LdcInsnNode("Hello ClassGenerator!"));
            testM.instructions.add(new InsnNode(Opcodes.ARETURN));
            cn.methods.add(testM);

            event.setGenerated();
            MAGenerator.LOGGER.info("--- generated {} methods {} ---", event.getName(), cn.methods.size());
            return;
        }

        if (!triggered && event.getName().endsWith(".CallbackInfo")) {
            triggered = true;
            Thread thread = getThread();
            thread.start();
        }
    }

    /**
     * Gets thread.
     * Must in thread.
     *
     * @return the thread
     */
    public static @NotNull Thread getThread() {
        Thread thread = new Thread(() -> {
            try {
                Class<?> generated = Class.forName(TEST_CLASS, true, GeneratorEventTest.class.getClassLoader());
                Object result = generated.getMethod("testCG").invoke(null);
                MAGenerator.LOGGER.info("Generator test: loaded {}, testCG ret: {}", generated.getName(), result);
            } catch (Throwable t) {
                MAGenerator.LOGGER.error("Failed in invoke the generated method.", t);
            }
        }, "MAGenerator-Test");
        thread.setDaemon(true);
        return thread;
    }
}
