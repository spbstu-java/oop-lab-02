package main.java.ru.spbstu.lab2;

import java.lang.reflect.*;
import java.util.*;

public class AnnotationProcessor {

    public static void process(
            Object target, Object... availableObjects)
            throws ReflectiveOperationException {

        Objects.requireNonNull(target);
        Objects.requireNonNull(availableObjects);

        for (Method method :
                target.getClass().getDeclaredMethods()) {

            Repeat repeat =
                    method.getAnnotation(Repeat.class);

            int modifiers = method.getModifiers();

            if (repeat == null ||
                    !(Modifier.isProtected(modifiers)
                            || Modifier.isPrivate(modifiers))) {
                continue;
            }

            if (repeat.value() < 0) {
                throw new IllegalArgumentException(
                        "Negative repeat: " + method.getName());
            }

            if (repeat.value() == 0) {
                continue;
            }

            method.setAccessible(true);

            Class<?>[] types = method.getParameterTypes();

            for (int i = 0; i < repeat.value(); i++) {

                Object[] args = createArguments(
                        types,
                        new HashSet<>(),
                        availableObjects);

                method.invoke(target, args);
            }
        }
    }

    private static Object[] createArguments(
            Class<?>[] types,
            Set<Class<?>> path,
            Object[] availableObjects) {

        Object[] args = new Object[types.length];

        for (int i = 0; i < types.length; i++) {
            args[i] = createValue(
                    types[i], path, availableObjects);
        }

        return args;
    }

    private static Object createValue(
            Class<?> type,
            Set<Class<?>> path,
            Object[] availableObjects) {

        if (type.isPrimitive()) {
            return Array.get(
                    Array.newInstance(type, 1), 0);
        }

        for (Object object : availableObjects) {
            if (type.isInstance(object)) {
                return object;
            }
        }

        if (type.isArray()) {
            return Array.newInstance(
                    type.getComponentType(), 0);
        }

        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();

            if (constants.length > 0) {
                return constants[0];
            }

            throw new IllegalArgumentException(
                    "Empty enum: " + type.getName());
        }

        if (type.isInterface()
                || Modifier.isAbstract(type.getModifiers())) {

            throw new IllegalArgumentException(
                    "Provide an object for: "
                            + type.getName());
        }

        if (!path.add(type)) {
            throw new IllegalArgumentException(
                    "Recursive constructor: "
                            + type.getName());
        }

        Exception last = null;

        try {
            Constructor<?>[] constructors =
                    type.getDeclaredConstructors();

            Arrays.sort(
                    constructors,
                    Comparator.comparingInt(
                            Constructor::getParameterCount));

            for (Constructor<?> constructor : constructors) {
                try {
                    if (!constructor.trySetAccessible()) {
                        continue;
                    }

                    Object[] args = createArguments(
                            constructor.getParameterTypes(),
                            path,
                            availableObjects);

                    return constructor.newInstance(args);

                } catch (ReflectiveOperationException
                         | RuntimeException e) {

                    last = e;
                }
            }

            throw new IllegalArgumentException(
                    "Cannot create: " + type.getName()
                            + ". Provide a valid object.",
                    last);

        } finally {
            path.remove(type);
        }
    }
}