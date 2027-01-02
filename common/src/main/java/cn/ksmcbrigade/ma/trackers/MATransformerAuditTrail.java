package cn.ksmcbrigade.ma.trackers;

import cn.ksmcbrigade.ma.events.trackers.MixinAuditTrailEvent;
import cn.ksmcbrigade.ma.platform.Services;
import cn.ksmcbrigade.ma.utils.EventBusUtils;
import cn.ksmcbrigade.ma.utils.MixinInfoUtils;
import cn.ksmcbrigade.ma.utils.ReflectionUtils;
import com.google.common.eventbus.EventBus;
import org.slf4j.Logger;
import org.spongepowered.asm.service.IMixinAuditTrail;
import org.spongepowered.asm.service.IMixinService;
import org.spongepowered.asm.service.modlauncher.MixinServiceModLauncher;
import org.spongepowered.asm.service.modlauncher.ModLauncherAuditTrail;

/**
 * To track mixin activities.
 * Only for ModLauncher mod loader such as (Neo)Forge.
 */
public class MATransformerAuditTrail extends ModLauncherAuditTrail {

    public static final Logger LOGGER = EventBusUtils.createLogger();

    public static EventBus EVENT_BUS = EventBusUtils.create(LOGGER);

    /**
     * Install tracker for ModLauncherMixinService only.
     * The KnotMixinService(fabric) return nulls directly so we cannot install it.
     */
    public static void install() {
        IMixinService service = MixinInfoUtils.getMixinService();
        IMixinAuditTrail auditTrail = Services.PLATFORM.getAuditTrail(new MATransformerAuditTrail());
        if (service instanceof MixinServiceModLauncher mixinServiceModLauncher) {
            ReflectionUtils.setFieldValue(mixinServiceModLauncher, "auditTrail", auditTrail);
            LOGGER.info("Installed {} into the ModLauncherMixinService for mixin service: {}", MATransformerAuditTrail.class.getSimpleName(), mixinServiceModLauncher);
        }
        else if(!Services.PLATFORM.isFabric()){
            LOGGER.warn("Trying install auditTrail directly.");
            try {
                ReflectionUtils.setFieldValue(service, "auditTrail", auditTrail);
                LOGGER.info("Installed {}(modified) for mixin service: {}", auditTrail, service);
            } catch (Exception e) {
                LOGGER.warn("Failed to install the audit trail tracker.This may case problems.",e);
            }
        }
    }

    @Override
    public void onApply(String className, String mixinName) {
        super.onApply(className, mixinName);
        EVENT_BUS.post(new MixinAuditTrailEvent(MixinAuditTrailEvent.Phase.APPLY,this,className,mixinName,null));
    }

    @Override
    public void onPostProcess(String className) {
        super.onPostProcess(className);
        EVENT_BUS.post(new MixinAuditTrailEvent(MixinAuditTrailEvent.Phase.POST_PROCESS,this,className,null,null));
    }

    @Override
    public void onGenerate(String className, String generatorName) {
        super.onGenerate(className, generatorName);
        EVENT_BUS.post(new MixinAuditTrailEvent(MixinAuditTrailEvent.Phase.GENERATE,this,className,null,generatorName));
    }
}
