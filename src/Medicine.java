public class Medicine {
    private final String name;
    private final int dose;

    public Medicine(int dose) {
        this.name = "аспирин";
        this.dose = dose;
    }

    @Override
    public String toString() {
        return name + ", дозировка: " + dose + " мг";
    }
}