package cn.ksmcbrigade.ma.locks;

import cn.ksmcbrigade.ma.CommonClass;
import cn.ksmcbrigade.ma.events.locks.LockCheckEvent;
import cn.ksmcbrigade.ma.events.locks.LockDepthEvent;
import cn.ksmcbrigade.ma.events.locks.LockEvent;
import cn.ksmcbrigade.ma.locks.ext.ReloadableMixinClassesEventSub;
import cn.ksmcbrigade.ma.utils.EventBusUtils;
import cn.ksmcbrigade.ma.utils.MixinInfoUtils;
import cn.ksmcbrigade.ma.utils.ReflectionUtils;
import com.google.common.eventbus.EventBus;
import org.slf4j.Logger;
import org.spongepowered.asm.service.IMixinService;
import org.spongepowered.asm.service.MixinServiceAbstract;
import org.spongepowered.asm.util.ReEntranceLock;

/**
 * Custom Re Entrance lock.It is about with the MixinProcessor.
 * If the depth=0,the mixin classes will be reloadable.
 * To enable it,
 * set the system property "ma.reloadableMixinClasses.enable" to true
 * eg: "-Dma.reloadableMixinClasses.enable=true"
 */
@SuppressWarnings("unused")
public class MAReEntranceLock extends ReEntranceLock {

    public static final Logger LOGGER = EventBusUtils.createLogger();

    public static EventBus EVENT_BUS = EventBusUtils.create(LOGGER);

    private static final ReloadableMixinClassesEventSub EVENT_SUB = new ReloadableMixinClassesEventSub();

    public MAReEntranceLock(int maxDepth) {
        super(maxDepth);

        if(Boolean.parseBoolean(System.getProperty("ma.reloadableMixinClasses.enable")) || CommonClass.checkTest()){
            EVENT_BUS.register(EVENT_SUB);
        }
    }

    /**
     * Disable reloadable mixin classes event.
     */
    public static void disableReloadableMixinClasses(){
        try {
            System.setProperty("ma.reloadableMixinClasses.enable", "false");
            EVENT_BUS.unregister(EVENT_SUB);
        } catch (Throwable e) {
            LOGGER.error("Failed to unregister Mixin Classes event: {}", e.getMessage());
        }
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

    @Override
    public int getDepth() {
        LockDepthEvent event = new LockDepthEvent(super.getDepth(), LockDepthEvent.Status.GET_DEPTH);
        EVENT_BUS.post(event);
        return event.getValue();
    }

    @Override
    public int getMaxDepth() {
        LockDepthEvent event = new LockDepthEvent(super.getMaxDepth(), LockDepthEvent.Status.GET_MAX_DEPTH);
        EVENT_BUS.post(event);
        return event.getValue();
    }

    public int setMaxDepth(int maxDepth) {
        ReflectionUtils.setFieldValue(ReEntranceLock.class,this,"maxDepth",maxDepth);
        return getMaxDepth();
    }

    @Override
    public ReEntranceLock pop() {
        LockEvent lockEvent = new LockEvent(false, super::pop, LockEvent.Status.POP);
        EVENT_BUS.post(lockEvent);
        lockEvent.run();
        return this;
    }

    @Override
    public ReEntranceLock push() {
        LockEvent lockEvent = new LockEvent(false, super::push, LockEvent.Status.PUSH);
        EVENT_BUS.post(lockEvent);
        lockEvent.run();
        return this;
    }

    @Override
    public ReEntranceLock set() {
        LockEvent lockEvent = new LockEvent(false, super::set, LockEvent.Status.SET);
        EVENT_BUS.post(lockEvent);
        lockEvent.run();
        return this;
    }

    @Override
    public ReEntranceLock clear() {
        LockEvent lockEvent = new LockEvent(false, super::clear, LockEvent.Status.CLEAR);
        EVENT_BUS.post(lockEvent);
        lockEvent.run();
        return this;
    }

    @Override
    public boolean check() {
        LockCheckEvent event = new LockCheckEvent(super.check(), LockCheckEvent.Status.CHECK);
        EVENT_BUS.post(event);
        return event.getValue();
    }

    @Override
    public boolean checkAndSet() {
        LockCheckEvent event = new LockCheckEvent(super.checkAndSet(), LockCheckEvent.Status.CHECK_AND_SET);
        EVENT_BUS.post(event);
        return event.getValue();
    }
}
