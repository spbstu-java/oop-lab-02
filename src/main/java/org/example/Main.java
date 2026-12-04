package org.example;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        Sample sample = new Sample();
        for (Method method : Sample.class.getDeclaredMethods()) {
            int modifiers = method.getModifiers();
            if (!method.isAnnotationPresent(Repeat.class)
                    || !(Modifier.isProtected(modifiers) || Modifier.isPrivate(modifiers))) {
                continue;
            }
            try {
                method.setAccessible(true);
                Object[] arguments = createArguments(method.getParameterTypes(), new HashSet<>());
                for (int i = 0; i < method.getAnnotation(Repeat.class).value(); i++) {
                    method.invoke(sample, arguments);
                }
            } catch (ReflectiveOperationException e) {
                System.err.println("Cannot invoke " + method.getName() + ": " + e);
            }
        }
    }

    private static Object[] createArguments(Class<?>[] types, Set<Class<?>> constructing)
            throws ReflectiveOperationException {
        Object[] arguments = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            arguments[i] = createValue(types[i], constructing);
        }
        return arguments;
    }

    private static Object createValue(Class<?> type, Set<Class<?>> constructing)
            throws ReflectiveOperationException {
        if (type.isPrimitive()) {
            return Array.get(Array.newInstance(type, 1), 0);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants.length > 0) {
                return constants[0];
            }
            throw new InstantiationException("No enum constants for " + type.getTypeName());
        }
        if (!constructing.add(type)) {
            throw new InstantiationException("Cyclic constructor dependency for " + type.getTypeName());
        }
        try {
            Constructor<?>[] constructors = type.getDeclaredConstructors();
            Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));
            ReflectiveOperationException lastFailure = null;
            for (Constructor<?> constructor : constructors) {
                try {
                    if (!constructor.trySetAccessible()) {
                        throw new IllegalAccessException("Cannot access " + constructor);
                    }
                    return constructor.newInstance(createArguments(constructor.getParameterTypes(), constructing));
                } catch (ReflectiveOperationException e) {
                    lastFailure = e;
                }
            }
            throw new ReflectiveOperationException("Cannot create argument of type " + type.getTypeName(), lastFailure);
        } finally {
            constructing.remove(type);
        }
    }
}
