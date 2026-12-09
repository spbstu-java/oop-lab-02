package Task2;

import java.util.Arrays;

public class TaskWorker {

    public String describe(String name, int count) {
        return "describe: " + name + " x" + count;
    }

    public double total(double[] values) {
        double sum = 0;
        for (double value : values) {
            sum += value;
        }
        return sum;
    }

    @InvokeCount(5)
    public void publicAnnotated(Engine engine) {
        System.out.println("publicAnnotated must not be called: " + engine);
    }

    @InvokeCount(2)
    protected void logEvent(String tag, Engine engine) {
        System.out.println("protected logEvent [" + tag + "] " + engine);
    }

    @InvokeCount(3)
    protected void moveVehicle(Vehicle vehicle) {
        System.out.println("protected moveVehicle, vehicle is null: " + (vehicle == null));
    }

    @InvokeCount(4)
    private void storeRecord(int id, String[] tags, Fuel fuel) {
        System.out.println("private storeRecord id=" + id + ", tags=" + Arrays.toString(tags) + ", fuel=" + fuel);
    }

    @InvokeCount(2)
    private void adjustBalance(Integer amount, Engine engine) {
        System.out.println("private adjustBalance amount=" + amount + ", engine=" + engine);
    }
}
