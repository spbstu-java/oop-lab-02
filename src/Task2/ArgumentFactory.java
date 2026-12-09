package Task2;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;

public class ArgumentFactory {

    public static final Object UNSUPPORTED = new Object();

    private final Deque<Class<?>> path = new ArrayDeque<>();

    public Object create(Class<?> type) {
        if (type.isPrimitive()) {
            return defaultOfPrimitive(type);
        }

        Class<?> wrapped = wrappedPrimitiveOf(type);
        if (wrapped != null) {
            return defaultOfPrimitive(wrapped);
        }

        if (type == String.class) {
            return "";
        }

        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }

        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants.length == 0) {
                return UNSUPPORTED;
            }
            return constants[0];
        }

        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return UNSUPPORTED;
        }

        if (path.contains(type)) {
            throw new IllegalStateException("Recursive constructor chain for " + type.getName());
        }

        path.addLast(type);
        try {
            return createByConstructor(type);
        } finally {
            path.removeLast();
        }
    }

    private Object createByConstructor(Class<?> type) {
        Constructor<?>[] constructors = type.getDeclaredConstructors();
        if (constructors.length == 0) {
            return UNSUPPORTED;
        }

        Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));

        for (Constructor<?> constructor : constructors) {
            try {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    Object value = create(parameterTypes[i]);
                    arguments[i] = value == UNSUPPORTED ? null : value;
                }
                constructor.setAccessible(true);
                return constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException e) {
            }
        }

        return UNSUPPORTED;
    }

    private Object defaultOfPrimitive(Class<?> primitiveType) {
        return Array.get(Array.newInstance(primitiveType, 1), 0);
    }

    private Class<?> wrappedPrimitiveOf(Class<?> type) {
        try {
            Field field = type.getField("TYPE");
            Object value = field.get(null);
            return value instanceof Class<?> primitive && primitive.isPrimitive() ? primitive : null;
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
