package staff;

import kitchen.KitchenOrder;
import kitchen.KitchenPlan;
import kitchen.KitchenPlanner;
import model.Dish;
import model.Menu;
import model.PaymentResult;
import model.Ticket;
import service.Restaurant;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Офіціант: приймає замовлення, запускає асинхронні перевірки та передає чек на кухню. */
public class Waiter implements Runnable {

    private static final int ORDER_TIME_MS = 800;     // час на прийом замовлення
    private static final int STOCK_TIMEOUT_MS = 1500; // скільки чекаємо відповідь складу
    private static final int PAYMENT_TIMEOUT_MS = 1500; // скільки чекаємо відповідь термінала

    private final Restaurant restaurant;

    public Waiter(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    @Override
    public void run() {
        Ticket order;
        // Нові замовлення приймаються лише до 21:00
        while (restaurant.isOpen() && (order = restaurant.orders().poll()) != null) {
            try {
                handle(order);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        say("завершив роботу.");
    }

    private void handle(Ticket order) throws InterruptedException {
        say("взяв замовлення: %s", order);
        Thread.sleep(ORDER_TIME_MS);

        // Перевірка складу та оплата стартують одночасно у фоновому пулі
        Future<List<Dish>> stockCheck = restaurant.tasks().submit(
                "Склад, стіл " + order.table(), () -> restaurant.warehouse().findStopList(order));
        Future<PaymentResult> payment = restaurant.tasks().submit(
                "Оплата, стіл " + order.table(), () -> restaurant.billing().process(order));

        Ticket ticket = replaceStopListDishes(order, stockCheck);
        if (ticket == null) {
            payment.cancel(true); // замовлення не відбудеться - оплату не чекаємо
            return;
        }
        if (!isPaid(ticket, payment)) {
            return;
        }

        // План кухні розраховується у фоні, поки чек стоїть у черзі до шефа
        Future<KitchenPlan> plan = restaurant.tasks().submit(
                "План, стіл " + ticket.table(), () -> KitchenPlanner.plan(ticket));
        restaurant.kitchenQueue().put(new KitchenOrder(ticket, plan));
        say("передав на кухню: %s", ticket);
    }

    /** Отримує стоп-лист зі складу та замінює страви. Повертає null, якщо заміна неможлива. */
    private Ticket replaceStopListDishes(Ticket order, Future<List<Dish>> stockCheck) throws InterruptedException {
        List<Dish> stopList;
        try {
            stopList = stockCheck.get(STOCK_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (ExecutionException | TimeoutException e) {
            stockCheck.cancel(true);
            say("склад не відповів, стіл №%d скасовано.", order.table());
            return null;
        }

        Ticket result = order;
        for (Dish dish : stopList) {
            // Сповіщення для офіціанта; шефа це не торкається
            say("СТОП-ЛИСТ: «%s» (стіл №%d) закінчилась, потрібна заміна.", dish, order.table());
            Optional<Dish> substitute = Menu.alternatives(dish).stream()
                    .filter(restaurant.warehouse()::isAvailable)
                    .findFirst();
            if (substitute.isEmpty()) {
                say("заміни для «%s» немає, стіл №%d скасовано.", dish, order.table());
                return null;
            }
            say("замінив «%s» на «%s» (стіл №%d).", dish, substitute.get(), order.table());
            result = result.replace(dish, substitute.get());
        }
        return result;
    }

    private boolean isPaid(Ticket ticket, Future<PaymentResult> payment) throws InterruptedException {
        try {
            PaymentResult result = payment.get(PAYMENT_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            say("оплата столу №%d (isDone=%b): %s", ticket.table(), payment.isDone(), result.info());
            return result.approved();
        } catch (TimeoutException e) {
            payment.cancel(true); // термінал завис - скасовуємо запит
            say("термінал не відповів, оплату столу №%d скасовано (isCancelled=%b).",
                    ticket.table(), payment.isCancelled());
        } catch (ExecutionException e) {
            say("помилка оплати столу №%d: %s", ticket.table(), e.getCause());
        }
        return false;
    }

    private void say(String format, Object... args) {
        System.out.printf("%s %s\n", Thread.currentThread().getName(), String.format(format, args));
    }
}
