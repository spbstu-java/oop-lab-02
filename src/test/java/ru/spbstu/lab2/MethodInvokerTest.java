package ru.spbstu.lab2;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;

class MethodInvokerTest {

    private final MethodInvoker invoker = new MethodInvoker();

    @Test
    void invokesExpectedNumberOfMethods() throws ReflectiveOperationException {
        List<String> results =
                invoker.invokeAnnotatedMethods(new ExampleMethods());

        assertEquals(8, results.size());
    }

    @Test
    void repeatsMethodsAccordingToAnnotation() throws ReflectiveOperationException {
        List<String> results =
                invoker.invokeAnnotatedMethods(new ExampleMethods());

        assertEquals(3, Collections.frequency(results, "sum: 20"));
        assertEquals(2, Collections.frequency(results, "multiply: 6.25"));
        assertEquals(2, Collections.frequency(
                results, "describe: Test, возраст: 10"));
        assertEquals(1, Collections.frequency(
                results, "formatMessage: Test, активность: true"));
    }

    @Test
    void ignoresPublicMethods() throws ReflectiveOperationException {
        List<String> results =
                invoker.invokeAnnotatedMethods(new ExampleMethods());

        assertFalse(results.stream()
                .anyMatch(result -> result.startsWith("greet:")));
        assertFalse(results.stream()
                .anyMatch(result -> result.startsWith("subtract:")));
    }

    @Test
    void ignoresMethodsWithoutAnnotation() throws ReflectiveOperationException {
        List<String> results =
                invoker.invokeAnnotatedMethods(new ExampleMethods());

        assertFalse(results.stream()
                .anyMatch(result -> result.startsWith("square:")));
    }

    @Test
    void supportsDifferentMethodSignatures() throws ReflectiveOperationException {
        List<String> results =
                invoker.invokeAnnotatedMethods(new OtherMethods());

        assertEquals(2, results.size());
        assertTrue(results.contains("single: A"));
        assertTrue(results.contains("multiple: Test 10 true"));
    }

    @Test
    void returnsEmptyListWhenNoMethodsAreAnnotated()
            throws ReflectiveOperationException {

        assertTrue(invoker.invokeAnnotatedMethods(new Object()).isEmpty());
    }

    private static class OtherMethods {

        @Repeat(1)
        private char single(char value) {
            return value;
        }

        @Repeat(1)
        protected String multiple(String text, long number, boolean active) {
            return text + " " + number + " " + active;
        }
    }


    @Test
    void createsObjectWithoutDefaultConstructor()
            throws ReflectiveOperationException {

        List<String> results = invoker.invokeAnnotatedMethods(new ConstructorMethods());

        assertEquals(List.of("describe: Test 10"), results);
    }

    @Test
    void triesAlternativeConstructor()
            throws ReflectiveOperationException {

        List<String> results = invoker.invokeAnnotatedMethods(new AlternativeMethods());

        assertEquals(List.of("describe: Test 10"), results);
    }

    @Test
    void rejectsCircularConstructorDependency() {
        assertThrows(ReflectiveOperationException.class, () -> invoker.invokeAnnotatedMethods(new CircularMethods()));
    }

    private static class ConstructorMethods {

        @Repeat(1)
        private String describe(Person person) {
            return person.name + " " + person.age;
        }
    }

    private static class Person {

        private final String name;
        private final int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    private static class AlternativeMethods {

        @Repeat(1)
        private String describe(AlternativePerson person) {
            return person.name + " " + person.age;
        }
    }

    private static class AlternativePerson {

        private final String name;
        private final int age;

        public AlternativePerson(AlternativePerson person) {
            this(person.name, person.age);
        }

        public AlternativePerson(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    private static class CircularMethods {

        @Repeat(1)
        private void execute(CircularObject object) {
        }
    }

    private static class CircularObject {

        public CircularObject(CircularObject object) {
        }
    }

}
