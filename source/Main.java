import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;

public class Main {
    public static void main(String[] args) {
        try {
            invokeRepeated(new ExampleMethods());
        } catch (Exception exception) {
            if (exception instanceof InvocationTargetException invocation) {
                System.err.println("Вызванный метод завершился с ошибкой: " + invocation.getCause());
            } else {
                System.err.println("Не удалось выполнить invokeRepeated: " + exception);
            }
            System.exit(1);
        }
    }

    static void invokeRepeated(Object target)
            throws Exception {
        for (Method method : target.getClass().getDeclaredMethods()) {
            int modifiers = method.getModifiers();
            if (!Modifier.isProtected(modifiers) && !Modifier.isPrivate(modifiers)) {
                continue;
            }

            Repeat repeat = method.getAnnotation(Repeat.class);
            if (repeat == null || repeat.value() <= 0) {
                continue;
            }

            if (!method.trySetAccessible()) {
                throw new Exception("Не удалось получить доступ к методу " + method.toGenericString());
            }

            Class<?>[] types = method.getParameterTypes();
            for (int count = 0; count < repeat.value(); count++) {
                Object[] arguments = argumentFor(types);
                method.invoke(target, arguments);
            }
        }
    }

    private static Object[] argumentFor(Class<?>[] types) throws Exception {
        Object[] values = new Object[types.length];
        for (int index = 0; index < types.length; index++) {
            values[index] = createParameter(types[index]);
        }
        return values;
    }

    private static Object createParameter(Class<?> type) throws Exception {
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
            throw new Exception("В перечислении " + type.getTypeName() + " нет значений.");
        }
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            throw new Exception("Для типа " + type.getTypeName()
                    + " нужен объект конкретного класса.");
        }

        Constructor<?>[] constructors = type.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));

        Exception lastFailure = null;
        for (Constructor<?> constructor : constructors) {
            try {
                if (constructor.trySetAccessible()) {
                    Object[] values = argumentFor(constructor.getParameterTypes());
                    return constructor.newInstance(values);
                }
            } catch (Exception exception) {
                lastFailure = exception;
            }
        }

        Throwable cause = lastFailure instanceof InvocationTargetException invocation
                ? invocation.getCause() : lastFailure;
        String message = "Не удалось создать аргумент типа " + type.getTypeName();
        if (cause == null) {
            throw new Exception(message + ". Нет доступного конструктора.");
        }
        throw new Exception(message + ". " + cause, cause);
    }
}
