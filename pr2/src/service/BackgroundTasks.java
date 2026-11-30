package service;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/** Фоновий пул потоків для асинхронних сервісів та реєстр усіх Future для підсумкового звіту. */
public class BackgroundTasks {

    private record Entry(String name, Future<?> future) {
    }

    private static final int POOL_SIZE = 4; // 2 офіціанти × 2 паралельні задачі (склад + оплата)

    private final ExecutorService pool = Executors.newFixedThreadPool(POOL_SIZE);
    private final List<Entry> entries = new CopyOnWriteArrayList<>(); // потокобезпечний список

    /** Запускає Callable у пулі й одразу повертає Future (виклик не блокується). */
    public <T> Future<T> submit(String name, Callable<T> task) {
        Future<T> future = pool.submit(task);
        entries.add(new Entry(name, future));
        return future;
    }

    /** Завершує пул, дочекавшись усіх уже запущених задач. */
    public void shutdown() throws InterruptedException {
        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);
    }

    /** Виводить стан і результат кожної асинхронної задачі через isDone() та isCancelled(). */
    public void printReport() {
        System.out.println("\n=== Звіт про асинхронні задачі (Future) ===");
        for (Entry entry : entries) {
            Future<?> future = entry.future();
            System.out.printf("%-20s isDone=%-5b isCancelled=%-5b %s\n",
                    entry.name(), future.isDone(), future.isCancelled(), describeResult(future));
        }
    }

    private String describeResult(Future<?> future) {
        if (future.isCancelled()) {
            return "скасовано";
        }
        try {
            return String.valueOf(future.get());
        } catch (ExecutionException e) {
            return "помилка: " + e.getCause();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "перервано";
        }
    }
}
