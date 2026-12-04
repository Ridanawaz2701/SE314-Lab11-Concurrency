package lab11;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class Task4 {

    static class BankAccount {
        private final AtomicInteger balance;

        BankAccount(int initialBalance) {
            balance = new AtomicInteger(initialBalance);
        }

        void deposit(int amount) {
            balance.addAndGet(amount);
        }

        // Withdraw only if enough money; compareAndSet makes the check + update atomic
        boolean withdraw(int amount) {
            while (true) {
                int current = balance.get();
                if (current < amount) return false;
                if (balance.compareAndSet(current, current - amount)) return true;
            }
        }

        int getBalance() {
            return balance.get();
        }
    }

    static final AtomicInteger totalDeposited = new AtomicInteger(0);
    static final AtomicInteger totalWithdrawn = new AtomicInteger(0);

    static class Client extends Thread {
        private final BankAccount account;
        private final Random random = new Random();

        Client(String name, BankAccount account) {
            super(name);
            this.account = account;
        }

        @Override
        public void run() {
            for (int i = 0; i < 10; i++) {
                int amount = random.nextInt(500) + 1;   // 1 to 500
                if (random.nextBoolean()) {
                    account.deposit(amount);
                    totalDeposited.addAndGet(amount);
                    System.out.println(getName() + " deposited " + amount
                            + " | balance: " + account.getBalance());
                } else {
                    if (account.withdraw(amount)) {
                        totalWithdrawn.addAndGet(amount);
                        System.out.println(getName() + " withdrew " + amount
                                + " | balance: " + account.getBalance());
                    } else {
                        System.out.println(getName() + " FAILED to withdraw " + amount
                                + " (insufficient funds)");
                    }
                }
                try { Thread.sleep(random.nextInt(50)); } catch (InterruptedException e) { }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        int initialBalance = 1000;
        BankAccount account = new BankAccount(initialBalance);

        Client[] clients = new Client[5];
        for (int i = 0; i < clients.length; i++) {
            clients[i] = new Client("Client-" + (i + 1), account);
            clients[i].start();
        }
        for (Client c : clients) c.join();

        int expected = initialBalance + totalDeposited.get() - totalWithdrawn.get();
        System.out.println("-----------------------------------");
        System.out.println("Initial balance : " + initialBalance);
        System.out.println("Total deposited : " + totalDeposited.get());
        System.out.println("Total withdrawn : " + totalWithdrawn.get());
        System.out.println("Expected balance: " + expected);
        System.out.println("Actual balance  : " + account.getBalance());
        System.out.println(expected == account.getBalance() ? "RESULT: Balance is correct." : "RESULT: Mismatch!");
    }
}