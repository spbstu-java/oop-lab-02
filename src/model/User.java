package model;

/** Обычный класс, чтобы показать передачу объекта в качестве параметра. */
public class User {
    private final String name;
    private final int age;

    public User(String name, int age) {
        this.name = name;
        this.age = age;
    }

    @Override
    public String toString() {
        return "User(" + name + ", " + age + ")";
    }
}
