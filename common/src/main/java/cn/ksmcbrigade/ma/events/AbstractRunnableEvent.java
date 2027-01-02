package cn.ksmcbrigade.ma.events;

public abstract class AbstractRunnableEvent extends AbstractEvent<Boolean>{

    private final Runnable runnable;

    public AbstractRunnableEvent(Boolean cancelled,Runnable runnable) {
        super(cancelled);
        this.runnable = runnable;
    }

    public void run(){
        if(!getValue()){
            runnable.run();
        }
    }

    public void cancel(){
        this.setValue(true);
    }

    public boolean isCancelled(){
        return this.getValue();
    }
}
