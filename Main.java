import java.util.Random;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Account account = new Account(0.0);
        DepositThread depositThread = new DepositThread(account);
        depositThread.start();

        double amountToWithdraw = 2000;

        account.withdraw(amountToWithdraw);
        depositThread.join();

        System.out.println("Баланс: " + account.getBalance());
    }
}

class Account {
    private double balance;
    private volatile boolean target = false;

    public Account(double Balance) {
        this.balance = Balance;
    }

    public synchronized void deposit(double amount) {
        if (target) return;
        balance += amount;
        System.out.println("Пополнение: " + amount + " | Баланс: " + balance);
        notifyAll();
    }

    public synchronized void withdraw(double amount) throws InterruptedException {
        waitForBalance(amount);
        balance -= amount;
        System.out.println("Снятие: " + amount + " | Баланс: " + balance);
        target = true;
    }

    public synchronized void waitForBalance(double requiredAmount) throws InterruptedException {
        while (balance < requiredAmount) {
            if (target) return;
            wait();
        }
    }

    public synchronized double getBalance() {
        return balance;
    }

    public boolean isTarget() {
        return target;
    }
}
class DepositThread extends Thread {
    private final Account account;
    private final Random random = new Random();

    public DepositThread(Account account) {
        this.account = account;
    }

    @Override
    public void run() {
        try {
            while (!account.isTarget()) {
                double amount = random.nextInt(1,4)*100;
                account.deposit(amount);
                Thread.sleep(700);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
