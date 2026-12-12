import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

public class Main {

    private static final String[] ROOMS = {"Вітальня", "Спальня", "Кухня", "Ванна"};

    public static void main(String[] args) {
        long start = System.nanoTime();

        // Паралельно опитуємо всі 4 датчики
        List<CompletableFuture<Double>> sensors = Arrays.stream(ROOMS)
                .map(room -> CompletableFuture.supplyAsync(() -> readTemperature(room)))
                .toList();

        // Чекаємо на відповіді всіх датчиків
        CompletableFuture.allOf(sensors.toArray(new CompletableFuture<?>[0]))
                // Усі задачі вже завершені, тому join() одразу повертає показник
                .thenApply(v -> sensors.stream()
                        .mapToDouble(CompletableFuture::join)
                        // Підраховуємо середнє
                        .average()
                        .orElseThrow())
                .thenAccept(average -> System.out.printf("Середня температура в будинку: %.1f °C%n", average))
                // Головний потік чекає на завершення ланцюжка
                .join();

        long time = System.nanoTime() - start;
        System.out.printf("Загальний час виконання: %.3f мс%n", time / 1_000_000.0);
    }

    private static double readTemperature(String room) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int delay = random.nextInt(300, 1501);
        sleep(delay);
        double temperature = random.nextInt(180, 261) / 10.0;
        System.out.printf("Датчик «%s»: %.1f °C (відповів за %d мс)%n", room, temperature, delay);
        return temperature;
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
