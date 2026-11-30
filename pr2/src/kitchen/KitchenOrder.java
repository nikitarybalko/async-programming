package kitchen;

import model.Ticket;

import java.util.concurrent.Future;

/** Чек, переданий на кухню, разом з планом, який ще може розраховуватися у фоні. */
public record KitchenOrder(Ticket ticket, Future<KitchenPlan> plan) {

    /** Маркер завершення: після нього шеф більше не чекає чеків. */
    public static final KitchenOrder END = new KitchenOrder(null, null);
}
