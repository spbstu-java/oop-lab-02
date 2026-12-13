public class ExampleMethods {
    public record Item(String name) {}

    @Repeat(5)
    public void printPublic(String text) {
        System.out.println("printPublic: " + text);
    }

    public void showPublic(int number) {
        System.out.println("showPublic: " + number);
    }

    @Repeat(2)
    protected void printPair(int number, String text) {
        System.out.printf("printPair: %d, %s%n", number, text);
    }

    protected void showProtected(boolean flag) {
        System.out.println("showProtected: " + flag);
    }

    @Repeat(3)
    private void printItem(Item item, boolean flag, double weight) {
        System.out.printf("printItem: %s, %b, %s%n", item.name(), flag, weight);
    }

    @Repeat(1)
    private void printNumber(long number) {
        System.out.println("printNumber: " + number);
    }
}
