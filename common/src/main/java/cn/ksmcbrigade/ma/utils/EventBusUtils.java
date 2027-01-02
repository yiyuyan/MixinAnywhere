package cn.ksmcbrigade.ma.utils;

import com.google.common.eventbus.EventBus;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class EventBusUtils {

    private static final StackWalker STACK_WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    private EventBusUtils() {}

    public static EventBus create(Class<?> clazz, Logger logger) {
      return new EventBus((exception, context) -> logger.error("Failed in the {} at subscriber: {} method: {} during invoking the event: {}."
                ,clazz.getSimpleName()
                ,context.getSubscriber()
                ,context.getSubscriberMethod()
                ,context.getEvent()
                ,exception));
    }

    public static EventBus create(Logger logger) {
        final Class<?> clazz = STACK_WALKER.getCallerClass();
        return create(clazz, logger);
    }

    public static Logger createLogger(Class<?> clazz) {
        return LoggerFactory.getLogger(clazz);
    }

    public static Logger createLogger() {
        return createLogger(STACK_WALKER.getCallerClass());
    }
}
