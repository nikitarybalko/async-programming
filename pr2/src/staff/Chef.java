package staff;

import kitchen.KitchenOrder;
import kitchen.KitchenPlan;
import model.DishCategory;
import model.Dish;
import model.Ticket;
import service.Restaurant;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Шеф-кухар: бере чеки з черги та керує цехами згідно з планом кухні. */
public class Chef implements Runnable {

    private static final int WAITER_REACTION_MS = 400; // скільки офіціант іде до видачі

    private final Restaurant restaurant;
    // Кожен цех - окремий потік, який готує свої страви по черзі
    private final Map<DishCategory, ExecutorService> stations = new EnumMap<>(DishCategory.class);

    public Chef(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    @Override
    public void run() {
        for (DishCategory dishCategory : DishCategory.values()) {
            stations.put(dishCategory, Executors.newSingleThreadExecutor());
        }
        try {
            KitchenOrder order;
            while ((order = restaurant.kitchenQueue().take()) != KitchenOrder.END) {
                cook(order);
            }
            System.out.println("\nШеф-кухар доготував усі замовлення для столів, які встигли замовити до 21:00.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            stations.values().forEach(ExecutorService::shutdown);
        }
    }

    private void cook(KitchenOrder order) throws InterruptedException {
        Ticket ticket = order.ticket();
        try {
            KitchenPlan plan = order.plan().get(); // чекаємо план, якщо він ще розраховується
            showOnKitchenScreen(ticket, plan);

            long startTime = System.currentTimeMillis();
            List<Future<Dish>> cooking = plan.steps().stream()
                    .map(step -> stations.get(step.dish().dishCategory()).submit(() -> cookDish(step, startTime)))
                    .toList();
            for (Future<Dish> dish : cooking) {
                dish.get();
            }
        } catch (ExecutionException e) {
            System.out.printf("Шеф-кухар: не вдалося приготувати стіл №%d: %s\n", ticket.table(), e.getCause());
            return;
        }

        // Передача сповіщення офіціанту виконується у фоні - шеф одразу береться за наступний чек
        restaurant.tasks().submit("Видача, стіл " + ticket.table(), () -> serve(ticket));
    }

    private void showOnKitchenScreen(Ticket ticket, KitchenPlan plan) {
        StringBuilder screen = new StringBuilder("\n[Кухонний екран] План для столу №" + ticket.table() + ":");
        for (KitchenPlan.Step step : plan.steps()) {
            screen.append(String.format("\n    +%4d мс  %s (%s)",
                    step.startMs(), step.dish(), step.dish().dishCategory().station()));
        }
        System.out.println(screen);
    }

    /** Готує одну страву у своєму цеху у запланований момент. */
    private Dish cookDish(KitchenPlan.Step step, long startTime) throws InterruptedException {
        long wait = startTime + step.startMs() - System.currentTimeMillis();
        if (wait > 0) {
            Thread.sleep(wait);
        }
        String station = step.dish().dishCategory().station();
        System.out.printf("%s: готує «%s»\n", station, step.dish());
        Thread.sleep(step.dish().cookMs());
        System.out.printf("%s: «%s» готова\n", station, step.dish());
        return step.dish();
    }

    /** Сповіщає офіціанта, а після видачі гостям списує продукти за техкартами. */
    private String serve(Ticket ticket) throws InterruptedException {
        System.out.printf("СПОВІЩЕННЯ офіціанту: Стіл №%d, замовлення готове. Заберіть із видачі\n", ticket.table());
        Thread.sleep(WAITER_REACTION_MS);
        System.out.printf("Стіл №%d: замовлення відправлено гостям\n", ticket.table());
        restaurant.warehouse().writeOff(ticket);
        return "стіл №" + ticket.table() + " обслуговано";
    }
}
