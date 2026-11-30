package service;

import model.Dish;
import model.Ticket;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static java.util.Map.entry;

/** Розумний склад: перевіряє наявність інгредієнтів та списує їх за техкартами. */
public class Warehouse {

    private static final int CHECK_TIME_MS = 300; // імітація запиту до складу

    // Потокобезпечна мапа: інгредієнт -> залишок порцій (буряк = 0, тому Борщ у стоп-листі)
    private final Map<String, Integer> stock = new ConcurrentHashMap<>(Map.ofEntries(
            entry("тісто", 3), entry("сир", 5), entry("булка", 2), entry("котлета", 2),
            entry("картопля", 3), entry("яловичина", 3), entry("буряк", 0), entry("макарони", 2),
            entry("свинина", 2), entry("овочі", 3), entry("чай", 5), entry("кава", 6), entry("молоко", 4)));

    /** Повертає страви чека, для яких бракує інгредієнтів (стоп-лист). Виконується як Callable. */
    public List<Dish> findStopList(Ticket ticket) throws InterruptedException {
        Thread.sleep(CHECK_TIME_MS);

        Map<String, Integer> reserved = new HashMap<>(); // скільки вже потрібно іншим стравам цього чека
        List<Dish> stopList = new ArrayList<>();
        for (Dish dish : ticket.dishes()) {
            if (canCook(dish, reserved)) {
                dish.recipe().forEach((ingredient, amount) -> reserved.merge(ingredient, amount, Integer::sum));
            } else {
                stopList.add(dish);
            }
        }
        return stopList;
    }

    public boolean isAvailable(Dish dish) {
        return canCook(dish, Map.of());
    }

    /** Списує продукти за техкартами всіх страв чека (атомарно для кожного інгредієнта). */
    public void writeOff(Ticket ticket) {
        for (Dish dish : ticket.dishes()) {
            dish.recipe().forEach((ingredient, amount) ->
                    stock.computeIfPresent(ingredient, (name, left) -> Math.max(0, left - amount)));
        }
        System.out.printf("Склад: списано продукти для столу №%d\n", ticket.table());
    }

    private boolean canCook(Dish dish, Map<String, Integer> reserved) {
        return dish.recipe().entrySet().stream().allMatch(need ->
                stock.getOrDefault(need.getKey(), 0) - reserved.getOrDefault(need.getKey(), 0) >= need.getValue());
    }
}
