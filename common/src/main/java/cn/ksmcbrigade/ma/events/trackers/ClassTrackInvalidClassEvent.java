package cn.ksmcbrigade.ma.events.trackers;

import cn.ksmcbrigade.ma.trackers.MixinAccessClassTracker;

import java.util.Set;

/**
 * track invalid classes such as mixin classes.
 * Only available for mod loaders with ModLauncher mixin service such as the (Neo)Forge mod loader.
 */
@SuppressWarnings("unused")
public record ClassTrackInvalidClassEvent(MixinAccessClassTracker tracker, String className) {

    public Set<String> getTrackedInvalidClasses() {
        return tracker().getInvalidClasses();
    }
}
