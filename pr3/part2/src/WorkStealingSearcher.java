import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

/**
 * Work stealing: кожен файл і кожна папка — окрема задача RecursiveTask.
 * Задача папки створює (fork) підзадачі для всього, що в ній лежить,
 * а вільні потоки ForkJoinPool забирають (крадуть) підзадачі з черг зайнятих потоків.
 */
public class WorkStealingSearcher implements FileSearcher {

    @Override
    public List<String> search(Path dir, String word) {
        return ForkJoinPool.commonPool().invoke(new PathTask(dir, word));
    }

    private static class PathTask extends RecursiveTask<List<String>> {
        private final Path path;
        private final String word;

        PathTask(Path path, String word) {
            this.path = path;
            this.word = word;
        }

        @Override
        protected List<String> compute() {
            // Файл: перевіряємо сам файл
            if (!Files.isDirectory(path)) {
                if (FileSearcher.isTxt(path) && FileSearcher.containsWord(path, word)) {
                    return List.of(path.toString());
                }
                return List.of();
            }

            // Папка: для кожного вкладеного файлу чи папки створюємо підзадачу
            List<PathTask> subtasks = new ArrayList<>();
            try {
                for (Path p : Files.list(path).toList()) {
                    PathTask task = new PathTask(p, word);
                    task.fork();
                    subtasks.add(task);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }

            // Збираємо результати підзадач
            List<String> found = new ArrayList<>();
            for (PathTask task : subtasks) {
                found.addAll(task.join());
            }
            return found;
        }
    }
}
