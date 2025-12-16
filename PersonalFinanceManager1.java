import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/* =========================================================
   ===================== CUSTOM EXCEPTIONS =================
   ========================================================= */
class OverBudgetException extends Exception {
    public OverBudgetException(String msg) { super(msg); }
}
class NegativeAmountException extends Exception {
    public NegativeAmountException(String msg) { super(msg); }
}
class TransactionNotFoundException extends Exception {
    public TransactionNotFoundException(String msg) { super(msg); }
}
class EmptyTransactionListException extends Exception {
    public EmptyTransactionListException(String msg) { super(msg); }
}
class InvalidMenuChoiceException extends Exception {
    public InvalidMenuChoiceException(String msg) { super(msg); }
}
class SavingsGoalException extends Exception {
    public SavingsGoalException(String msg) { super(msg); }
}
class EmptyReportException extends Exception {
    public EmptyReportException(String msg) { super(msg); }
}

/* =========================================================
   ===================== TRANSACTION ===================== */
abstract class Transaction {
    protected int id;
    protected LocalDateTime dateTime;
    protected double amount;
    protected String category;

    public Transaction(int id, double amount, String category) {
        this.id = id;
        this.amount = amount;
        this.category = category;
        this.dateTime = LocalDateTime.now();
    }

    public int getId() { return id; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public LocalDateTime getDateTime() { return dateTime; }
    public abstract String getType();

    public String formattedDate() {
        return dateTime.format(DateTimeFormatter.ofPattern("dd-MM-yyyy | EEEE | HH:mm:ss"));
    }

    public String toString() {
        return id + " | " + formattedDate() + " | " +
                getType() + " | " + amount + " | " + category;
    }
}

/* ===================== INCOME ===================== */
class Income extends Transaction {
    public Income(int id, double amount, String category) {
        super(id, amount, category);
    }
    public String getType() { return "INCOME"; }
}

/* ===================== EXPENSE ===================== */
class Expense extends Transaction {
    public Expense(int id, double amount, String category) {
        super(id, amount, category);
    }
    public String getType() { return "EXPENSE"; }
}

/* =========================================================
   ===================== MONTHLY REPORT =================== */
class MonthlyReport {
    private List<Transaction> transactions;
    private int month;

    public MonthlyReport(List<Transaction> transactions, int month) {
        this.transactions = transactions;
        this.month = month;
    }

    public void generateReport() {
        double income = 0, expense = 0;

        for (Transaction t : transactions) {
            if (t.getDateTime().getMonthValue() == month) {
                if (t instanceof Income) income += t.getAmount();
                if (t instanceof Expense) expense += t.getAmount();
            }
        }

        System.out.println("\n====== MONTHLY REPORT ======");
        System.out.println("Total Income  : " + income);
        System.out.println("Total Expense : " + expense);
        System.out.println("Savings Ratio : " +
                (income == 0 ? 0 : (income - expense) / income));
    }
}

/* =========================================================
   ===================== MAIN CLASS ======================== */
public class PersonalFinanceManager1 {

    static Scanner sc = new Scanner(System.in);
    static List<Transaction> transactions = new ArrayList<>();
    static Stack<Transaction> undoStack = new Stack<>();
    static List<String> auditLog = new ArrayList<>();

    static int idCounter = 1;
    static double savingsGoal = 50000;

    static List<String> incomeCategories = Arrays.asList(
            "Salary", "Business", "Freelance", "Rental Income", "Bonus", "Others"
    );

    static List<String> expenseCategories = Arrays.asList(
            "Food", "Gym", "Shopping", "Rent", "Travel", "Medical",
            "Education", "LIC", "Bank Loan", "Emergency Fund",
            "Entertainment", "Utilities"
    );

    static Map<String, Double> budgetLimits = new HashMap<>();
    static {
        budgetLimits.put("Food", 5000.0);
        budgetLimits.put("Shopping", 4000.0);
        budgetLimits.put("Travel", 3000.0);
        budgetLimits.put("Medical", 6000.0);
        budgetLimits.put("Entertainment", 2500.0);
    }

    public static void main(String[] args) {
        int choice;
        do {
            showMenu();
            choice = getInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1 -> addIncome();
                    case 2 -> addExpense();
                    case 3 -> viewTransactions();
                    case 4 -> searchByCategory();
                    case 5 -> {
                        int m = getInt("Enter month (1-12): ");
                        new MonthlyReport(transactions, m).generateReport();
                    }
                    case 6 -> checkBudget();
                    case 7 -> deleteTransaction();
                    case 8 -> updateTransaction();
                    case 9 -> viewByMonth();
                    case 10 -> viewByDay();
                    case 11 -> dailySummary();
                    case 12 -> yearlySummary();
                    case 13 -> highestExpense();
                    case 14 -> categoryPercentage();
                    case 15 -> savingsTracker();
                    case 16 -> averageExpense();
                    case 17 -> undoLast();
                    case 18 -> clearAll();
                    case 19 -> viewAuditLog();
                    case 0 -> System.out.println("Exiting...");
                    default -> throw new InvalidMenuChoiceException("Invalid choice");
                }
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        } while (choice != 0);
        sc.close();
    }

