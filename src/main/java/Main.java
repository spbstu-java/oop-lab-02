import java.lang.reflect.Method;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        Map<Class<?>, Object> DEF_ARGS = Map.of(
                int.class, 72,
                char.class, 'm',
                long.class, 5025L,
                double.class, 9.1,
                boolean.class, true,
                String.class, "string");

        Worker worker = new Worker();
        Class<?> clazz = worker.getClass();
        Method[] methods = clazz.getDeclaredMethods();

        for (Method method : methods) {
            Repeat annotation = method.getAnnotation(Repeat.class);

            if (annotation == null) {
                continue;
            }

            method.setAccessible(true);

            int count = annotation.count();

            Class<?>[] argsTypes = method.getParameterTypes();

            Object[] argsVal = new Object[argsTypes.length];
            for (int i = 0; i < argsTypes.length; i++) {
                argsVal[i] = DEF_ARGS.get(argsTypes[i]);
            }

            System.out.println("\nMethod call: " + method.getName());
            try {

                for (int i = 0; i < count; i++) {
                    method.invoke(worker, argsVal);
                }
            } catch (ReflectiveOperationException e) {
                System.err.println("Error while calling" + " - " + e.getMessage());
            }
        }
    }
}