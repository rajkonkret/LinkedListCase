import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public class ProcessArrayBenchmark {

    public static void main(String[] args) {

        int size = 1_000_000;

        int[] input = generateInput(size);

        System.out.println("Input size: " + input.length);
        System.out.println();

        // Warm-up JVM
        int[] warmup = generateInput(20_000);

        processArrayArrayList(warmup);
        processArrayLinkedList(warmup);
        processArrayFenwick(warmup);

        System.out.println("=== BENCHMARK ===");

        long start;
        long end;

        start = System.nanoTime();
        List<Integer> resultArrayList =
                processArrayArrayList(input);
        end = System.nanoTime();

        double arrayListTime =
                (end - start) / 1_000_000.0;

        System.out.printf(
                "ArrayList:  %.3f ms%n",
                arrayListTime
        );


        start = System.nanoTime();
        List<Integer> resultLinkedList =
                processArrayLinkedList(input);
        end = System.nanoTime();

        double linkedListTime =
                (end - start) / 1_000_000.0;

        System.out.printf(
                "LinkedList: %.3f ms%n",
                linkedListTime
        );


        start = System.nanoTime();
        List<Integer> resultFenwick =
                processArrayFenwick(input);
        end = System.nanoTime();

        double fenwickTime =
                (end - start) / 1_000_000.0;

        System.out.printf(
                "Fenwick:    %.3f ms%n",
                fenwickTime
        );

        System.out.println();
        System.out.println(
                "Result size: "
                        + resultFenwick.size()
        );

        System.out.println(
                "ArrayList == LinkedList: "
                        + resultArrayList.equals(resultLinkedList)
        );

        System.out.println(
                "ArrayList == Fenwick: "
                        + resultArrayList.equals(resultFenwick)
        );
    }


    // =========================================================
    // 1. ARRAYLIST
    // =========================================================

    public static List<Integer> processArrayArrayList(
            int[] input
    ) {

        List<Integer> result =
                new ArrayList<>();

        for (int value : input) {

            if (value < 0) {

                result.add(value);

            } else if (value > 0) {

                int index = value - 1;

                if (index < result.size()) {
                    result.remove(index);
                }
            }
        }

        return result;
    }


    // =========================================================
    // 2. LINKEDLIST
    // =========================================================

    public static List<Integer> processArrayLinkedList(
            int[] input
    ) {

        LinkedList<Integer> result =
                new LinkedList<>();

        for (int value : input) {

            if (value < 0) {

                result.addLast(value);

            } else if (value > 0) {

                int index = value - 1;

                if (index < result.size()) {
                    result.remove(index);
                }
            }
        }

        return result;
    }


    // =========================================================
    // 3. FENWICK TREE
    // =========================================================

    public static List<Integer> processArrayFenwick(
            int[] input
    ) {

        int n = input.length;

        /*
         * values przechowuje wszystkie dodane
         * wartości ujemne.
         */
        int[] values = new int[n];

        /*
         * alive mówi, czy dany element
         * nadal istnieje.
         */
        boolean[] alive = new boolean[n];

        FenwickTree fenwick =
                new FenwickTree(n);

        int insertedCount = 0;
        int activeCount = 0;

        for (int value : input) {

            if (value < 0) {

                values[insertedCount] = value;

                alive[insertedCount] = true;

                /*
                 * Fenwick jest indeksowany od 1.
                 */
                fenwick.add(
                        insertedCount + 1,
                        1
                );

                insertedCount++;
                activeCount++;

            } else if (value > 0) {

                /*
                 * Jeśli n-ty element istnieje.
                 */
                if (value <= activeCount) {

                    /*
                     * Znajdź fizyczną pozycję
                     * n-tego aktywnego elementu.
                     */
                    int position =
                            fenwick.findByOrder(value);

                    /*
                     * position jest 1-based.
                     */
                    alive[position - 1] = false;

                    /*
                     * Usuń logicznie element.
                     */
                    fenwick.add(
                            position,
                            -1
                    );

                    activeCount--;
                }
            }
        }

        /*
         * Na końcu tworzymy właściwy wynik.
         */
        List<Integer> result =
                new ArrayList<>(activeCount);

        for (int i = 0;
             i < insertedCount;
             i++) {

            if (alive[i]) {
                result.add(values[i]);
            }
        }

        return result;
    }


    // =========================================================
    // FENWICK TREE
    // =========================================================

    static class FenwickTree {

        private final int[] tree;

        public FenwickTree(int size) {

            tree =
                    new int[size + 1];
        }


        /*
         * Dodaje delta do pozycji index.
         *
         * delta = 1  -> element istnieje
         * delta = -1 -> element usunięty
         */
        public void add(
                int index,
                int delta
        ) {

            while (index < tree.length) {

                tree[index] += delta;

                index +=
                        index & -index;
            }
        }


        /*
         * Znajduje pozycję k-tego
         * aktywnego elementu.
         *
         * Przykład:
         *
         * alive:
         *
         * 1 0 1 1 0 1
         *
         * findByOrder(1) -> 1
         * findByOrder(2) -> 3
         * findByOrder(3) -> 4
         * findByOrder(4) -> 6
         */
        public int findByOrder(int k) {

            int index = 0;

            int bit =
                    Integer.highestOneBit(
                            tree.length - 1
                    );

            while (bit != 0) {

                int next =
                        index + bit;

                if (next < tree.length
                        && tree[next] < k) {

                    index = next;

                    k -= tree[next];
                }

                bit >>= 1;
            }

            return index + 1;
        }
    }


    // =========================================================
    // GENERATOR DANYCH
    // =========================================================

    private static int[] generateInput(
            int size
    ) {

        Random random =
                new Random(12345);

        int[] input =
                new int[size];

        for (int i = 0;
             i < size;
             i++) {

            /*
             * Około połowa ujemnych,
             * połowa dodatnich.
             */
            if (random.nextBoolean()) {

                /*
                 * Większość ujemnych
                 * w zakresie -1..-255.
                 */
                input[i] =
                        -(random.nextInt(255) + 1);

            } else {

                /*
                 * 95% dodatnich:
                 * 1..255
                 *
                 * 5%:
                 * większe wartości
                 */
                if (random.nextInt(100) < 95) {

                    input[i] =
                            random.nextInt(255) + 1;

                } else {

                    input[i] =
                            random.nextInt(100_000) + 256;
                }
            }
        }

        return input;
    }
}