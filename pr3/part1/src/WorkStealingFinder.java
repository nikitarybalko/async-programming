import java.util.Arrays;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

/**
 * Work stealing: ForkJoinPool рекурсивно ділить задачу на підзадачі,
 * а вільні потоки забирають (крадуть) підзадачі з черг зайнятих потоків.
 */
public class WorkStealingFinder implements ElementFinder {

    @Override
    public int[] find(int[] arr) {
        try (ForkJoinPool pool = ForkJoinPool.commonPool()) {
            RecursiveTask<int[]> recursiveTask = new CustomRecursiveTask(arr, 0, arr.length);
            return pool.invoke(recursiveTask);
        }
    }

    public static class CustomRecursiveTask extends RecursiveTask<int[]> {

        private static final int THRESHOLD = 1000;
        private final int[] arr;
        private final int start;
        private final int end;

        public CustomRecursiveTask(int[] arr, int start, int end) {
            this.arr = arr;
            this.start = start;
            this.end = end;
        }

        @Override
        protected int[] compute() {
            if ((end - start) <= THRESHOLD) {
                int[] result = new int[end-start];
                int count = 0;
                for (int i = Math.max(start, 3); i < end; i++) {
                    if (arr[i] < arr[i-3] && arr[i] < arr[i-2] && arr[i] < arr[i-1]) {
                        result[count] = arr[i];
                        count++;
                    }
                }
                return Arrays.copyOf(result, count);
            } else {
                int mid = (start + end) >>> 1;
                CustomRecursiveTask left = new CustomRecursiveTask(arr, start, mid);
                CustomRecursiveTask right = new CustomRecursiveTask(arr, mid, end);

                left.fork();
                int[] rightResult = right.compute();
                int[] leftResult = left.join();

                int[] result = new int[leftResult.length + rightResult.length];

                System.arraycopy(leftResult, 0, result, 0, leftResult.length);
                System.arraycopy(rightResult, 0, result, leftResult.length, rightResult.length);

                return result;
            }
        }
    }
}
