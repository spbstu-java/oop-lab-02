package lab02.src;
import java.lang.reflect.Method;

public class Runner {
    private final Object target;
    public Runner(Object target) {
        this.target = target;
    }

    public void run() throws Exception {
        for (Method m : target.getClass().getDeclaredMethods()) {
            Invoke ann = m.getAnnotation(Invoke.class);
            if (ann == null) continue;
            m.setAccessible(true);
            Object[] args = buildArgs(m);
            System.out.println("Вызов метода: " + m.getName() + " (" + ann.count() + ")");
            for (int i = 0; i < ann.count(); i++)
                m.invoke(target, args);
        }
    }

    /** Автоподбор аргументов **/
    private Object[] buildArgs(Method m) {
        Class<?>[] types = m.getParameterTypes();
        Object[] args = new Object[types.length];
        
        for (int i = 0; i < types.length; i++) {
            if (types[i] == String.class) 
                args[i] = "hi";
            else if (types[i] == int.class || types[i] == Integer.class) 
                args[i] = 16;
            else if (types[i] == double.class || types[i] == Double.class) 
                args[i] = 3.14;
            else 
                throw new RuntimeException("Неизвестный тип: " + types[i]);
        }
        return args;
    }
}