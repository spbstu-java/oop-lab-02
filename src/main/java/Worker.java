public class Worker {
    public void publicMethod1(String name) {
        System.out.println("Public method 1: " + name);
    }

    public int publicMethod2(int number, double value) {
        System.out.println("Public method 2: " + number + ", " + value);
        return number;
    }

    @Repeat(count = 2)
    protected void protectedMethod1(String text) {
        System.out.println("Protected method 1: " + text);
    }

    @Repeat(count = 3)
    protected void protectedMethod2(int number, boolean flag) {
        System.out.println("Protected method 2: " + number + ", " + flag);
    }

    @Repeat(count = 2)
    private void privateMethod1(int number, String text, double value) {
        System.out.println("Private method 1: " + number + ", " + text + ", " + value);
    }

    @Repeat(count = 4)
    private String privateMethod2(boolean flag) {
        System.out.println("Private method 2: " + flag);
        return "Result";
    }

    @Repeat(count = 1)
    private void privateMethod3() {
        System.out.println("Private method 3");
    }
}