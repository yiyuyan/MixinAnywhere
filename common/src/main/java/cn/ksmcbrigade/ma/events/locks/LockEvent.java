package cn.ksmcbrigade.ma.events.locks;

import cn.ksmcbrigade.ma.events.AbstractRunnableEvent;

public class LockEvent extends AbstractRunnableEvent {

    private final Status status;

    public LockEvent(Boolean cancelled, Runnable runnable, Status status) {
        super(cancelled, runnable);
        this.status = status;
    }

    public Status getStatus() {
        return status;
    }

    public enum Status{
        POP,
        PUSH,
        SET,
        CLEAR
    }
}
