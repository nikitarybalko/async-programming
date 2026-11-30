package model;

/** Результат оплати: підтверджена чи ні та пояснення (токен банку, причина відмови). */
public record PaymentResult(boolean approved, String info) {
}