    static void showMenu() {
        System.out.println("\n===== PERSONAL FINANCE MANAGER =====");
        System.out.println("1. Add Income (with allocation)");
        System.out.println("2. Add Expense");
        System.out.println("3. View All Transactions");
        System.out.println("4. Search by Category");
        System.out.println("5. Monthly Report");
        System.out.println("6. Check Budget");
        System.out.println("7. Delete Transaction");
        System.out.println("8. Update Transaction");
        System.out.println("9. View by Month");
        System.out.println("10. View by Day");
        System.out.println("11. Daily Summary");
        System.out.println("12. Yearly Summary");
        System.out.println("13. Highest Expense");
        System.out.println("14. Category Percentage");
        System.out.println("15. Savings Goal");
        System.out.println("16. Average Expense");
        System.out.println("17. Undo Last Transaction");
        System.out.println("18. Clear All");
        System.out.println("19. View Audit Log");
        System.out.println("0. Exit");
    }

    static int getInt(String msg) {
        while (true) {
            System.out.print(msg);
            if (sc.hasNextInt()) {
                int n = sc.nextInt();
                sc.nextLine();
                return n;
            }
            sc.nextLine();
            System.out.println("Enter valid number!");
        }
    }

    static double getDouble(String msg) {
        while (true) {
            System.out.print(msg);
            if (sc.hasNextDouble()) {
                double d = sc.nextDouble();
                sc.nextLine();
                return d;
            }
            sc.nextLine();
            System.out.println("Enter valid number!");
        }
    }

    /* ===================== ADD INCOME ===================== */
    static void addIncome() throws NegativeAmountException {
        double incomeAmt = getDouble("Income Amount: ");
        if (incomeAmt <= 0) throw new NegativeAmountException("Income must be positive");

        System.out.println("Select Income Category:");
        for (int i = 0; i < incomeCategories.size(); i++)
            System.out.println((i + 1) + ". " + incomeCategories.get(i));

        int ic;
        do { ic = getInt("Choose category: "); }
        while (ic < 1 || ic > incomeCategories.size());

        Transaction income = new Income(idCounter++, incomeAmt, incomeCategories.get(ic - 1));
        transactions.add(income);
        undoStack.push(income);
        auditLog.add("Income added: " + incomeAmt + " | Category: " + incomeCategories.get(ic - 1));

        double remaining = incomeAmt;

        System.out.print("Do you want to allocate expenses now? (Y/N): ");
        String resp = sc.nextLine();
        if (resp.equalsIgnoreCase("Y")) {
            System.out.println("\nAllocate Expenses (0 if none):");
            for (String cat : expenseCategories) {
                double amt;
                do {
                    amt = getDouble(cat + ": ");
                    if (amt > remaining)
                        System.out.println("Exceeds remaining balance: " + remaining);
                } while (amt < 0 || amt > remaining);

                if (amt > 0) {
                    Transaction e = new Expense(idCounter++, amt, cat);
                    transactions.add(e);
                    undoStack.push(e);
                    auditLog.add("Expense allocated: " + amt + " | " + cat);
                    remaining -= amt;
                }
            }
        }

        System.out.println("Remaining Balance: " + remaining);
        auditLog.add("Remaining balance after allocation: " + remaining);
    }

    /* ===================== ADD EXPENSE ===================== */
    static void addExpense() throws NegativeAmountException {
        double amt = getDouble("Amount: ");
        if (amt <= 0) throw new NegativeAmountException("Invalid amount");

        System.out.println("Select Expense Category:");
        for (int i = 0; i < expenseCategories.size(); i++)
            System.out.println((i + 1) + ". " + expenseCategories.get(i));

        int ec;
        do { ec = getInt("Choose category: "); }
        while (ec < 1 || ec > expenseCategories.size());

        Transaction t = new Expense(idCounter++, amt, expenseCategories.get(ec - 1));
        transactions.add(t);
        undoStack.push(t);
        auditLog.add("Expense added: " + amt + " | Category: " + expenseCategories.get(ec - 1));
    }

    /* ===================== VIEW AUDIT LOG ===================== */
    static void viewAuditLog() {
        System.out.println("\n====== AUDIT LOG ======");
        if (auditLog.isEmpty()) {
            System.out.println("No audit logs available.");
        } else {
            for (String log : auditLog)
                System.out.println(log);
        }
    }

