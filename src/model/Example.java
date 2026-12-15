package model;

import java.util.Arrays;
import java.util.List;

import annotation.Repeat;

/** Класс с методами разной видимости и с разными параметрами. */
public class Example {

    // Публичный: аннотация есть, но по заданию вызываться не должен
    @Repeat(5)
    public void publicAnnotated(int number) {
        System.out.println("publicAnnotated: " + number);
    }

    public void publicPlain(String text) {
        System.out.println("publicPlain: " + text);
    }

    @Repeat(2)
    protected void protectedSum(int a, double b) {
        System.out.println("protectedSum: " + a + " + " + b + " = " + (a + b));
    }

    @Repeat(3)
    protected void protectedUser(User user, boolean active) {
        System.out.println("protectedUser: " + user + ", active = " + active);
    }

    protected void protectedPlain(long number) {
        System.out.println("protectedPlain: " + number);
    }

    @Repeat(2)
    private void privateText(String text, char symbol) {
        System.out.println("privateText: " + text + symbol);
    }

    @Repeat(1)
    private void privateCollections(int[] numbers, List<String> names) {
        System.out.println("privateCollections: " + Arrays.toString(numbers) + ", " + names);
    }

    private void privatePlain(int number) {
        System.out.println("privatePlain: " + number);
    }
}
