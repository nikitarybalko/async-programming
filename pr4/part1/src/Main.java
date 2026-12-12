import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

public class Main {

    private static final int SIZE = 4;

    public static void main(String[] args) {
        CompletableFuture<Void> chain = CompletableFuture
                .runAsync(() -> {
                    long start = System.nanoTime();
                    System.out.printf("Починаємо обробку масиву розміру %dx%d%n", SIZE, SIZE);
                    printTime("повідомлення про старт", start);
                })
                .thenCompose(v -> CompletableFuture.supplyAsync(() -> {
                    long start = System.nanoTime();
                    int[][] arr = generateArray(SIZE);
                    printTime("генерація матриці", start);
                    return arr;
                }))
                .thenApplyAsync(arr -> {
                    long start = System.nanoTime();
                    System.out.println("Початкова матриця:");
                    printArray(arr);
                    printTime("вивід початкової матриці", start);
                    return arr;
                })
                .thenApplyAsync(arr -> {
                    long start = System.nanoTime();
                    int[][] res = changeMainDiagonal(arr);
                    printTime("заміна головної діагоналі", start);
                    return res;
                })
                .thenAcceptAsync(arr -> {
                    long start = System.nanoTime();
                    System.out.println("Матриця після заміни головної діагоналі на 0:");
                    printArray(arr);
                    printTime("вивід зміненої матриці", start);
                })
                .thenRunAsync(() -> {
                    long start = System.nanoTime();
                    System.out.println("Задачу успішно завершено");
                    printTime("повідомлення про завершення", start);
                });

        chain.join();
    }

    private static void printTime(String task, long start) {
        long time = System.nanoTime() - start;
        System.out.printf("Час виконання задачі «%s»: %.3f мс%n", task, time / 1_000_000.0);
    }

    private static int[][] generateArray(int size) {
        Random random = new Random();
        return IntStream.range(0, size)
                .mapToObj(i -> random.ints(size, 1, 100).toArray())
                .toArray(int[][]::new);
    }

    private static int[][] changeMainDiagonal(int[][] arr) {
        int length = arr.length;
        for (int i = 0; i < length; i++) {
            arr[i][i] = 0;
        }

        return arr;
    }

    private static void printArray(int[][] arr) {
        for (int[] ints : arr) {
            for (int el : ints) {
                String space = el < 10 ? "  " : " ";
                System.out.print(el + space);
            }
            System.out.println();
        }
    }
}