    /* ===================== OTHER FEATURES ===================== */
    static void viewTransactions() throws EmptyTransactionListException {
        if (transactions.isEmpty())
            throw new EmptyTransactionListException("No transactions");
        transactions.forEach(System.out::println);
    }

    static void searchByCategory() {
        System.out.print("Category: ");
        String cat = sc.nextLine();
        transactions.stream()
                .filter(t -> t.getCategory().equalsIgnoreCase(cat))
                .forEach(System.out::println);
    }

    static void checkBudget() throws OverBudgetException {
        Map<String, Double> spent = new HashMap<>();
        for (Transaction t : transactions)
            if (t instanceof Expense)
                spent.put(t.getCategory(),
                        spent.getOrDefault(t.getCategory(), 0.0) + t.getAmount());

        for (String cat : spent.keySet())
            if (spent.get(cat) >
                    budgetLimits.getOrDefault(cat, Double.MAX_VALUE))
                throw new OverBudgetException(cat + " budget exceeded");

        System.out.println("All budgets are safe.");
    }

    static void deleteTransaction() throws TransactionNotFoundException {
        int id = getInt("Transaction ID: ");
        if (!transactions.removeIf(t -> t.getId() == id))
            throw new TransactionNotFoundException("Transaction not found");
    }

    static void updateTransaction() throws TransactionNotFoundException {
        int id = getInt("Transaction ID: ");
        for (Transaction t : transactions) {
            if (t.getId() == id) {
                t.amount = getDouble("New Amount: ");
                return;
            }
        }
        throw new TransactionNotFoundException("Transaction not found");
    }

    static void viewByMonth() {
        int m = getInt("Month (1-12): ");
        transactions.stream()
                .filter(t -> t.getDateTime().getMonthValue() == m)
                .forEach(System.out::println);
    }

    static void viewByDay() {
        System.out.print("Day (MONDAY..): ");
        String d = sc.nextLine().toUpperCase();
        transactions.stream()
                .filter(t -> t.getDateTime().getDayOfWeek().toString().equals(d))
                .forEach(System.out::println);
    }

    static void dailySummary() throws EmptyReportException {
        LocalDate today = LocalDate.now();
        boolean found = false;
        for (Transaction t : transactions)
            if (t.getDateTime().toLocalDate().equals(today)) {
                System.out.println(t);
                found = true;
            }
        if (!found) throw new EmptyReportException("No transactions today");
    }

    static void yearlySummary() {
        int year = LocalDate.now().getYear();
        double income = 0, expense = 0;
        for (Transaction t : transactions)
            if (t.getDateTime().getYear() == year) {
                if (t instanceof Income) income += t.getAmount();
                if (t instanceof Expense) expense += t.getAmount();
            }
        System.out.println("Income: " + income);
        System.out.println("Expense: " + expense);
        System.out.println("Net Savings: " + (income - expense));
    }

    static void highestExpense() throws EmptyTransactionListException {
        Transaction max = null;
        for (Transaction t : transactions)
            if (t instanceof Expense &&
                    (max == null || t.getAmount() > max.getAmount()))
                max = t;
        if (max == null) throw new EmptyTransactionListException("No expenses");
        System.out.println(max);
    }

    static void categoryPercentage() {
        double total = 0;
        Map<String, Double> map = new HashMap<>();
        for (Transaction t : transactions)
            if (t instanceof Expense) {
                total += t.getAmount();
                map.put(t.getCategory(),
                        map.getOrDefault(t.getCategory(), 0.0) + t.getAmount());
            }
        for (String c : map.keySet())
            System.out.printf("%s : %.2f%%\n",
                    c, total == 0 ? 0 : (map.get(c) / total) * 100);
    }

    static void savingsTracker() throws SavingsGoalException {
        double income = 0, expense = 0;
        for (Transaction t : transactions) {
            if (t instanceof Income) income += t.getAmount();
            if (t instanceof Expense) expense += t.getAmount();
        }
        if (income - expense < savingsGoal)
            throw new SavingsGoalException("Savings goal not met");
        System.out.println("Savings goal achieved!");
    }

    static void averageExpense() {
        double sum = 0; int count = 0;
        for (Transaction t : transactions)
            if (t instanceof Expense) {
                sum += t.getAmount();
                count++;
            }
        System.out.println("Average Expense: " +
                (count == 0 ? 0 : sum / count));
    }

    static void undoLast() {
        if (!undoStack.isEmpty()) {
            Transaction t = undoStack.pop();
            transactions.remove(t);
            System.out.println("Last transaction undone.");
        }
    }

    static void clearAll() {
        transactions.clear();
        undoStack.clear();
        auditLog.clear();
        System.out.println("All data cleared.");
    }

}