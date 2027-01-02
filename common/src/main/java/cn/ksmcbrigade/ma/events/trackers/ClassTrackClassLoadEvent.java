package cn.ksmcbrigade.ma.events.trackers;

import cn.ksmcbrigade.ma.trackers.MixinAccessClassTracker;

/**
 * track weather the class loaded or not
 * Only available for mod loaders with ModLauncher mixin service such as the (Neo)Forge mod loader.
 */
@SuppressWarnings("unused")
public class ClassTrackClassLoadEvent {
    private final MixinAccessClassTracker tracker;
    private final String className;

    private boolean loaded;

    public ClassTrackClassLoadEvent(MixinAccessClassTracker tracker, String className,boolean loaded) {
        this.tracker = tracker;
        this.className = className;
        this.loaded = loaded;
    }

    public boolean isLoaded() {
        return loaded;
    }

    public void setLoaded(boolean loaded) {
        this.loaded = loaded;
    }

    public String getClassName() {
        return className;
    }

    public MixinAccessClassTracker getTracker() {
        return tracker;
    }
}
