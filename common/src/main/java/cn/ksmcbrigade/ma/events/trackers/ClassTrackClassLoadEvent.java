package cn.ksmcbrigade.ma.events.trackers;

import org.spongepowered.asm.service.IClassTracker;

/**
 * track weather the class loaded or not
 * Only available for mod loaders with ModLauncher mixin service such as the (Neo)Forge mod loader.
 */
@SuppressWarnings("unused")
public class ClassTrackClassLoadEvent {
    private final IClassTracker tracker;
    private final String className;

    private boolean loaded;

    public ClassTrackClassLoadEvent(IClassTracker tracker, String className,boolean loaded) {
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

    public IClassTracker getTracker() {
        return tracker;
    }
}
