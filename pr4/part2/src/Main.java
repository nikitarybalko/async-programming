import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Main {

    private static final int WORD_COUNT = 20;
    private static final int MIN_LENGTH = 3;
    private static final int MAX_LENGTH = 12;
    private static final String VOWELS = "aeiouy";

    public static void main(String[] args) {
        long start = System.nanoTime();

        CompletableFuture<Void> chain = CompletableFuture
                .supplyAsync(Main::generateWords)
                .thenApplyAsync(words -> {
                    System.out.println("Початковий список із " + words.size() + " випадкових слів:");
                    System.out.println(words);
                    return words;
                })
                .thenApplyAsync(Main::findWordWithMostConsonants)
                .thenAcceptAsync(word -> {
                    System.out.println("Слово з найбільшою кількістю приголосних літер: " + word);
                    System.out.println("Кількість приголосних у ньому: " + countConsonants(word));
                })
                .thenRunAsync(() -> {
                    long time = System.nanoTime() - start;
                    System.out.printf("Загальний час роботи всіх асинхронних операцій: %.3f мс%n", time / 1_000_000.0);
                });

        chain.join();
    }

    private static List<String> generateWords() {
        Random random = new Random();
        return IntStream.range(0, WORD_COUNT)
                .mapToObj(i -> generateWord(random))
                .toList();
    }

    private static String generateWord(Random random) {
        int length = random.nextInt(MIN_LENGTH, MAX_LENGTH + 1);
        return random.ints(length, 'a', 'z' + 1)
                .mapToObj(Character::toString)
                .collect(Collectors.joining());
    }

    // Якщо кілька слів мають однакову кількість приголосних, повертається перше з них
    private static String findWordWithMostConsonants(List<String> words) {
        String result = words.getFirst();
        for (String word : words) {
            if (countConsonants(word) > countConsonants(result)) {
                result = word;
            }
        }
        return result;
    }

    private static long countConsonants(String word) {
        return word.chars()
                .filter(letter -> VOWELS.indexOf(letter) < 0)
                .count();
    }
}
