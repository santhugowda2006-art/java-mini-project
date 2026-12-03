import java.util.ArrayList;
import java.util.Scanner;

// ---------- Base class (encapsulation: private fields + getters) ----------
class Account {
    private int accountNumber;
    private String holderName;
    protected double balance;
    private ArrayList<String> transactions = new ArrayList<>();

    public Account(int accountNumber, String holderName, double openingBalance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = openingBalance;
        addTransaction("Account opened with Rs." + openingBalance);
    }

    public int getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }
    public double getBalance() { return balance; }
    public String getType() { return "Account"; }

    protected void addTransaction(String text) {
        transactions.add(text);
    }

    public boolean deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Error: Deposit amount must be greater than 0.");
            return false;
        }
        balance += amount;
        addTransaction("Deposited Rs." + amount + " | Balance: Rs." + balance);
        return true;
    }

    // Overridden in child classes (polymorphism)
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Error: Withdrawal amount must be greater than 0.");
            return false;
        }
        if (amount > balance) {
            System.out.println("Error: Insufficient balance.");
            return false;
        }
        balance -= amount;
        addTransaction("Withdrew Rs." + amount + " | Balance: Rs." + balance);
        return true;
    }

    public void showHistory() {
        System.out.println("--- Transaction History (A/C " + accountNumber + ") ---");
        for (int i = 0; i < transactions.size(); i++) {
            System.out.println((i + 1) + ". " + transactions.get(i));
        }
    }

    public void display() {
        System.out.println(accountNumber + "\t" + holderName + "\t" + getType() + "\tRs." + balance);
    }
}

// ---------- Child class 1: Savings (inheritance) ----------
class SavingsAccount extends Account {
    private static final double MIN_BALANCE = 500;
    private static final double INTEREST_RATE = 4.0; // percent per year

    public SavingsAccount(int no, String name, double opening) {
        super(no, name, opening);
    }

    @Override
    public String getType() { return "Savings"; }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Error: Withdrawal amount must be greater than 0.");
            return false;
        }
        if (balance - amount < MIN_BALANCE) {
            System.out.println("Error: Savings account must keep minimum balance of Rs." + MIN_BALANCE);
            return false;
        }
        balance -= amount;
        addTransaction("Withdrew Rs." + amount + " | Balance: Rs." + balance);
        return true;
    }

    public void addInterest() {
        double interest = balance * INTEREST_RATE / 100;
        balance += interest;
        addTransaction("Interest credited Rs." + interest + " | Balance: Rs." + balance);
        System.out.println("Interest of Rs." + interest + " added.");
    }

    public static double getMinBalance() { return MIN_BALANCE; }
}

// ---------- Child class 2: Current (inheritance) ----------
class CurrentAccount extends Account {
    private static final double OVERDRAFT_LIMIT = 10000;

    public CurrentAccount(int no, String name, double opening) {
        super(no, name, opening);
    }

    @Override
    public String getType() { return "Current"; }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Error: Withdrawal amount must be greater than 0.");
            return false;
        }
        if (balance - amount < -OVERDRAFT_LIMIT) {
            System.out.println("Error: Overdraft limit of Rs." + OVERDRAFT_LIMIT + " exceeded.");
            return false;
        }
        balance -= amount;
        addTransaction("Withdrew Rs." + amount + " | Balance: Rs." + balance);
        return true;
    }
}

// ---------- Bank class: manages all accounts ----------
class Bank {
    private ArrayList<Account> accounts = new ArrayList<>();
    private int nextAccountNumber = 1001;

    public Account createAccount(String name, int type, double opening) {
        Account acc;
        if (type == 1) {
            acc = new SavingsAccount(nextAccountNumber, name, opening);
        } else {
            acc = new CurrentAccount(nextAccountNumber, name, opening);
        }
        accounts.add(acc);
        nextAccountNumber++;
        return acc;
    }

    public Account findAccount(int number) {
        for (Account a : accounts) {
            if (a.getAccountNumber() == number) {
                return a;
            }
        }
        return null;
    }

