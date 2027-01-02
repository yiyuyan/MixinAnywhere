package cn.ksmcbrigade.ma.events.trackers;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.service.IMixinAuditTrail;

/**
 * To track mixin activities.
 * Only available for mod loaders with ModLauncher mixin service such as the (Neo)Forge mod loader.
 */
public record MixinAuditTrailEvent(Phase phase, IMixinAuditTrail auditTrail, String className, @Nullable String mixinName, @Nullable String generatorName) {
    public enum Phase {
        APPLY,
        POST_PROCESS,
        GENERATE
    }
}
