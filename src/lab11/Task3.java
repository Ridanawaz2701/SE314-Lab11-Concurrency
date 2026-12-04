package lab11;

import java.util.concurrent.CopyOnWriteArrayList;

public class Task3 {

    static class Writer extends Thread {
        private final CopyOnWriteArrayList<String> list;

        Writer(String name, CopyOnWriteArrayList<String> list) {
            super(name);
            this.list = list;
        }

        @Override
        public void run() {
            for (int i = 1; i <= 5; i++) {
                String item = getName() + "-item" + i;
                list.add(item);
                System.out.println(getName() + " added: " + item);
                try { Thread.sleep(50); } catch (InterruptedException e) { }
            }
        }
    }

    static class Reader extends Thread {
        private final CopyOnWriteArrayList<String> list;

        Reader(String name, CopyOnWriteArrayList<String> list) {
            super(name);
            this.list = list;
        }

        @Override
        public void run() {
            for (int i = 1; i <= 5; i++) {
                // Iterating while other threads add items is safe here
                StringBuilder sb = new StringBuilder();
                for (String s : list) sb.append(s).append(" ");
                System.out.println(getName() + " read (" + list.size() + " items): " + sb);
                try { Thread.sleep(70); } catch (InterruptedException e) { }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        CopyOnWriteArrayList<String> sharedList = new CopyOnWriteArrayList<>();

        Thread[] threads = {
            new Writer("Writer-1", sharedList),
            new Writer("Writer-2", sharedList),
            new Reader("Reader-1", sharedList),
            new Reader("Reader-2", sharedList)
        };

        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        System.out.println("Final list size (expected 10): " + sharedList.size());
    }
}