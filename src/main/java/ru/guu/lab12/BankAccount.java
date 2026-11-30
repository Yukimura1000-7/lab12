package ru.guu.lab12;


public class BankAccount {

    private long balance;
    private boolean closed;

    public BankAccount(long initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Начальный баланс не может быть отрицательным");
        }
        this.balance = initialBalance;
    }

    public synchronized void deposit(long amount) {
        requireOpen();
        requirePositive(amount);
        balance += amount;
        System.out.printf("Пополнение %d: баланс %d%n", amount, balance);
    }

    /**
     * Снимает средства, если их достаточно.
     *
     * @return true, если операция выполнена; false, если средств недостаточно
     */
    public synchronized boolean withdraw(long amount) {
        requireOpen();
        requirePositive(amount);
        if (amount > balance) {
            System.out.printf("Снятие %d отклонено: недостаточно средств (баланс %d)%n", amount, balance);
            return false;
        }
        balance -= amount;
        System.out.printf("Снятие %d: баланс %d%n", amount, balance);
        return true;
    }

    public synchronized long getBalance() {
        return balance;
    }

    /** Закрытие счёта: дальнейшие операции запрещены. */
    public synchronized void close() {
        closed = true;
        System.out.println("Счёт закрыт.");
    }

    public synchronized boolean isClosed() {
        return closed;
    }

    private void requireOpen() {
        if (closed) {
            throw new IllegalStateException("Счёт закрыт, операция невозможна");
        }
    }

    private static void requirePositive(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной, получено: " + amount);
        }
    }
}
