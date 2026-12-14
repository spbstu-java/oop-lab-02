package ru.spbstu.lab2;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

public class MethodInvoker {

    public List<String> invokeAnnotatedMethods(Object target)
            throws ReflectiveOperationException {

        List<String> results = new ArrayList<>();

        for (Method method : target.getClass().getDeclaredMethods()) {
            Repeat annotation = method.getAnnotation(Repeat.class);
            int modifiers = method.getModifiers();

            if (annotation == null ||
                    !(Modifier.isProtected(modifiers) ||
                            Modifier.isPrivate(modifiers))) {
                continue;
            }

            method.setAccessible(true);

            for (int i = 0; i < annotation.value(); i++) {
                Object[] arguments = createArguments(method);
                Object result = method.invoke(target, arguments);

                results.add(method.getName() + ": " + result);
            }
        }

        return results;
    }

    private Object[] createArguments(Method method)
            throws ReflectiveOperationException {

        Class<?>[] types = method.getParameterTypes();
        Object[] arguments = new Object[types.length];

        for (int i = 0; i < types.length; i++) {
            arguments[i] = createArgument(types[i]);
        }

        return arguments;
    }

    private Object createArgument(Class<?> type)
            throws ReflectiveOperationException {

        if (type == String.class) {
            return "Test";
        }

        if (type == int.class || type == Integer.class) {
            return 10;
        }

        if (type == double.class || type == Double.class) {
            return 2.5;
        }

        if (type == boolean.class || type == Boolean.class) {
            return true;
        }

        if (type == long.class || type == Long.class) {
            return 10L;
        }

        if (type == float.class || type == Float.class) {
            return 2.5f;
        }

        if (type == short.class || type == Short.class) {
            return (short) 10;
        }

        if (type == byte.class || type == Byte.class) {
            return (byte) 10;
        }

        if (type == char.class || type == Character.class) {
            return 'A';
        }

        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }

        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();

            if (constants.length > 0) {
                return constants[0];
            }
        }

        return type.getConstructor().newInstance();
    }
}
