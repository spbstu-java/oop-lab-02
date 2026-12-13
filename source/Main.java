import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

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
                Object[] arguments = new Object[types.length];
                for (int index = 0; index < types.length; index++) {
                    arguments[index] = argumentFor(types[index], method);
                }
                method.invoke(target, arguments);
            }
        }
    }

    private static Object argumentFor(Class<?> type, Method method) throws Exception {
        if (type == int.class) {
            return 42;
        }
        if (type == long.class) {
            return 100L;
        }
        if (type == double.class) {
            return 2.5;
        }
        if (type == boolean.class) {
            return true;
        }
        if (type == String.class) {
            return "пример";
        }
        if (type == ExampleMethods.Item.class) {
            return new ExampleMethods.Item("образец");
        }
        throw new Exception("Не задан аргумент типа " + type.getTypeName()
                + " для метода " + method.toGenericString());
    }
}
