import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class Main {

    private static final int EMPLOYEE_ID = 2;

    private static final Map<Integer, String> NAMES = Map.of(
            1, "Іван Петренко",
            2, "Олена Коваль",
            3, "Андрій Шевчук"
    );

    private static final Map<Integer, String> POSITIONS = Map.of(
            1, "Тестувальник",
            2, "Java-розробник",
            3, "Менеджер проєкту"
    );

    public static void main(String[] args) {
        long start = System.nanoTime();

        CompletableFuture<String> nameFuture = CompletableFuture.supplyAsync(() -> loadName(EMPLOYEE_ID));
        CompletableFuture<String> positionFuture = CompletableFuture.supplyAsync(() -> loadPosition(EMPLOYEE_ID));

        nameFuture
                .thenCombine(positionFuture, (name, position) -> name + " – " + position)
                .thenAccept(employee -> System.out.println("Співробітник: " + employee))
                .join();

        long time = System.nanoTime() - start;
        System.out.printf("Загальний час виконання: %.3f мс%n", time / 1_000_000.0);
    }

    private static String loadName(int id) {
        sleep(1000);
        String name = NAMES.get(id);
        System.out.println("Ім'я отримано з бази: " + name);
        return name;
    }

    private static String loadPosition(int id) {
        sleep(700);
        String position = POSITIONS.get(id);
        System.out.println("Посаду отримано з бази: " + position);
        return position;
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