    public boolean transfer(int from, int to, double amount) {
        Account a = findAccount(from);
        Account b = findAccount(to);
        if (a == null || b == null) {
            System.out.println("Error: Account not found.");
            return false;
        }
        if (from == to) {
            System.out.println("Error: Cannot transfer to the same account.");
            return false;
        }
        if (a.withdraw(amount)) {
            b.deposit(amount);
            System.out.println("Transferred Rs." + amount + " from " + from + " to " + to);
            return true;
        }
        return false;
    }

    public void showAll() {
        if (accounts.isEmpty()) {
            System.out.println("No accounts available.");
            return;
        }
        System.out.println("A/C No\tName\tType\tBalance");
        for (Account a : accounts) {
            a.display();
        }
    }
}

// ---------- Main class ----------
public class BankApp {
    static Scanner sc = new Scanner(System.in);

    static int readInt(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter a whole number.");
            }
        }
    }

    static double readDouble(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                double value = Double.parseDouble(sc.nextLine().trim());
                if (Double.isNaN(value) || Double.isInfinite(value)) {
                    System.out.println("Invalid input. Enter a real number.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter a number.");
            }
        }
    }

    static Account askAccount(Bank bank) {
        int no = readInt("Enter account number: ");
        Account acc = bank.findAccount(no);
        if (acc == null) {
            System.out.println("Error: Account not found.");
        }
        return acc;
    }

    public static void main(String[] args) {
        Bank bank = new Bank();
        int choice;
        do {
            System.out.println("\n===== BANK ACCOUNT MANAGEMENT SYSTEM =====");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer Funds");
            System.out.println("5. Check Balance");
            System.out.println("6. Transaction History");
            System.out.println("7. Add Interest (Savings only)");
            System.out.println("8. Show All Accounts");
            System.out.println("9. Exit");
            choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    System.out.print("Enter holder name: ");
                    String name = sc.nextLine().trim();
                    if (name.isEmpty()) {
                        System.out.println("Error: Name cannot be empty.");
                        break;
                    }
                    int type = readInt("Account type (1 = Savings, 2 = Current): ");
                    if (type != 1 && type != 2) {
                        System.out.println("Error: Invalid account type.");
                        break;
                    }
                    double opening = readDouble("Opening deposit: Rs.");
                    if (type == 1 && opening < SavingsAccount.getMinBalance()) {
                        System.out.println("Error: Savings needs minimum Rs." + SavingsAccount.getMinBalance());
                        break;
                    }
                    if (opening < 0) {
                        System.out.println("Error: Opening deposit cannot be negative.");
                        break;
                    }
                    Account created = bank.createAccount(name, type, opening);
                    System.out.println("Account created. Account number: " + created.getAccountNumber());
                    break;
                case 2:
                    Account d = askAccount(bank);
                    if (d != null && d.deposit(readDouble("Amount to deposit: Rs."))) {
                        System.out.println("Deposit successful. Balance: Rs." + d.getBalance());
                    }
                    break;
                case 3:
                    Account w = askAccount(bank);
                    if (w != null && w.withdraw(readDouble("Amount to withdraw: Rs."))) {
                        System.out.println("Withdrawal successful. Balance: Rs." + w.getBalance());
                    }
                    break;
                case 4:
                    int from = readInt("From account number: ");
                    int to = readInt("To account number: ");
                    double amt = readDouble("Amount to transfer: Rs.");
                    bank.transfer(from, to, amt);
                    break;
                case 5:
                    Account b = askAccount(bank);
                    if (b != null) {
                        System.out.println(b.getHolderName() + " (" + b.getType() + ") Balance: Rs." + b.getBalance());
                    }
                    break;
                case 6:
                    Account h = askAccount(bank);
                    if (h != null) {
                        h.showHistory();
                    }
                    break;
                case 7:
                    Account s = askAccount(bank);
                    if (s instanceof SavingsAccount) {
                        ((SavingsAccount) s).addInterest();
                    } else if (s != null) {
                        System.out.println("Error: Interest applies to Savings accounts only.");
                    }
                    break;
                case 8:
                    bank.showAll();
                    break;
                case 9:
                    System.out.println("Thank you for using the system. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Enter 1-9.");
            }
        } while (choice != 9);
        sc.close();
    }
}
