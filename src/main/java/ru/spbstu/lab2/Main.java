package main.java.ru.spbstu.lab2;

public class Main {

    public static void main(String[] args) {
        try {
            AnnotationProcessor.process(new Worker());
        } catch (ReflectiveOperationException e) {
            System.err.println("Ошибка при вызове метода: "
                    + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Ошибка обработки аргументов: "
                    + e.getMessage());
        }
    }
}