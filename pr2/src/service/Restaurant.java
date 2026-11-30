package service;

import kitchen.KitchenOrder;
import model.Ticket;

import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingQueue;

/** Спільний стан ресторану, який використовують офіціанти та шеф-кухар. */
public class Restaurant {

    private volatile boolean isOpen = true; // false після 21:00

    private final Queue<Ticket> orders = new ConcurrentLinkedQueue<>();                   // замовлення столів
    private final BlockingQueue<KitchenOrder> kitchenQueue = new LinkedBlockingQueue<>(); // чеки для шефа
    private final Warehouse warehouse = new Warehouse();
    private final Billing billing = new Billing();
    private final BackgroundTasks tasks = new BackgroundTasks();

    public boolean isOpen() {
        return isOpen;
    }

    public void close() {
        isOpen = false;
    }

    public Queue<Ticket> orders() {
        return orders;
    }

    public BlockingQueue<KitchenOrder> kitchenQueue() {
        return kitchenQueue;
    }

    public Warehouse warehouse() {
        return warehouse;
    }

    public Billing billing() {
        return billing;
    }

    public BackgroundTasks tasks() {
        return tasks;
    }
}
