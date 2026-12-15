package invoker;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Создает значения для параметров любого типа, никогда не возвращает null. */
public class ArgumentFactory {
    private final Map<Class<?>, Object> simpleValues = new HashMap<>();

    public ArgumentFactory() {
        put(int.class, Integer.class, 1);
        put(long.class, Long.class, 1L);
        put(short.class, Short.class, (short) 1);
        put(byte.class, Byte.class, (byte) 1);
        put(double.class, Double.class, 1.5);
        put(float.class, Float.class, 1.5f);
        put(boolean.class, Boolean.class, true);
        put(char.class, Character.class, 'a');
        simpleValues.put(String.class, "text");
    }

    private void put(Class<?> primitive, Class<?> wrapper, Object value) {
        simpleValues.put(primitive, value);
        simpleValues.put(wrapper, value);
    }

    /** Создать аргументы для всех параметров метода или конструктора. */
    public Object[] createAll(Class<?>[] types) {
        return createAll(types, new HashSet<>());
    }

    private Object[] createAll(Class<?>[] types, Set<Class<?>> inProgress) {
        Object[] args = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            args[i] = create(types[i], inProgress);
        }
        return args;
    }

    // inProgress - классы, которые уже создаются: защита от бесконечной рекурсии
    private Object create(Class<?> type, Set<Class<?>> inProgress) {
        if (simpleValues.containsKey(type)) {
            return simpleValues.get(type);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum() && type.getEnumConstants().length > 0) {
            return type.getEnumConstants()[0];
        }
        // List, Collection, Set, Map и т. п.
        for (Object collection : new Object[] {new ArrayList<>(), new HashSet<>(), new HashMap<>()}) {
            if (type.isInterface() && type.isInstance(collection)) {
                return collection;
            }
        }
        return createByConstructor(type, inProgress);
    }

    private Object createByConstructor(Class<?> type, Set<Class<?>> inProgress) {
        if (!Modifier.isAbstract(type.getModifiers()) && inProgress.add(type)) {
            try {
                Constructor<?>[] constructors = type.getConstructors();
                // сначала пробуем самые простые конструкторы
                Arrays.sort(constructors, Comparator.comparingInt(c -> c.getParameterCount()));
                for (Constructor<?> constructor : constructors) {
                    try {
                        return constructor.newInstance(createAll(constructor.getParameterTypes(), inProgress));
                    } catch (ReflectiveOperationException | IllegalArgumentException e) {
                        // этот конструктор не подошел, пробуем следующий
                    }
                }
            } finally {
                inProgress.remove(type);
            }
        }
        throw new IllegalArgumentException("Не удалось создать объект типа " + type.getName());
    }
}
