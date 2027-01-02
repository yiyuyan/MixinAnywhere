package cn.ksmcbrigade.ma.events.trackers;

import org.spongepowered.asm.service.IClassTracker;

/**
 * track invalid classes such as mixin classes.
 * Only available for mod loaders with ModLauncher mixin service such as the (Neo)Forge mod loader.
 */
@SuppressWarnings("unused")
public record ClassTrackInvalidClassEvent(IClassTracker tracker, String className) { }
