package Task2;

public class Engine {
    private final String model;
    private final int power;
    private final Fuel fuel;

    public Engine(String model, int power, Fuel fuel) {
        this.model = model;
        this.power = power;
        this.fuel = fuel;
    }

    @Override
    public String toString() {
        return "Engine{model=" + model + ", power=" + power + ", fuel=" + fuel + "}";
    }
}
