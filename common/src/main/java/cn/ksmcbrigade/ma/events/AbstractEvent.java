package cn.ksmcbrigade.ma.events;

public abstract class AbstractEvent<T> {
    private T value;

    public AbstractEvent(T value) {
     this.value = value;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }
}
