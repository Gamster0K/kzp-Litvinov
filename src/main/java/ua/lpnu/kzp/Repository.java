package ua.lpnu.kzp;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Параметризоване типобезпечне сховище об'єктів у пам'яті.
 *
 * @param <T> тип елементів, що зберігаються
 */
public final class Repository<T> {

    private final List<T> items = new ArrayList<>();

    /**
     * Додає непорожній елемент до сховища.
     *
     * @param item елемент для додавання
     */
    public void add(T item) {
        items.add(Objects.requireNonNull(item, "Елемент сховища не може бути null"));
    }

    /**
     * Повертає незмінний знімок усіх елементів сховища.
     *
     * @return незмінний список елементів
     */
    public List<T> all() {
        return List.copyOf(items);
    }

    /**
     * Повертає елементи, які задовольняють заданий предикат.
     *
     * @param condition умова відбору
     * @return список відповідних елементів
     */
    public List<T> find(Predicate<? super T> condition) {
        Objects.requireNonNull(condition, "Умова пошуку не може бути null");
        return items.stream()
                .filter(condition)
                .toList();
    }
}
