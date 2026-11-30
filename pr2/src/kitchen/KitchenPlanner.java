package kitchen;

import model.DishCategory;
import model.Dish;
import model.Ticket;

import java.util.ArrayList;
import java.util.List;

/** Розраховує графік запуску страв, щоб подачі йшли за порядком і їжа не вистигала. */
public final class KitchenPlanner {

    private static final int ANALYSIS_TIME_MS = 200; // імітація аналізу складу чека та завантаженості цехів
    private static final int EATING_TIME_MS = 300;   // скільки гості їдять попередню категорію

    private KitchenPlanner() {
    }

    /** Виконується як Callable: результат (план) стає доступним у майбутньому через Future. */
    public static KitchenPlan plan(Ticket ticket) throws InterruptedException {
        Thread.sleep(ANALYSIS_TIME_MS);

        List<KitchenPlan.Step> steps = new ArrayList<>();
        int previousEnd = 0;

        for (DishCategory dishCategory : DishCategory.values()) {
            List<Dish> dishes = ticket.dishesOf(dishCategory);
            if (dishes.isEmpty()) {
                continue;
            }

            // Цех готує страви своєї категорії по черзі, тому його завантаження = сума часу страв
            int load = dishes.stream().mapToInt(Dish::cookMs).sum();

            // Починаємо якомога пізніше: страва має бути готова саме тоді, коли гості з'їли попередню
            int start = steps.isEmpty() ? 0 : Math.max(0, previousEnd + EATING_TIME_MS - load);

            int offset = start;
            for (Dish dish : dishes) {
                steps.add(new KitchenPlan.Step(dish, offset));
                offset += dish.cookMs();
            }
            previousEnd = start + load;
        }
        return new KitchenPlan(steps);
    }
}
