package cn.ksmcbrigade.ma.extensions;

import cn.ksmcbrigade.ma.events.generators.ClassGenerateEvent;
import com.google.common.eventbus.EventBus;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.transformer.ext.IClassGenerator;

public class MAGenerator implements IClassGenerator {

    public static final Logger LOGGER = LoggerFactory.getLogger(MAGenerator.class);

    public static EventBus EVENT_BUS = new EventBus((exception, context) -> LOGGER.error("Failed in the MAGenerator at subscriber: {} method: {} during invoking the event: {}."
            ,context.getSubscriber()
            ,context.getSubscriberMethod()
            ,context.getEvent()
            ,exception));

    @Override
    public String getName() {
        return MAGenerator.class.getSimpleName();
    }

    /* This allows you to modify only a small number of early/internal classes, or even make no changes at all, for example:
        MixinService (mixin)
        , ClassWriter (asm)
        , EnvType (fabric)
        , AudioFormat (jrt)
    */
    @Override
    public boolean generate(String name, ClassNode classNode) {
        ClassGenerateEvent event = new ClassGenerateEvent(name, classNode);
        EVENT_BUS.post(event);
        return event.isGenerated();
    }
}
