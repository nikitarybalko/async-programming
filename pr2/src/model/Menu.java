package model;

import java.util.List;
import java.util.Map;

/** Меню ресторану з техкартами страв. */
public final class Menu {

    private static final List<Dish> DISHES = List.of(
            new Dish("Салат", DishCategory.SALAD, 400, 90, Map.of("овочі", 1)),
            new Dish("Піца", DishCategory.HOT, 900, 180, Map.of("тісто", 1, "сир", 1)),
            new Dish("Чизбургер", DishCategory.HOT, 800, 150, Map.of("булка", 1, "котлета", 1, "сир", 1)),
            new Dish("Картопля фрі", DishCategory.HOT, 500, 70, Map.of("картопля", 1)),
            new Dish("Стейк", DishCategory.HOT, 1000, 320, Map.of("яловичина", 1)),
            new Dish("Борщ", DishCategory.HOT, 700, 110, Map.of("буряк", 1, "яловичина", 1)),
            new Dish("Паста", DishCategory.HOT, 700, 140, Map.of("макарони", 1, "сир", 1)),
            new Dish("Шашлик", DishCategory.HOT, 900, 210, Map.of("свинина", 1)),
            new Dish("Чай", DishCategory.DRINK, 300, 40, Map.of("чай", 1)),
            new Dish("Капучино", DishCategory.DRINK, 400, 65, Map.of("кава", 2, "молоко", 1))
    );

    private Menu() {
    }

    public static Dish get(String name) {
        return DISHES.stream()
                .filter(dish -> dish.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Немає в меню: " + name));
    }

    /** Страви тієї ж категорії, якими можна замінити вказану. */
    public static List<Dish> alternatives(Dish dish) {
        return DISHES.stream()
                .filter(other -> other.dishCategory() == dish.dishCategory() && !other.equals(dish))
                .toList();
    }
}
