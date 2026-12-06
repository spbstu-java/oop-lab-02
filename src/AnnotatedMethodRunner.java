import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class AnnotatedMethodRunner {
    private AnnotatedMethodRunner() {
    }

    public static void run(Object target) {
        for (Method method : target.getClass().getDeclaredMethods()) {
            int access = method.getModifiers();

            // Нужны только защищённые и приватные методы
            if (!Modifier.isPrivate(access) && !Modifier.isProtected(access)) {
                continue;
            }

            RepeatCall repeatCall = method.getAnnotation(RepeatCall.class);
            if (repeatCall == null) {
                continue;
            }

            int count = repeatCall.value();
            if (count < 0) {
                throw new IllegalArgumentException(
                        "Количество вызовов не может быть отрицательным: " + method.getName());
            }
            if (count == 0) {
                continue;
            }

            try {
                Object[] arguments = prepareArguments(method.getParameterTypes());

                method.setAccessible(true);
                System.out.println("\nМетод " + method.getName() + ", повторений: " + count);

                for (int i = 0; i < count; i++) {
                    method.invoke(target, arguments);
                }
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(
                        "Не удалось подготовить аргументы или вызвать метод " + method.getName(), e);
            }
        }
    }

    private static Object[] prepareArguments(Class<?>[] types) throws ReflectiveOperationException {
        Object[] arguments = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            arguments[i] = buildArgument(types[i]);
        }
        return arguments;
    }

    private static Object buildArgument(Class<?> type) throws ReflectiveOperationException {
        if (type == String.class) {
            return "Иван Петров";
        }
        if (type == boolean.class || type == Boolean.class) {
            return true;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 5;
        }
        if (type == short.class || type == Short.class) {
            return (short) 10;
        }
        if (type == int.class || type == Integer.class) {
            return 3;
        }
        if (type == long.class || type == Long.class) {
            return 100L;
        }
        if (type == float.class || type == Float.class) {
            return 2.0F;
        }
        if (type == double.class || type == Double.class) {
            return 36.6;
        }
        if (type == char.class || type == Character.class) {
            return 'М';
        }

        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants.length == 0) {
                throw new IllegalArgumentException("Перечисление без значений: " + type.getName());
            }
            return constants[0];
        }

        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type == List.class) {
            return new ArrayList<>();
        }
        if (type == Set.class) {
            return new HashSet<>();
        }
        if (type == Map.class) {
            return new HashMap<>();
        }

        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            throw new IllegalArgumentException(
                    "Нельзя создать объект интерфейса или абстрактного класса: " + type.getName());
        }

        // Пробуем конструктор без параметров
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (NoSuchMethodException e) {
            // Если его нет — берём конструктор с минимальным числом параметров
            Constructor<?>[] constructors = type.getDeclaredConstructors();
            if (constructors.length == 0) {
                throw new IllegalArgumentException("Нет конструкторов у типа " + type.getName());
            }

            Constructor<?> best = constructors[0];
            for (Constructor<?> candidate : constructors) {
                if (candidate.getParameterCount() < best.getParameterCount()) {
                    best = candidate;
                }
            }

            Object[] constructorArguments = prepareArguments(best.getParameterTypes());
            best.setAccessible(true);
            return best.newInstance(constructorArguments);
        }
    }
}