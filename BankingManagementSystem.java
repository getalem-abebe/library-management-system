import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Custom exception for invalid banking operations
class BankingException extends Exception {
    public BankingException(String message) {
        super(message);
    }
}

// Abstract base class demonstrating abstraction and encapsulation
abstract class BankAccount {
    private final String accountNumber;
    private final String accountHolder;
    protected double balance;

    public BankAccount(String accountNumber, String accountHolder, double initialBalance) throws BankingException {
        if (initialBalance < 0) {
            throw new BankingException("Initial balance cannot be negative.");
        }
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.balance = initialBalance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) throws BankingException {
        if (amount <= 0) {
            throw new BankingException("Deposit amount must be greater than zero.");
        }
        balance += amount;
    }

    // Polymorphic method implemented differently by subclasses
    public abstract void withdraw(double amount) throws BankingException;

    public void transfer(BankAccount target, double amount) throws BankingException {
        if (target == null) {
            throw new BankingException("Target account does not exist.");
        }
        if (this == target) {
            throw new BankingException("Cannot transfer to the same account.");
        }
        this.withdraw(amount);
        target.deposit(amount);
    }

    public abstract String getAccountType();

    @Override
    public String toString() {
        return String.format("[%s] Acc: %s | Holder: %s | Balance: %.2f",
                getAccountType(), accountNumber, accountHolder, balance);
    }
}

// Savings Account: enforces a minimum balance rule
class SavingsAccount extends BankAccount {
    private static final double MIN_BALANCE = 100.0;
    private final double interestRate;

    public SavingsAccount(String accountNumber, String accountHolder, double initialBalance, double interestRate)
            throws BankingException {
        super(accountNumber, accountHolder, initialBalance);
        if (initialBalance < MIN_BALANCE) {
            throw new BankingException("Savings account requires at least " + MIN_BALANCE + " initial balance.");
        }
        this.interestRate = interestRate;
    }

    @Override
    public void withdraw(double amount) throws BankingException {
        if (amount <= 0) {
            throw new BankingException("Withdrawal amount must be greater than zero.");
        }
        if (balance - amount < MIN_BALANCE) {
            throw new BankingException("Cannot withdraw. Minimum balance of " + MIN_BALANCE + " must be maintained.");
        }
        balance -= amount;
    }

    public void applyInterest() {
        balance += balance * (interestRate / 100.0);
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }
}

// Checking Account: allows an overdraft limit
class CheckingAccount extends BankAccount {
    private final double overdraftLimit;

    public CheckingAccount(String accountNumber, String accountHolder, double initialBalance, double overdraftLimit)
            throws BankingException {
        super(accountNumber, accountHolder, initialBalance);
        this.overdraftLimit = Math.max(0, overdraftLimit);
    }

    @Override
    public void withdraw(double amount) throws BankingException {
        if (amount <= 0) {
            throw new BankingException("Withdrawal amount must be greater than zero.");
        }
        if (balance - amount < -overdraftLimit) {
            throw new BankingException("Exceeded overdraft limit of " + overdraftLimit + ".");
        }
        balance -= amount;
    }

    @Override
    public String getAccountType() {
        return "Checking";
    }
}

// Bank service class managing accounts
class Bank {
    private final List<BankAccount> accounts = new ArrayList<>();

    public void addAccount(BankAccount account) throws BankingException {
        if (findAccount(account.getAccountNumber()) != null) {
            throw new BankingException("Account number already exists.");
        }
        accounts.add(account);
    }

    public BankAccount findAccount(String accountNumber) {
        for (BankAccount acc : accounts) {
            if (acc.getAccountNumber().equalsIgnoreCase(accountNumber)) {
                return acc;
            }
        }
        return null;
    }

    public void displayAllAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }
        for (BankAccount acc : accounts) {
            System.out.println(acc);
        }
    }
}

// Main console application
public class BankingManagementSystem {
    public static void main(String[] args) {
        Bank bank = new Bank();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n--- Banking Management System ---");
            System.out.println("1. Create Savings Account");
            System.out.println("2. Create Checking Account");
            System.out.println("3. Deposit");
            System.out.println("4. Withdraw");
            System.out.println("5. Transfer");
            System.out.println("6. View Account Details");
            System.out.println("7. View All Accounts");
            System.out.println("8. Exit");
            System.out.print("Choose an option: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                switch (choice) {
                    case 1 -> {
                        System.out.print("Account No: ");
                        String accNo = scanner.nextLine().trim();
                        System.out.print("Holder Name: ");
                        String holder = scanner.nextLine().trim();
                        System.out.print("Initial Deposit: ");
                        double initBal = Double.parseDouble(scanner.nextLine().trim());
                        System.out.print("Interest Rate (%): ");
                        double rate = Double.parseDouble(scanner.nextLine().trim());
                        bank.addAccount(new SavingsAccount(accNo, holder, initBal, rate));
                        System.out.println("Savings account created.");
                    }
                    case 2 -> {
                        System.out.print("Account No: ");
                        String accNo = scanner.nextLine().trim();
                        System.out.print("Holder Name: ");
                        String holder = scanner.nextLine().trim();
                        System.out.print("Initial Deposit: ");
                        double initBal = Double.parseDouble(scanner.nextLine().trim());
                        System.out.print("Overdraft Limit: ");
                        double limit = Double.parseDouble(scanner.nextLine().trim());
                        bank.addAccount(new CheckingAccount(accNo, holder, initBal, limit));
                        System.out.println("Checking account created.");
                    }
                    case 3 -> {
                        BankAccount acc = requireAccount(bank, scanner, "Account No: ");
                        System.out.print("Deposit Amount: ");
                        acc.deposit(Double.parseDouble(scanner.nextLine().trim()));
                        System.out.println("Deposit successful. New Balance: " + acc.getBalance());
                    }
                    case 4 -> {
                        BankAccount acc = requireAccount(bank, scanner, "Account No: ");
                        System.out.print("Withdraw Amount: ");
                        acc.withdraw(Double.parseDouble(scanner.nextLine().trim()));
                        System.out.println("Withdrawal successful. New Balance: " + acc.getBalance());
                    }
                    case 5 -> {
                        BankAccount from = requireAccount(bank, scanner, "From Account No: ");
                        BankAccount to = requireAccount(bank, scanner, "To Account No: ");
                        System.out.print("Transfer Amount: ");
                        from.transfer(to, Double.parseDouble(scanner.nextLine().trim()));
                        System.out.println("Transfer successful.");
                    }
                    case 6 -> {
                        BankAccount acc = requireAccount(bank, scanner, "Account No: ");
                        System.out.println(acc);
                    }
                    case 7 -> bank.displayAllAccounts();
                    case 8 -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (BankingException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            }
        }
        scanner.close();
        System.out.println("Goodbye!");
    }

    private static BankAccount requireAccount(Bank bank, Scanner scanner, String prompt) throws BankingException {
        System.out.print(prompt);
        String accNo = scanner.nextLine().trim();
        BankAccount acc = bank.findAccount(accNo);
        if (acc == null) {
            throw new BankingException("Account not found.");
        }
        return acc;
    }
}
