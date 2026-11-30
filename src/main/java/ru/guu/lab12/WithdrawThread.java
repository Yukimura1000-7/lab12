package ru.guu.lab12;


public class WithdrawThread extends Thread {

    private final BankAccount account;
    private final long amount;
    private volatile boolean success;

    public WithdrawThread(BankAccount account, long amount, String name) {
        super(name);
        this.account = account;
        this.amount = amount;
    }

    @Override
    public void run() {
        try {
            success = account.withdraw(amount);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("[" + getName() + "] операция не выполнена: " + e.getMessage());
        }
    }

    public boolean isSuccess() {
        return success;
    }
}
