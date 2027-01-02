package cn.ksmcbrigade.ma.trackers;

import cn.ksmcbrigade.ma.events.trackers.ClassTrackClassLoadEvent;
import cn.ksmcbrigade.ma.events.trackers.ClassTrackInvalidClassEvent;
import cn.ksmcbrigade.ma.platform.Services;
import cn.ksmcbrigade.ma.utils.EventBusUtils;
import cn.ksmcbrigade.ma.utils.MixinInfoUtils;
import cn.ksmcbrigade.ma.utils.ReflectionUtils;
import com.google.common.eventbus.EventBus;
import org.slf4j.Logger;
import org.spongepowered.asm.service.IClassTracker;
import org.spongepowered.asm.service.IMixinService;
import org.spongepowered.asm.service.modlauncher.MixinServiceModLauncher;
import org.spongepowered.asm.service.modlauncher.ModLauncherClassTracker;
import org.spongepowered.asm.service.mojang.MixinServiceLaunchWrapper;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * mixin access feat
 * install a new class tracker for the mixin service to register nothing about the invalid classes to avoid the crash.
 * Only for ModLauncher mod loader such as (Neo)Forge.
 */
public class MixinAccessClassTracker extends ModLauncherClassTracker{

    public static final Logger LOGGER = EventBusUtils.createLogger();

    public static EventBus EVENT_BUS = EventBusUtils.create(LOGGER);

    private final Set<String> trackedInvalidClasses = new HashSet<>();

    /**
     * Install the class tracker except fabric because of the fabric's class tracker won't register any invalid classes.
     */
    public static void install(){
        IMixinService service = MixinInfoUtils.getMixinService();
        IClassTracker tracker = Services.PLATFORM.getClassTracker(new MixinAccessClassTracker());
        if (service instanceof MixinServiceLaunchWrapper wrapper) {
            LOGGER.debug("what?");
            LOGGER.error("Failed to install mixin access class tracker because the mixin service is {}", wrapper);
        } else if (service instanceof MixinServiceModLauncher mixinServiceModLauncher) {
            ReflectionUtils.setFieldValue(mixinServiceModLauncher, "classTracker", tracker);
            LOGGER.info("Installed {} into the ModLauncherMixinService for mixin service: {}", MixinAccessClassTracker.class.getSimpleName(), service);
        }
        else if(!Services.PLATFORM.isFabric()){
            LOGGER.warn("Trying install classTracker directly.");
            try {
                ReflectionUtils.setFieldValue(service, "classTracker", tracker);
                LOGGER.info("Installed {}(modified) for mixin service: {}", tracker, service);
            } catch (Exception e) {
                LOGGER.error("Failed to install the mixin access class tracker.This may case problems.",e);
            }
        }
    }

    public Set<String> getInvalidClasses() {
        return this.trackedInvalidClasses;
    }

    /**
     * Gets loaded classes inside the ModLauncherClassTracker through reflection.
     *
     * @return the loaded classes
     */
    @SuppressWarnings({"unchecked", "unused"})
    public Set<String> getLoadedClasses() {
        Set<String> sets = ReflectionUtils.getFieldValue(ModLauncherClassTracker.class,this,"loadedClasses",Set.class);
        if(sets==null){
            LOGGER.warn("No loaded classes!");
            return Collections.emptySet();
        }
        else{
            return sets;
        }
    }

    @Override
    public void registerInvalidClass(String className) {
        synchronized (this.trackedInvalidClasses) {
            this.trackedInvalidClasses.add(className);
        }

        EVENT_BUS.post(new ClassTrackInvalidClassEvent(this,className));
    }

    @Override
    public boolean isClassLoaded(String className) {
        ClassTrackClassLoadEvent event = new ClassTrackClassLoadEvent(this,className,super.isClassLoaded(className));
        EVENT_BUS.post(event);
        return event.isLoaded();
    }
}
