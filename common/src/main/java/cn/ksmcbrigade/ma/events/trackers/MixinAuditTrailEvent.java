package cn.ksmcbrigade.ma.events.trackers;

import cn.ksmcbrigade.ma.trackers.MATransformerAuditTrail;
import org.jetbrains.annotations.Nullable;

/**
 * To track mixin activities.
 * Only available for mod loaders with ModLauncher mixin service such as the (Neo)Forge mod loader.
 */
public record MixinAuditTrailEvent(Phase phase,MATransformerAuditTrail auditTrail, String className, @Nullable String mixinName,@Nullable String generatorName) {
    public enum Phase {
        APPLY,
        POST_PROCESS,
        GENERATE
    }
}
