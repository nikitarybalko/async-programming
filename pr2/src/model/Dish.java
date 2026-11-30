package model;

import java.util.Map;

/**
 * Страва меню.
 *
 * @param cookMs час приготування, мс
 * @param recipe техкарта: інгредієнт -> кількість порцій на одну страву
 */
public record Dish(String name, DishCategory dishCategory, int cookMs, int price, Map<String, Integer> recipe) {

    @Override
    public String toString() {
        return name;
    }
}
