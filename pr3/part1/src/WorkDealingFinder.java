import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Work dealing: головний потік заздалегідь ділить масив на рівні частини
 * (по одній на кожен потік пулу) і сам роздає їх потокам.
 * Потоки не забирають роботу один в одного — кожен виконує лише свою частину.
 */
public class WorkDealingFinder implements ElementFinder {

    private final int threadCount;

    public WorkDealingFinder(int threadCount) {
        this.threadCount = threadCount;
    }

    @Override
    public int[] find(int[] arr) {
        try (ExecutorService executor = Executors.newFixedThreadPool(threadCount)) {
            List<Future<int[]>> futures = new ArrayList<>();
            int chunkSize = (arr.length + threadCount - 1) / threadCount;

            // Роздаємо частини масиву потокам
            for (int start = 0; start < arr.length; start += chunkSize) {
                int end = Math.min(start + chunkSize, arr.length);
                futures.add(executor.submit(new ChunkTask(arr, start, end)));
            }

            // Збираємо результати в порядку частин, щоб зберегти порядок елементів
            List<int[]> parts = new ArrayList<>();
            int total = 0;
            for (Future<int[]> future : futures) {
                int[] part = future.get();
                parts.add(part);
                total += part.length;
            }

            int[] result = new int[total];
            int pos = 0;
            for (int[] part : parts) {
                System.arraycopy(part, 0, result, pos, part.length);
                pos += part.length;
            }
            return result;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Обчислення перервано", e);
        } catch (ExecutionException e) {
            throw new RuntimeException("Помилка під час обчислення", e.getCause());
        }
    }

    /** Підзадача: знайти в [start, end) елементи, менші за три попередні. */
    private static class ChunkTask implements Callable<int[]> {
        private final int[] arr;
        private final int start;
        private final int end;

        ChunkTask(int[] arr, int start, int end) {
            this.arr = arr;
            this.start = start;
            this.end = end;
        }

        @Override
        public int[] call() {
            int[] result = new int[end - start];
            int count = 0;
            for (int i = Math.max(start, 3); i < end; i++) {
                if (arr[i] < arr[i-3] && arr[i] < arr[i-2] && arr[i] < arr[i-1]) {
                    result[count++] = arr[i];
                }
            }
            return Arrays.copyOf(result, count);
        }
    }
}
