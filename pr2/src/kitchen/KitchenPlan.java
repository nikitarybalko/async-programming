package kitchen;

import model.Dish;

import java.util.List;

/** Покроковий план кухні для одного чека. */
public record KitchenPlan(List<Step> steps) {

    /** Один крок плану: яку страву і через скільки мс після початку замовлення почати готувати. */
    public record Step(Dish dish, int startMs) {
    }

    @Override
    public String toString() {
        return "кроків у плані: " + steps.size();
    }
}
