package cn.ksmcbrigade.ma.extensions;

import cn.ksmcbrigade.ma.events.extensions.ExtensionApplyEvent;
import cn.ksmcbrigade.ma.events.extensions.ExtensionExportEvent;
import com.google.common.eventbus.EventBus;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.transformer.ext.IExtension;
import org.spongepowered.asm.mixin.transformer.ext.ITargetClassContext;

/**
 * The type MA extension.
 */
public class MAExtension implements IExtension {

    /**
     * The constant LOGGER.
     */
    public static final Logger LOGGER = LoggerFactory.getLogger(MAExtension.class);

    /**
     * The constant EVENT_BUS.
     */
    public static EventBus EVENT_BUS = new EventBus((exception, context) -> LOGGER.error("Failed in the MAExtension at subscriber: {} method: {} during invoking the event: {}."
            ,context.getSubscriber()
            ,context.getSubscriberMethod()
            ,context.getEvent()
            ,exception));

    @Override
    public boolean checkActive(MixinEnvironment environment) {
        return true;
    }

    @Override
    public void preApply(ITargetClassContext context) {
        EVENT_BUS.post(new ExtensionApplyEvent(ExtensionApplyEvent.Phase.PRE_APPLY,context));
    }

    @Override
    public void postApply(ITargetClassContext context) {
        EVENT_BUS.post(new ExtensionApplyEvent(ExtensionApplyEvent.Phase.POST_APPLY,context));
    }

    @Override
    public void export(MixinEnvironment env, String name, boolean force, ClassNode classNode) {
        EVENT_BUS.post(new ExtensionExportEvent(env,name,force,classNode));
    }
}
