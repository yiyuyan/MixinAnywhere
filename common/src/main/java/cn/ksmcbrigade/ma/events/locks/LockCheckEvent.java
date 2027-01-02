package cn.ksmcbrigade.ma.events.locks;

import cn.ksmcbrigade.ma.events.AbstractEvent;

public class LockCheckEvent extends AbstractEvent<Boolean> {

    private final Status status;

    public LockCheckEvent(boolean value, Status status) {
        super(value);
        this.status = status;
    }

    public Status getStatus() {
        return status;
    }

    public enum Status{
        CHECK,
        CHECK_AND_SET
    }
}
