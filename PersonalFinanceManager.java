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
   ===================== TRANSACTION =======================
   ========================================================= */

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
        DateTimeFormatter fmt =
                DateTimeFormatter.ofPattern("dd-MM-yyyy | EEEE | HH:mm:ss");
        return dateTime.format(fmt);
    }

    public String toString() {
        return id + " | " + formattedDate() + " | "
                + getType() + " | " + amount + " | " + category;
    }
}

/* =========================================================
   ===================== INCOME ============================
   ========================================================= */

class Income extends Transaction {
    public Income(int id, double amount, String category) {
        super(id, amount, category);
    }
    public String getType() { return "INCOME"; }
}

/* =========================================================
   ===================== EXPENSE ===========================
   ========================================================= */

class Expense extends Transaction {
    public Expense(int id, double amount, String category) {
        super(id, amount, category);
    }
    public String getType() { return "EXPENSE"; }
}

/* =========================================================
   ===================== REPORTABLE ========================
   ========================================================= */

interface Reportable {
    void generateReport();
}

/* =========================================================
   ===================== MONTHLY REPORT ===================
   ========================================================= */

class MonthlyReport implements Reportable {

    private List<Transaction> transactions;

    public MonthlyReport(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public void generateReport() {

        double totalIncome = 0;
        double totalExpense = 0;

        for (Transaction t : transactions) {
            if (t instanceof Income)
                totalIncome += t.getAmount();
            else if (t instanceof Expense)
                totalExpense += t.getAmount();
        }

        double savingsRatio =
                (totalIncome == 0) ? 0 :
                        (totalIncome - totalExpense) / totalIncome;

        System.out.println("\n========== MONTHLY REPORT ==========");
        System.out.println("Total Income   : " + totalIncome);
        System.out.println("Total Expense  : " + totalExpense);
        System.out.println("Savings Ratio  : " + savingsRatio);
    }
}

/* =========================================================
   ===================== MAIN CLASS ========================
   ========================================================= */

public class PersonalFinanceManager {

    static Scanner sc = new Scanner(System.in);

    static List<Transaction> transactions = new ArrayList<>();
    static Stack<Transaction> undoStack = new Stack<>();
    static List<String> auditLog = new ArrayList<>();

    static int idCounter = 1;
    static double savingsGoal = 50000;

    /* ===================== CATEGORIES ===================== */

    static List<String> incomeCategories = Arrays.asList(
            "Salary", "Business", "Freelance",
            "Rental Income", "Bonus", "Others"
    );

    static List<String> expenseCategories = Arrays.asList(
            "Food", "Gym", "Shopping", "Rent", "Travel",
            "Medical", "Education", "LIC", "Bank Loan",
            "Emergency Fund", "Entertainment", "Utilities"
    );

    static Map<String, Double> budgetLimits = new HashMap<>();

    static {
        budgetLimits.put("Food", 5000.0);
        budgetLimits.put("Shopping", 4000.0);
        budgetLimits.put("Travel", 3000.0);
        budgetLimits.put("Medical", 6000.0);
        budgetLimits.put("Entertainment", 2500.0);
    }

    /* ===================== MAIN ===================== */

    public static void main(String[] args) {

        int choice = -1;

        do {
            System.out.println("\n========= PERSONAL FINANCE MANAGER =========");
            System.out.println("1. Add Income (with allocation)");
            System.out.println("2. Add Expense");
            System.out.println("3. View All Transactions");
            System.out.println("4. Search by Category");
            System.out.println("5. Generate Monthly Report");
            System.out.println("6. Check Budget Alerts");
            System.out.println("7. Delete Transaction");
            System.out.println("8. Update Transaction Amount");
            System.out.println("9. View Transactions by Month");
            System.out.println("10. View Transactions by Day");
            System.out.println("11. Daily Summary");
            System.out.println("12. Yearly Summary");
            System.out.println("13. Highest Expense");
            System.out.println("14. Category Percentage");
            System.out.println("15. Savings Goal Tracker");
            System.out.println("16. Average Expense");
            System.out.println("17. View Audit Log");
            System.out.println("18. Undo Last Transaction");
            System.out.println("19. Clear All Data");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();

            try {
                switch (choice) {

                    case 1:
                        addIncome();
                        break;

                    case 2:
                        addExpense();
                        break;

                    case 3:
                        viewTransactions();
                        break;

                    case 4:
                        searchByCategory();
                        break;

                    case 5:
                        new MonthlyReport(transactions).generateReport();
                        break;

                    case 6:
                        checkBudget();
                        break;

                    case 7:
                        deleteTransaction();
                        break;

                    case 8:
                        updateTransaction();
                        break;

                    case 9:
                        viewByMonth();
                        break;

                    case 10:
                        viewByDay();
                        break;

                    case 11:
                        dailySummary();
                        break;

                    case 12:
                        yearlySummary();
                        break;

                    case 13:
                        highestExpense();
                        break;

                    case 14:
                        categoryPercentage();
                        break;

                    case 15:
                        savingsTracker();
                        break;

                    case 16:
                        averageExpense();
                        break;

                    case 17:
                        viewAuditLog();
                        break;

                    case 18:
                        undoLast();
                        break;

                    case 19:
                        clearAll();
                        break;

                    case 0:
                        System.out.println("Exiting... Thank you!");
                        break;

                    default:
                        throw new InvalidMenuChoiceException("Invalid choice");

                }
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }

        } while (choice != 0);
    }

    /* ===================== ADD INCOME ===================== */

