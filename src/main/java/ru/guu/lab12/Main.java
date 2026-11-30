package ru.guu.lab12;

import java.util.ArrayList;
import java.util.List;

public final class Main {

    private static final int THREADS = 10;
    private static final int INCREMENTS_PER_THREAD = 1000;

    public static void main(String[] args) throws InterruptedException {
        part1Threads();
        part1Runnable();
        part2SynchronizedCounter();
        part2LockCounter();
        part3Bank();
    }

    private static void part1Threads() throws InterruptedException {
        System.out.println("\n=== Часть 1а: три потока через Thread ===");
        List<Thread> threads = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            threads.add(new MyThread("Thread-" + i));
        }
        threads.forEach(Thread::start);
        for (Thread thread : threads) {
            thread.join();
        }
        System.out.println("Все потоки Thread завершены.");
    }

    private static void part1Runnable() throws InterruptedException {
        System.out.println("\n=== Часть 1б: три потока через Runnable ===");
        List<Thread> threads = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            threads.add(new Thread(new MyRunnable("Task-" + i), "Runnable-" + i));
        }
        threads.forEach(Thread::start);
        for (Thread thread : threads) {
            thread.join();
        }
        System.out.println("Все потоки Runnable завершены.");
    }

    private static void part2SynchronizedCounter() throws InterruptedException {
        System.out.println("\n=== Часть 2: Counter с synchronized ===");
        Counter counter = new Counter();
        runIncrements(counter, THREADS, INCREMENTS_PER_THREAD);
        System.out.println("Ожидалось: " + (THREADS * INCREMENTS_PER_THREAD)
                + ", получено: " + counter.get());
    }

    private static void part2LockCounter() throws InterruptedException {
        System.out.println("\n=== Часть 3: Counter с ReentrantLock ===");
        LockCounter counter = new LockCounter();
        runIncrements(counter, THREADS, INCREMENTS_PER_THREAD);
        System.out.println("Ожидалось: " + (THREADS * INCREMENTS_PER_THREAD)
                + ", получено: " + counter.get());
    }

    private static void part3Bank() throws InterruptedException {
        System.out.println("\n=== Банк: баланс 1000, пополнение 200, снятие 100 ===");
        BankAccount account = new BankAccount(1000);
        DepositThread deposit = new DepositThread(account, 200, "Deposit-200");
        WithdrawThread withdraw = new WithdrawThread(account, 100, "Withdraw-100");

        deposit.start();
        withdraw.start();
        deposit.join();
        withdraw.join();

        System.out.println("Баланс после операций: " + account.getBalance()
                + " (ожидалось 1100)");

        System.out.println("\n=== Проверка отказа: снятие 5000 при балансе "
                + account.getBalance() + " ===");
        WithdrawThread tooMuch = new WithdrawThread(account, 5000, "Withdraw-5000");
        tooMuch.start();
        tooMuch.join();
        System.out.println("Операция успешна: " + tooMuch.isSuccess()
                + ", баланс: " + account.getBalance());

        System.out.println("\n=== Проверка отрицательной суммы ===");
        try {
            account.deposit(-50);
        } catch (IllegalArgumentException e) {
            System.out.println("Ожидаемая ошибка: " + e.getMessage());
        }

        System.out.println("\n=== Закрытие счёта ===");
        account.close();
        try {
            account.deposit(100);
        } catch (IllegalStateException e) {
            System.out.println("Ожидаемая ошибка: " + e.getMessage());
        }
        System.out.println("Итоговый баланс: " + account.getBalance() + ", закрыт: " + account.isClosed());
    }

    /** Запускает потоки, каждый делает increments увеличений, и ждёт все через join. */
    private static void runIncrements(Incrementable counter, int threadCount, int increments)
            throws InterruptedException {
        List<Thread> threads = new ArrayList<>(threadCount);
        for (int i = 0; i < threadCount; i++) {
            threads.add(new Thread(() -> {
                for (int j = 0; j < increments; j++) {
                    counter.increment();
                }
            }, "Counter-" + i));
        }
        threads.forEach(Thread::start);
        for (Thread thread : threads) {
            thread.join();
        }
    }
}
