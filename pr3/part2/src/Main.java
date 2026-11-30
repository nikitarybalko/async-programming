import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Path path = askDirectory();
        String wordToFind = ask("Введіть слово, яке необхідно знайти:");

        // Версія 1: Work stealing (ForkJoinPool + RecursiveTask)
        run("Work stealing", new WorkStealingSearcher(), path, wordToFind);

        // Версія 2: Work dealing (ExecutorService з фіксованим пулом потоків)
        int threads = Runtime.getRuntime().availableProcessors();
        run("Work dealing (" + threads + " потоків)", new WorkDealingSearcher(threads), path, wordToFind);
    }

    // Запускає пошук, заміряє час виконання і виводить результат
    private static void run(String title, FileSearcher searcher, Path path, String wordToFind) {
        long start = System.nanoTime();
        List<String> files = searcher.search(path, wordToFind);
        long time = System.nanoTime() - start;

        System.out.println("\n=== " + title + " ===");
        System.out.printf("Файлів, які містять слово %s: %d\n", wordToFind, files.size());
//        System.out.println(files);
        System.out.printf("Час виконання: %.3f мс%n", time / 1_000_000.0);
    }

    private static Path askDirectory() {
        while (true) {
            String rawPath = ask("Введіть абсолютний шлях до директорії:");
            Path path = Path.of(rawPath);
            if (Files.isDirectory(path)) {
                return path;
            }
            System.out.println(String.format("Шляху %s не існує, або він не є директорією", rawPath));
        }
    }

    private static String ask(String prompt) {
        while (true) {
            System.out.println(prompt);
            String line = scanner.nextLine();
            if (!line.isBlank()) {
                return line;
            }
        }
    }
}
