package ru.spbstu.lab2;

public class Main {

    public static void main(String[] args) {
        ExampleMethods example = new ExampleMethods();
        MethodInvoker invoker = new MethodInvoker();

        try {
            for (String result : invoker.invokeAnnotatedMethods(example)) {
                System.out.println(result);
            }
        } catch (ReflectiveOperationException e) {
            System.err.println("Ошибка вызова методов: " + e);
        }
    }
}
