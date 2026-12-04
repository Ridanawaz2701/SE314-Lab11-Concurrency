package lab11;

public class Task2 {

    static class Counter {
        private int count = 0;

        public synchronized void increment() {
            count++;
        }

        public int getCount() {
            return count;
        }
    }

    // Unsafe version, only used to show the race condition
    static class UnsafeCounter {
        int count = 0;
        void increment() { count++; }
    }

    static void runThreads(Runnable job) throws InterruptedException {
        Thread[] threads = new Thread[3];
        for (int i = 0; i < 3; i++) {
            threads[i] = new Thread(job, "Thread-" + (i + 1));
            threads[i].start();
        }
        for (Thread t : threads) t.join();
    }

    public static void main(String[] args) throws InterruptedException {
        // Part A: required task (synchronized, 100 increments each)
        Counter counter = new Counter();
        runThreads(() -> {
            for (int i = 0; i < 100; i++) counter.increment();
        });
        System.out.println("Synchronized counter (expected 300): " + counter.getCount());

        // Part B: demo of the race condition (100000 increments each)
        UnsafeCounter unsafe = new UnsafeCounter();
        runThreads(() -> {
            for (int i = 0; i < 100000; i++) unsafe.increment();
        });
        System.out.println("Unsynchronized counter (expected 300000): " + unsafe.count);
    }
}