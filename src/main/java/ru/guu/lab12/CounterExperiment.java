package ru.guu.lab12;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;


public final class CounterExperiment {

    private record Implementation(String name, Supplier<Incrementable> factory) {
    }

    private static final List<Implementation> IMPLEMENTATIONS = List.of(
            new Implementation("synchronized", Counter::new),
            new Implementation("AtomicInteger", AtomicCounter::new)
    );

    private static boolean allPassed = true;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Самостоятельная работа: два варианта счётчика ===");
        runSeries(10, 1000, 3);
        runSeries(3, 7, 3);
        timingObservation(10, 1000, 3);
        System.out.println(allPassed
                ? "\nИТОГ: все проверки совпали с ожидаемыми."
                : "\nИТОГ: есть расхождения, см. таблицу.");
        if (!allPassed) {
            System.exit(1);
        }
    }

    private static void runSeries(int threadCount, int increments, int repeats)
            throws InterruptedException {
        System.out.printf("%n--- Потоки: %d, увеличений на поток: %d, повторов: %d ---%n",
                threadCount, increments, repeats);
        System.out.printf("%-4s %-16s %-10s %-12s %-10s %-6s%n",
                "No", "Реализация", "Ожидалось", "Фактически", "Итог", "Время");
        for (int run = 1; run <= repeats; run++) {
            for (Implementation implementation : IMPLEMENTATIONS) {
                // Новый объект на каждый опыт: результат не должен накапливаться.
                Incrementable counter = implementation.factory().get();
                long start = System.nanoTime();
                runThreads(counter, threadCount, increments);
                long elapsedMillis = (System.nanoTime() - start) / 1_000_000;
                int expected = threadCount * increments;
                int actual = counter.get();
                boolean ok = expected == actual;
                allPassed &= ok;
                System.out.printf("%-4d %-16s %-10d %-12d %-10s %d мс%n",
                        run, implementation.name(), expected, actual,
                        ok ? "OK" : "FAIL", elapsedMillis);
            }
        }
    }

    /** Время измеряется отдельно: по нему нельзя делать вывод о превосходстве реализации. */
    private static void timingObservation(int threadCount, int increments, int repeats)
            throws InterruptedException {
        System.out.printf("%n--- Наблюдение за временем (%d потоков × %d), не доказательство%n",
                threadCount, increments);
        for (Implementation implementation : IMPLEMENTATIONS) {
            long total = 0;
            for (int run = 0; run < repeats; run++) {
                Incrementable counter = implementation.factory().get();
                long start = System.nanoTime();
                runThreads(counter, threadCount, increments);
                total += System.nanoTime() - start;
                if (counter.get() != threadCount * increments) {
                    allPassed = false;
                }
            }
            System.out.printf("%-16s среднее: %.2f мс%n",
                    implementation.name(), total / (double) repeats / 1_000_000.0);
        }
    }

    private static void runThreads(Incrementable counter, int threadCount, int increments)
            throws InterruptedException {
        List<Thread> threads = new ArrayList<>(threadCount);
        for (int i = 0; i < threadCount; i++) {
            threads.add(new Thread(() -> {
                for (int j = 0; j < increments; j++) {
                    counter.increment();
                }
            }, "Worker-" + i));
        }
        threads.forEach(Thread::start);
        for (Thread thread : threads) {
            thread.join();
        }
    }
}
