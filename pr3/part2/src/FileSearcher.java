import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Пошук .txt файлів у директорії, які містять задане слово.
 */
public interface FileSearcher {

    List<String> search(Path dir, String word);

    static boolean isTxt(Path p) {
        return Files.isRegularFile(p) && p.getFileName().toString().endsWith(".txt");
    }

    static boolean containsWord(Path p, String word) {
        try {
            return Files.lines(p).anyMatch(l -> l.contains(word));
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
