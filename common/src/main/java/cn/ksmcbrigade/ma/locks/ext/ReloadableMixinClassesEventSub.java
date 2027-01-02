package cn.ksmcbrigade.ma.locks.ext;

import cn.ksmcbrigade.ma.events.locks.LockDepthEvent;
import cn.ksmcbrigade.ma.events.locks.LockEvent;
import cn.ksmcbrigade.ma.locks.MAReEntranceLock;
import com.google.common.eventbus.Subscribe;

/**
 * If the depth=0,the mixin classes will be reloadable.
 * To enable this,
 * set the system property "ma.reloadableMixinClasses.enable" to true
 *  eg: "-Dma.reloadableMixinClasses.enable=true"
 */
public class ReloadableMixinClassesEventSub {
    /**
     * Set the depth always to 0.
     *
     * @param event the event
     */
    @Subscribe
    public void zeroDepth(LockDepthEvent event){
        if(event.getStatus()==LockDepthEvent.Status.GET_DEPTH){
            event.setValue(0);
        }
    }

    /**
     * Cancel events to prevent crash.
     *
     * @param event the event
     */
    @Subscribe
    public void cancelEvents(LockEvent event){
        MAReEntranceLock.LOGGER.info("[{}] LOCKING",event.getStatus());
        event.cancel();
    }
}
