package lab02.src;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class Runner {
    private final Object target;
    private final ArgumentFactory factory = new ArgumentFactory();
    public Runner(Object target) {
        this.target = target;
    }

    public void run() {
        for (Method m : target.getClass().getDeclaredMethods()) {
            Invoke ann = m.getAnnotation(Invoke.class);
            if (ann == null) continue;            
            
            int mod = m.getModifiers();
            if (!Modifier.isProtected(mod) && !Modifier.isPrivate(mod)) continue;

            try {
                if (!m.trySetAccessible()) {
                    System.err.println("Нет доступа к методу: " + m.getName());
                    continue;
                }
                System.out.println("Вызов метода: " + m.getName() + " (" + ann.count() + ")");
                for (int i = 0; i < ann.count(); i++)
                    m.invoke(target, factory.createArguments(m.getParameterTypes()));
            } catch (InvocationTargetException e) {
                System.err.println("  ! Исключение внутри метода: " + e.getCause());
            } catch (ReflectiveOperationException e) {
                System.err.println("  ! Ошибка: " + e.getMessage());
            }
        }
    }
}