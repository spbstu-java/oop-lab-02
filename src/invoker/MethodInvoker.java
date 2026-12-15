package invoker;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import annotation.Repeat;

/** Вызывает аннотированные защищенные и приватные методы объекта через рефлексию. */
public class MethodInvoker {
    private final ArgumentFactory argumentFactory = new ArgumentFactory();

    public void invokeAnnotated(Object target) {
        for (Method method : target.getClass().getDeclaredMethods()) {
            Repeat repeat = method.getAnnotation(Repeat.class);
            int modifiers = method.getModifiers();
            boolean suitable = Modifier.isProtected(modifiers) || Modifier.isPrivate(modifiers);

            if (repeat != null && suitable) {
                invoke(target, method, repeat.value());
            }
        }
    }

    private void invoke(Object target, Method method, int times) {
        System.out.println(Modifier.toString(method.getModifiers()) + " "
                + method.getName() + ", вызовов: " + times);
        try {
            Object[] args = argumentFactory.createAll(method.getParameterTypes());
            method.setAccessible(true); // разрешаем доступ к protected и private
            for (int i = 0; i < times; i++) {
                method.invoke(target, args);
            }
        } catch (InvocationTargetException e) {
            System.out.println("Ошибка внутри метода: " + e.getCause());
        } catch (IllegalAccessException | IllegalArgumentException e) {
            System.out.println("Не удалось вызвать метод: " + e.getMessage());
        }
        System.out.println();
    }
}
