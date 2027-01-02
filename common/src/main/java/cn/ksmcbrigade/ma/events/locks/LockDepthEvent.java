package cn.ksmcbrigade.ma.events.locks;

import cn.ksmcbrigade.ma.events.AbstractEvent;

public class LockDepthEvent extends AbstractEvent<Integer> {

    private final Status status;

    public LockDepthEvent(int depth, Status status) {
        super(depth);
        this.status = status;
    }

    public Status getStatus() {
        return status;
    }

    public enum Status{
        GET_DEPTH,
        GET_MAX_DEPTH
    }
}
