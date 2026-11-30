import kitchen.KitchenOrder;
import model.Menu;
import model.Ticket;
import service.Restaurant;
import staff.Chef;
import staff.Waiter;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.stream.Stream;

public class Main {

    private static final int CLOSING_DELAY_MS = 2500; // симуляція настання 21:00

    public static void main(String[] args) throws InterruptedException {
        Restaurant restaurant = new Restaurant();
        fillOrders(restaurant);

        List<Thread> waiters = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
            waiters.add(new Thread(new Waiter(restaurant), "Офіціант " + i));
        }
        Thread chef = new Thread(new Chef(restaurant), "Шеф-кухар");

        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                restaurant.close();
                System.out.println("\n>>> 21:00! Прийом замовлень закрито! <<<\n");
            }
        }, CLOSING_DELAY_MS);

        waiters.forEach(Thread::start);
        chef.start();

        // Чекаємо, поки офіціанти закінчать, і повідомляємо шефа, що нових чеків не буде
        for (Thread waiter : waiters) {
            waiter.join();
        }
        restaurant.kitchenQueue().put(KitchenOrder.END);

        if (!restaurant.orders().isEmpty()) {
            System.out.println("Столи, які не встигли замовити до 21:00: " + restaurant.orders());
        }

        chef.join();
        timer.cancel();
        restaurant.tasks().shutdown();

        restaurant.tasks().printReport();
        System.out.println("Баланси столів (оплата в кінці вечора): " + restaurant.billing().tableBalances());
        System.out.println("\nВсі замовлення виконано. Ресторан повністю зачинено!");
    }

    private static void fillOrders(Restaurant restaurant) {
        restaurant.orders().add(ticket(1, true, "Салат", "Піца", "Чай"));
        restaurant.orders().add(ticket(2, false, "Чизбургер", "Картопля фрі"));
        restaurant.orders().add(ticket(3, true, "Стейк")); // банк відмовить в оплаті
        restaurant.orders().add(ticket(4, true, "Борщ"));  // немає буряку - потрібна заміна
        restaurant.orders().add(ticket(5, false, "Капучино", "Капучино"));
        restaurant.orders().add(ticket(6, true, "Паста")); // термінал не відповість
        restaurant.orders().add(ticket(7, true, "Шашлик"));
        restaurant.orders().add(ticket(8, true, "Салат"));
    }

    private static Ticket ticket(int table, boolean payNow, String... dishNames) {
        return new Ticket(table, Stream.of(dishNames).map(Menu::get).toList(), payNow);
    }
}
