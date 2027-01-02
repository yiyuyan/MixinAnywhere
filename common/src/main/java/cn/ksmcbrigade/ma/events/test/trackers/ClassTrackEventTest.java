package cn.ksmcbrigade.ma.events.test.trackers;

import cn.ksmcbrigade.ma.events.trackers.ClassTrackClassLoadEvent;
import cn.ksmcbrigade.ma.events.trackers.ClassTrackInvalidClassEvent;
import cn.ksmcbrigade.ma.trackers.MixinAccessClassTracker;
import com.google.common.eventbus.Subscribe;

/**
 * track mixin classes.
 * only available for (Neo)Forge.
 * In other mod loaders that doesn't use ModLauncherMixinService,the class tracker is null.
 */
public class ClassTrackEventTest {
    @Subscribe
    public void trackMixinClasses(ClassTrackInvalidClassEvent event){
        if(!event.className().startsWith("cn.ksmcbrigade.ma")) return;
        MixinAccessClassTracker.LOGGER.info("[TEST] invalid class: {}",event.className());
    }

    @Subscribe
    public void trackLoadedClasses(ClassTrackClassLoadEvent event){
        if(!event.getClassName().startsWith("cn.ksmcbrigade.ma")) return;
        MixinAccessClassTracker.LOGGER.info("[TEST] class loaded: {}",event.getClassName());
    }
}
