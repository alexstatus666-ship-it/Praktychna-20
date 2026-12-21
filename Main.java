import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

public class Main {
    static final BufferedReader in = new BufferedReader(
            new InputStreamReader(System.in, StandardCharsets.UTF_8));

    static int number(String prompt, int min, int max) throws IOException {
        while (true) {
            System.out.print(prompt);
            String line = in.readLine();
            if (line == null) throw new EOFException();
            try {
                int value = Integer.parseInt(line.strip());
                if (value >= min && value <= max) return value;
                System.out.println("Введіть число від " + min + " до " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Потрібне ціле число.");
            }
        }
    }

    static boolean after(int a, int b, boolean up) {
        return up ? a > b : a < b;
    }

    static void swap(int[] a, int i, int j) {
        int value = a[i];
        a[i] = a[j];
        a[j] = value;
    }

    static void bubble(int[] a, boolean up) {
        for (int end = a.length - 1; end > 0; end--) {
            boolean changed = false;
            for (int i = 0; i < end; i++) {
                if (after(a[i], a[i + 1], up)) {
                    swap(a, i, i + 1);
                    changed = true;
                }
            }
            if (!changed) break;
        }
    }

    static void insertion(int[] a, boolean up) {
        for (int i = 1; i < a.length; i++) {
            int value = a[i];
            int j = i;
            while (j > 0 && after(a[j - 1], value, up)) {
                a[j] = a[j - 1];
                j--;
            }
            a[j] = value;
        }
    }

    static void selection(int[] a, boolean up) {
        for (int i = 0; i < a.length - 1; i++) {
            int best = i;
            for (int j = i + 1; j < a.length; j++) {
                if (after(a[best], a[j], up)) best = j;
            }
            swap(a, i, best);
        }
    }

    interface Sort {
        void run(int[] a, boolean up);
    }

    static void measure(String name, int[] original, boolean up, Sort sort) {
        int[] copy = original.clone();
        LocalTime start = LocalTime.now();
        long tick = System.nanoTime();
        sort.run(copy, up);
        long elapsed = System.nanoTime() - tick;
        LocalTime finish = LocalTime.now();
        long ns = Duration.between(start, finish).toNanos();
        // Для дуже коротких операцій обидві позначки часу можуть збігтися.
        if (ns <= 0) ns = elapsed;
        System.out.println(name + ": " + Arrays.toString(copy));
        System.out.printf("Час для %d елементів: %.6f мс (%d нс)%n", copy.length, ns / 1_000_000.0, ns);
    }

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.out.println("=== Практична №20 | Сортування масиву ===");
        try {
            int size = number("Кількість елементів (1–50000): ", 1, 50000);
            int min = number("Мінімум: ", Integer.MIN_VALUE, Integer.MAX_VALUE);
            int max = number("Максимум: ", min, Integer.MAX_VALUE);
            boolean up = number("1 За зростанням   2 За спаданням: ", 1, 2) == 1;
            int[] original = new int[size];
            for (int i = 0; i < size; i++) {
                original[i] = (int) ThreadLocalRandom.current().nextLong(min, (long) max + 1);
            }
            System.out.println("До сортування: " + Arrays.toString(original));
            measure("Бульбашкою", original, up, Main::bubble);
            measure("Вставками", original, up, Main::insertion);
            measure("Вибором", original, up, Main::selection);
        } catch (EOFException e) {
            System.out.println("Введення завершено.");
        } catch (IOException e) {
            System.out.println("Помилка введення: " + e.getMessage());
        }
    }
}
