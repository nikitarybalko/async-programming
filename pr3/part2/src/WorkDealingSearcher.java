import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Work dealing: головний потік спочатку збирає список усіх .txt файлів,
 * ділить його на рівні частини (по одній на кожен потік пулу) і сам роздає їх потокам.
 * Потоки не забирають роботу один в одного — кожен перевіряє лише свою частину.
 */
public class WorkDealingSearcher implements FileSearcher {

    private final int threadCount;

    public WorkDealingSearcher(int threadCount) {
        this.threadCount = threadCount;
    }

    @Override
    public List<String> search(Path dir, String word) {
        List<String> found = new ArrayList<>();
        try (ExecutorService executor = Executors.newFixedThreadPool(threadCount)) {
            List<Path> paths = Files.walk(dir)
                    .filter(FileSearcher::isTxt)
                    .toList();

            // Роздаємо частини списку файлів потокам
            List<Future<List<String>>> futures = new ArrayList<>();
            int chunkSize = (paths.size() + threadCount - 1) / threadCount;
            for (int start = 0; start < paths.size(); start += chunkSize) {
                List<Path> chunk = paths.subList(start, Math.min(start + chunkSize, paths.size()));
                futures.add(executor.submit(() -> {
                    List<String> result = new ArrayList<>();
                    for (Path p : chunk) {
                        if (FileSearcher.containsWord(p, word)) {
                            result.add(p.toString());
                        }
                    }
                    return result;
                }));
            }

            // Збираємо результати
            for (Future<List<String>> future : futures) {
                found.addAll(future.get());
            }
        } catch (IOException | ExecutionException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return found;
    }
}
