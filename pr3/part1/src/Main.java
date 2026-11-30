import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

public class Main {

    private static final int MIN_SIZE = 4;
    private static final int MAX_SIZE = 50_000_000;
    private static final int PRINT_LIMIT = 50;

    public static void main(String[] args) {
        int arrSize = askSize();
        int[] arr = new int[arrSize];
        fill(arr);

        System.out.println("Оригінал:");
        printArray(arr);

        // Версія 1: Work stealing (ForkJoinPool + RecursiveTask)
        run("Work stealing", new WorkStealingFinder(), arr);

        // Версія 2: Work dealing (ExecutorService з фіксованим пулом потоків)
        int threads = Runtime.getRuntime().availableProcessors();
        run("Work dealing (" + threads + " потоків)", new WorkDealingFinder(threads), arr);
    }

    // Запускає пошук, заміряє час виконання і виводить результат
    private static void run(String title, ElementFinder finder, int[] arr) {
        long start = System.nanoTime();
        int[] result = finder.find(arr);
        long time = System.nanoTime() - start;

        System.out.println("\n=== " + title + " ===");
        System.out.println("Всі елементи масиву, які менші за три попередніх:");
        printArray(result);
        System.out.println("Знайдено: " + result.length);
        System.out.printf("Час виконання: %.3f мс%n", time / 1_000_000.0);
    }

    private static int askSize() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.printf("Введіть розмір масиву (від %d до %d елементів): ", MIN_SIZE, MAX_SIZE);
            if (!scanner.hasNextLine()) {
                System.out.println("\nВведення завершено, розмір масиву не задано.");
                System.exit(1);
            }
            String line = scanner.nextLine().trim().replace("_", "");

            int arrSize;
            try {
                arrSize = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                if (line.matches("-\\d+")) {
                    System.out.println("Помилка: розмір масиву має бути не менше " + MIN_SIZE);
                } else if (line.matches("\\+?\\d+")) {
                    System.out.println("Помилка: розмір масиву має бути не більше " + MAX_SIZE);
                } else {
                    System.out.println("Помилка: потрібно ввести ціле число, а не \"" + line + "\"");
                }
                continue;
            }

            if (arrSize < MIN_SIZE) {
                System.out.println("Помилка: розмір масиву має бути не менше " + MIN_SIZE);
            } else if (arrSize > MAX_SIZE) {
                System.out.println("Помилка: розмір масиву має бути не більше " + MAX_SIZE);
            } else {
                return arrSize;
            }
        }
    }

    // Виводить масив повністю, якщо він невеликий, інакше — лише перші PRINT_LIMIT елементів
    private static void printArray(int[] arr) {
        if (arr.length <= PRINT_LIMIT) {
            System.out.println(Arrays.toString(arr));
        } else {
            String head = Arrays.toString(Arrays.copyOf(arr, PRINT_LIMIT));
            System.out.println(head.substring(0, head.length() - 1)
                    + ", ... ] (показано перші " + PRINT_LIMIT + " з " + arr.length + ")");
        }
    }

    private static void fill(int[] arr) {
        Random random = new Random();
        for (int i = 0; i < arr.length; i++) {
            arr[i] = random.nextInt(1, 100);
        }
    }
}
