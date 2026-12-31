package cn.ksmcbrigade.ma.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;

@SuppressWarnings({"unused", "unchecked"})
public final class ReflectionUtils {

    private ReflectionUtils() {}

    public static final Logger LOGGER = LoggerFactory.getLogger(ReflectionUtils.class);

    public static <T> T getFieldValue(Object target, String fieldName, Class<T> clazz){
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return (T)field.get(target);
        } catch (NoSuchFieldException | IllegalAccessException | ClassCastException e) {
            LOGGER.error("getFieldValue error: {}", e.getMessage());
            return null;
        }
    }

    public static void setFieldValue(Object target, String fieldName, Object value) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (NoSuchFieldException | IllegalAccessException | ClassCastException e) {
            LOGGER.error("setFieldValue error: {}", e.getMessage());
        }
    }
}
