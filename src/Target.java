package lab02.src;

public class Target {

    public void sayHello(String name) {
        System.out.println("Hello, " + name);
    }

    public int add(int a, int b) {
        return a + b;
    }

    @Invoke(count = 1)
    private void multiply(int a, int b) {
        System.out.println("  [private] multiply(" + a + ", " + b + ") = " + ( a * b));
    }

    @Invoke(count = 4)
    protected double divide(double a, double b) {
        System.out.println("  [protected] divide(" + a + ", " + b + ") = " + (a / b));
        return a * b;
    }

    @Invoke(count = 3)
    private void log(String message) {
        System.out.println("  [private] log(\"" + message + "\")");
    }

    @Invoke(count = 2)
    protected void greet(String who, int times) {
        System.out.println("  [protected] greet(" + who + ", " + times + ")");
    }
}