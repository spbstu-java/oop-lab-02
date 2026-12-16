package lab02.src;

public class Main {
    public static void main(String[] args) throws Exception {
        Target target = new Target();
        Runner runner = new Runner(target);
        runner.run();
    }
}