package cn.ksmcbrigade.ma.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;

/**
 * The type Reflection utils.
 */
@SuppressWarnings({"unused", "unchecked"})
public final class ReflectionUtils {

    private ReflectionUtils() {}

    /**
     * The constant LOGGER.
     */
    public static final Logger LOGGER = LoggerFactory.getLogger(ReflectionUtils.class);

    /**
     * Get field value t through the reflection.
     *
     * @param <T>       the type parameter
     * @param target    the target
     * @param fieldName the field name
     * @param clazz     the clazz
     * @return the t
     */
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

    /**
     * Get field value t through the reflection.
     *
     * @param <T>         the type parameter
     * @param targetClass the target class
     * @param fieldName   the field name
     * @param clazz       the clazz
     * @return the t
     */
    public static <T> T getFieldValue(Class<?> targetClass, String fieldName, Class<T> clazz){
        try {
            Field field = targetClass.getDeclaredField(fieldName);
            field.setAccessible(true);
            return (T)field.get(null);
        } catch (NoSuchFieldException | IllegalAccessException | ClassCastException e) {
            LOGGER.error("getFieldValueByClass error: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Sets field value through the reflection.
     *
     * @param target    the target
     * @param fieldName the field name
     * @param value     the value
     */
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
