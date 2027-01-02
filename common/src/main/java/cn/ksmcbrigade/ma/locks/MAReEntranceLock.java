package cn.ksmcbrigade.ma.locks;

import cn.ksmcbrigade.ma.utils.EventBusUtils;
import cn.ksmcbrigade.ma.utils.MixinInfoUtils;
import cn.ksmcbrigade.ma.utils.ReflectionUtils;
import com.google.common.eventbus.EventBus;
import org.slf4j.Logger;
import org.spongepowered.asm.service.IMixinService;
import org.spongepowered.asm.service.MixinServiceAbstract;
import org.spongepowered.asm.util.ReEntranceLock;

public class MAReEntranceLock extends ReEntranceLock {

    public static final Logger LOGGER = EventBusUtils.createLogger();

    public static EventBus EVENT_BUS = EventBusUtils.create(LOGGER);

    public MAReEntranceLock(int maxDepth) {
        super(maxDepth);
    }

    public static void install(){
        IMixinService service = MixinInfoUtils.getMixinService();
        int maxLockDepth = 1;
        if(service.getReEntranceLock() != null){
            maxLockDepth = service.getReEntranceLock().getMaxDepth();
        }
        ReflectionUtils.setFieldValue(
                MixinServiceAbstract.class.isAssignableFrom(service.getClass())?MixinServiceAbstract.class:service.getClass()
                ,service, "lock", new MAReEntranceLock(maxLockDepth));
        LOGGER.info("Installed {} for mixin service: {}", MAReEntranceLock.class.getSimpleName(), service);
    }
}
