package ru.guu.lab12;

public class MyRunnable implements Runnable {

    private static final int ITERATIONS = 10;
    private static final long PAUSE_MILLIS = 100;

    private final String label;

    public MyRunnable(String label) {
        this.label = label;
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        for (int i = 1; i <= ITERATIONS; i++) {
            System.out.println("[" + threadName + "/" + label + "] сообщение " + i + " из " + ITERATIONS);
            try {
                Thread.sleep(PAUSE_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("[" + threadName + "/" + label + "] прерван, завершаю работу");
                return;
            }
        }
    }
}
