package ru.spbstu.lab2;

public class ExampleMethods {

    @Repeat(2)
    public String greet(String name) {
        return "Привет, " + name;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    @Repeat(3)
    protected int sum(int a, int b) {
        return a + b;
    }

    @Repeat(2)
    protected String describe(String name, int age) {
        return name + ", возраст: " + age;
    }

    @Repeat(2)
    private double multiply(double a, double b) {
        return a * b;
    }

    @Repeat(1)
    private String formatMessage(String message, boolean active) {
        return message + ", активность: " + active;
    }

    private int square(int number) {
        return number * number;
    }
}
