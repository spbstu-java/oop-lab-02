package lab02.src;

public class Main {
    public static void main(String[] args) {
        Target target = new Target();
        Runner runner = new Runner(target);
        try {
            runner.run();
        } catch (RuntimeException e) {
            System.err.println("Ошибка при вызове метода: " + e.getMessage());
        }
    }
}