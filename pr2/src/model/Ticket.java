package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Чек: замовлення столу зі стравами.
 *
 * @param payNow true - оплата одразу через термінал, false - чек іде на баланс столу (оплата в кінці вечора)
 */
public record Ticket(int table, List<Dish> dishes, boolean payNow) {

    public int total() {
        return dishes.stream().mapToInt(Dish::price).sum();
    }

    public List<Dish> dishesOf(DishCategory dishCategory) {
        return dishes.stream().filter(dish -> dish.dishCategory() == dishCategory).toList();
    }

    /** Повертає новий чек, у якому страву зі стоп-листа замінено на іншу. */
    public Ticket replace(Dish oldDish, Dish newDish) {
        List<Dish> updated = new ArrayList<>(dishes);
        updated.set(updated.indexOf(oldDish), newDish);
        return new Ticket(table, updated, payNow);
    }

    @Override
    public String toString() {
        return "Стіл №" + table + " " + dishes;
    }
}
