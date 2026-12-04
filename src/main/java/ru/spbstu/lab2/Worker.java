package main.java.ru.spbstu.lab2;

import java.util.Arrays;

public class Worker {

    @Repeat(5)
    public void publicMethod1(String text) {
        System.out.println("publicMethod1: " + text);
    }

    public void publicMethod2(int number) {
        System.out.println("publicMethod2: " + number);
    }

    @Repeat(2)
    protected void protectedMethod1(
            int number, boolean flag) {

        System.out.println("protectedMethod1: "
                + number + ", " + flag);
    }

    @Repeat(3)
    protected void protectedMethod2(
            Person person, StringBuilder text) {

        System.out.println("protectedMethod2: "
                + person + ", '" + text + "'");
    }

    @Repeat(1)
    private void privateMethod1(
            double[] numbers, Long number, Status status) {

        System.out.println("privateMethod1: "
                + Arrays.toString(numbers)
                + ", " + number + ", " + status);
    }

    @Repeat(2)
    private void privateMethod2(
            Person person, char symbol, Integer number) {

        System.out.println("privateMethod2: "
                + person + ", char code="
                + (int) symbol + ", " + number);
    }

    private enum Status {
        READY, BUSY
    }
}