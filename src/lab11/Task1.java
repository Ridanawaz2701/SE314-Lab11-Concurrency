package lab11;

public class Task1 {

    // Way 1: extending the Thread class
    static class NumberThread extends Thread {
        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println("Number thread  -> " + i);
                try { Thread.sleep(100); } catch (InterruptedException e) { }
            }
        }
    }

    // Way 2: implementing the Runnable interface
    static class SquareTask implements Runnable {
        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println("Square thread  -> " + (i * i));
                try { Thread.sleep(100); } catch (InterruptedException e) { }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread t1 = new NumberThread();
        Thread t2 = new Thread(new SquareTask());

        t1.start();
        t2.start();

        t1.join();
        t2.join();
        System.out.println("Both threads finished.");
    }
}