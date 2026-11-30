package service;

import model.PaymentResult;
import model.Ticket;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Облік чеків: авторизація оплати на платіжному терміналі або запис на баланс столу. */
public class Billing {

    private static final int DECLINED_TABLE = 3; // банк відмовляє (недостатньо коштів)
    private static final int HANGING_TABLE = 6;  // термінал не відповідає (для демонстрації скасування)

    private final Map<Integer, Integer> tableBalances = new ConcurrentHashMap<>();

    /** Реєструє чек і проводить оплату. Виконується як Callable у фоновому пулі. */
    public PaymentResult process(Ticket ticket) throws InterruptedException {
        if (!ticket.payNow()) {
            tableBalances.merge(ticket.table(), ticket.total(), Integer::sum);
            return new PaymentResult(true, "чек записано на баланс столу");
        }

        Thread.sleep(ticket.table() == HANGING_TABLE ? 3000 : 400); // запит до банку

        if (ticket.table() == DECLINED_TABLE) {
            return new PaymentResult(false, "недостатньо коштів");
        }
        return new PaymentResult(true, "токен TX-" + ticket.table() + "-" + ticket.total());
    }

    public Map<Integer, Integer> tableBalances() {
        return tableBalances;
    }
}
