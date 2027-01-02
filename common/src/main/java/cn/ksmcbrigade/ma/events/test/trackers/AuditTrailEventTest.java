package cn.ksmcbrigade.ma.events.test.trackers;

import cn.ksmcbrigade.ma.events.trackers.MixinAuditTrailEvent;
import cn.ksmcbrigade.ma.trackers.MATransformerAuditTrail;
import com.google.common.eventbus.Subscribe;

/**
 * track mixin activities such as mixin apply.
 * only available for (Neo)Forge.
 * In other mod loaders that doesn't use ModLauncherMixinService,the audit trail is null.
 */
public class AuditTrailEventTest {
    @Subscribe
    public void trackMixinActivities(MixinAuditTrailEvent event){
        MATransformerAuditTrail.LOGGER.info("[TEST] [{}] className: {} mixinName: {} generatorName: {}",
                event.phase(),
                event.className(),
                event.mixinName(),
                event.generatorName());
    }
}
