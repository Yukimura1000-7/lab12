package ru.guu.lab12;

public class MyThread extends Thread {

    private static final int ITERATIONS = 10;
    private static final long PAUSE_MILLIS = 100;

    public MyThread(String name) {
        super(name);
    }

    @Override
    public void run() {
        for (int i = 1; i <= ITERATIONS; i++) {
            System.out.println("[" + getName() + "] сообщение " + i + " из " + ITERATIONS);
            try {
                Thread.sleep(PAUSE_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("[" + getName() + "] прерван, завершаю работу");
                return;
            }
        }
    }
}
