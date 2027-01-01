package cn.ksmcbrigade.ma.trackers;

import cn.ksmcbrigade.ma.utils.MixinInfoUtils;
import cn.ksmcbrigade.ma.utils.ReflectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.service.IClassTracker;
import org.spongepowered.asm.service.IMixinService;
import org.spongepowered.asm.service.modlauncher.MixinServiceModLauncher;
import org.spongepowered.asm.service.modlauncher.ModLauncherClassTracker;
import org.spongepowered.asm.service.mojang.MixinServiceLaunchWrapper;

public class MixinAccessClassTracker extends ModLauncherClassTracker{

    private static final Logger LOGGER = LoggerFactory.getLogger(MixinAccessClassTracker.class);

    public static void install(){
        IMixinService service = MixinInfoUtils.getMixinService();
        final IClassTracker tracker = service.getClassTracker();
        if(tracker!=null){
            if(service instanceof MixinServiceLaunchWrapper wrapper){
                LOGGER.debug("what?");
                LOGGER.error("Failed to install mixin access class tracker because of the mixin service is {}",wrapper);
            }
            else if(service instanceof MixinServiceModLauncher mixinServiceModLauncher){
                ReflectionUtils.setFieldValue(mixinServiceModLauncher,"classTracker",new MixinAccessClassTracker());
                LOGGER.info("Installed MixinAccessClassTracker for mixin service: {}",mixinServiceModLauncher);
            }
        }
    }

    @Override
    public void registerInvalidClass(String className) {}
}