    static void addIncome() throws NegativeAmountException {

        System.out.print("Enter Income Amount: ");
        double incomeAmt = sc.nextDouble();

        if (incomeAmt <= 0)
            throw new NegativeAmountException("Income must be positive");

        System.out.println("Select Income Category:");
        for (int i = 0; i < incomeCategories.size(); i++) {
            System.out.println((i + 1) + ". " + incomeCategories.get(i));
        }

        int ic = sc.nextInt();
        sc.nextLine();

        String incomeCategory = incomeCategories.get(ic - 1);

        Transaction income =
                new Income(idCounter++, incomeAmt, incomeCategory);

        transactions.add(income);
        undoStack.push(income);
        auditLog.add("Income added: " + incomeAmt);

        double remaining = incomeAmt;

        System.out.println("\nEnter Expense Allocation (0 if none):");

        for (String expCat : expenseCategories) {
            System.out.print(expCat + ": ");
            double spent = sc.nextDouble();

            if (spent < 0)
                throw new NegativeAmountException("Negative expense");

            if (spent > 0) {
                Transaction exp =
                        new Expense(idCounter++, spent, expCat);
                transactions.add(exp);
                undoStack.push(exp);
                remaining -= spent;
            }
        }
        sc.nextLine();

        System.out.println("Remaining Balance: " + remaining);
    }

    /* ===================== OTHER FEATURES ===================== */

    static void addExpense() throws NegativeAmountException {
        System.out.print("Amount: ");
        double amt = sc.nextDouble();
        sc.nextLine();

        if (amt <= 0)
            throw new NegativeAmountException("Invalid amount");

        System.out.print("Category: ");
        String cat = sc.nextLine();

        Transaction t = new Expense(idCounter++, amt, cat);
        transactions.add(t);
        undoStack.push(t);
    }

    static void viewTransactions() throws EmptyTransactionListException {
        if (transactions.isEmpty())
            throw new EmptyTransactionListException("No transactions");

        for (Transaction t : transactions)
            System.out.println(t);
    }

    static void searchByCategory() {
        sc.nextLine();
        System.out.print("Category: ");
        String cat = sc.nextLine();

        for (Transaction t : transactions)
            if (t.getCategory().equalsIgnoreCase(cat))
                System.out.println(t);
    }

    static void checkBudget() throws OverBudgetException {
        Map<String, Double> spent = new HashMap<>();

        for (Transaction t : transactions) {
            if (t instanceof Expense) {
                spent.put(t.getCategory(),
                        spent.getOrDefault(t.getCategory(), 0.0)
                                + t.getAmount());
            }
        }

        for (String cat : spent.keySet()) {
            if (spent.get(cat) >
                    budgetLimits.getOrDefault(cat, Double.MAX_VALUE)) {
                throw new OverBudgetException(cat + " budget exceeded");
            }
        }

        System.out.println("All budgets are safe.");
    }

    static void deleteTransaction() throws TransactionNotFoundException {
        System.out.print("Transaction ID: ");
        int id = sc.nextInt();

        boolean removed =
                transactions.removeIf(t -> t.getId() == id);

        if (!removed)
            throw new TransactionNotFoundException("Transaction not found");
    }

    static void updateTransaction() throws TransactionNotFoundException {
        System.out.print("Transaction ID: ");
        int id = sc.nextInt();

        for (Transaction t : transactions) {
            if (t.getId() == id) {
                System.out.print("New Amount: ");
                t.amount = sc.nextDouble();
                return;
            }
        }
        throw new TransactionNotFoundException("Transaction not found");
    }

    static void viewByMonth() {
        System.out.print("Month (1-12): ");
        int m = sc.nextInt();

        for (Transaction t : transactions)
            if (t.getDateTime().getMonthValue() == m)
                System.out.println(t);
    }

    static void viewByDay() {
        sc.nextLine();
        System.out.print("Day (MONDAY..): ");
        String d = sc.nextLine().toUpperCase();

        for (Transaction t : transactions)
            if (t.getDateTime().getDayOfWeek().toString().equals(d))
                System.out.println(t);
    }

    static void dailySummary() throws EmptyReportException {
        LocalDate today = LocalDate.now();
        boolean found = false;

        for (Transaction t : transactions) {
            if (t.getDateTime().toLocalDate().equals(today)) {
                System.out.println(t);
                found = true;
            }
        }
        if (!found)
            throw new EmptyReportException("No transactions today");
    }

    static void yearlySummary() {
        int year = LocalDate.now().getYear();
        double sum = 0;

        for (Transaction t : transactions)
            if (t.getDateTime().getYear() == year)
                sum += t.getAmount();

        System.out.println("Yearly Total: " + sum);
    }

    static void highestExpense() throws EmptyTransactionListException {
        Transaction max = null;

        for (Transaction t : transactions) {
            if (t instanceof Expense) {
                if (max == null || t.getAmount() > max.getAmount())
                    max = t;
            }
        }
        if (max == null)
            throw new EmptyTransactionListException("No expenses");

        System.out.println(max);
    }

    static void categoryPercentage() {
        double total = 0;
        Map<String, Double> map = new HashMap<>();

        for (Transaction t : transactions) {
            if (t instanceof Expense) {
                total += t.getAmount();
                map.put(t.getCategory(),
                        map.getOrDefault(t.getCategory(), 0.0)
                                + t.getAmount());
            }
        }

        for (String c : map.keySet()) {
            System.out.printf("%s : %.2f%%\n",
                    c, (map.get(c) / total) * 100);
        }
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
        double sum = 0;
        int count = 0;

        for (Transaction t : transactions) {
            if (t instanceof Expense) {
                sum += t.getAmount();
                count++;
            }
        }
        System.out.println("Average Expense: " +
                (count == 0 ? 0 : sum / count));
    }

    static void viewAuditLog() {
        for (String log : auditLog)
            System.out.println(log);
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