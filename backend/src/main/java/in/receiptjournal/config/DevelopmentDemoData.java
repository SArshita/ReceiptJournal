package in.receiptjournal.config;

import in.receiptjournal.account.Account;
import in.receiptjournal.account.AccountRepository;
import in.receiptjournal.budget.Budget;
import in.receiptjournal.budget.BudgetRepository;
import in.receiptjournal.category.Category;
import in.receiptjournal.category.CategoryRepository;
import in.receiptjournal.category.DefaultCategories;
import in.receiptjournal.goal.SavingsGoal;
import in.receiptjournal.goal.SavingsGoalRepository;
import in.receiptjournal.transaction.FinancialTransaction;
import in.receiptjournal.transaction.TransactionRepository;
import in.receiptjournal.user.AppUser;
import in.receiptjournal.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

@Component
@Profile("dev")
public class DevelopmentDemoData implements CommandLineRunner {
    private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");
    private final boolean enabled;
    private final String email;
    private final String password;
    private final UserRepository users;
    private final AccountRepository accounts;
    private final CategoryRepository categories;
    private final TransactionRepository transactions;
    private final BudgetRepository budgets;
    private final SavingsGoalRepository goals;
    private final PasswordEncoder passwordEncoder;

    public DevelopmentDemoData(@Value("${app.demo.enabled:false}") boolean enabled,
                               @Value("${DEMO_EMAIL:demo@receiptjournal.in}") String email,
                               @Value("${DEMO_PASSWORD:JournalDemo2026!}") String password,
                               UserRepository users, AccountRepository accounts, CategoryRepository categories,
                               TransactionRepository transactions, BudgetRepository budgets,
                               SavingsGoalRepository goals, PasswordEncoder passwordEncoder) {
        this.enabled = enabled; this.email = email.toLowerCase(java.util.Locale.ROOT); this.password = password;
        this.users = users; this.accounts = accounts; this.categories = categories; this.transactions = transactions;
        this.budgets = budgets; this.goals = goals; this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled || users.existsByEmailIgnoreCase(email)) return;
        AppUser user = users.save(new AppUser("Aarav Mehta", email, passwordEncoder.encode(password)));
        Map<String, Category> byName = new HashMap<>(DefaultCategories.seed(user, categories));
        Category salaryCategory = byName.get("Salary");
        Account salary = accounts.save(new Account(user, "HDFC Salary Account", "SAVINGS", "INR",
                new BigDecimal("25000.00"), null));
        Account cash = accounts.save(new Account(user, "Cash & UPI wallet", "CASH", "INR",
                new BigDecimal("1850.00"), null));
        Account investment = accounts.save(new Account(user, "Index fund account", "INVESTMENT", "INR",
                new BigDecimal("42000.00"), null));
        accounts.save(new Account(user, "Everyday credit card", "CREDIT_CARD", "INR",
                new BigDecimal("-9400.00"), new BigDecimal("120000.00")));

        YearMonth currentMonth = YearMonth.now(INDIA);
        String[] merchantNames = {"Spice Story", "Green Basket Market", "Metro Travel", "Willow Homes", "Daily Grind"};
        String[] categoryNames = {"Food", "Groceries", "Transport", "Housing", "Subscriptions"};
        String[] titles = {"Dinner with friends", "The weekly groceries", "Metro card top-up", "Monthly rent", "Music subscription"};
        String[] amounts = {"680.00", "6250.00", "1450.00", "23500.00", "299.00"};

        for (int monthsAgo = 5; monthsAgo >= 0; monthsAgo--) {
            YearMonth month = currentMonth.minusMonths(monthsAgo);
            Instant salaryDate = month.atDay(1).atStartOfDay(INDIA).toInstant();
            saveTransaction(user, salary, null, salaryCategory, "INCOME", "98500.00", "Monthly salary",
                    "Northstar Design Studio", salaryDate);
            for (int i = 0; i < categoryNames.length; i++) {
                int day = Math.min(2 + i * 2, LocalDate.now(INDIA).getDayOfMonth());
                if (!month.equals(currentMonth)) day = Math.min(2 + i * 2, month.lengthOfMonth());
                saveTransaction(user, i == 2 ? cash : salary, null, byName.get(categoryNames[i]), "EXPENSE",
                        amounts[i], titles[i], merchantNames[i], month.atDay(day).atStartOfDay(INDIA).toInstant());
            }
            saveTransaction(user, salary, investment, null, "TRANSFER", "8000.00", "Monthly investment contribution",
                    "Personal transfer", month.atDay(1).atStartOfDay(INDIA).toInstant());
        }

        budgets.save(new Budget(user, byName.get("Housing"), "Home & rent", new BigDecimal("26000.00"), "MONTHLY", 90));
        budgets.save(new Budget(user, null, "Everyday spending", new BigDecimal("56000.00"), "MONTHLY", 80));
        goals.save(new SavingsGoal(user, "Emergency cushion", new BigDecimal("150000.00"),
                new BigDecimal("64250.00"), LocalDate.now(INDIA).plusMonths(11), "#DDF2E8"));
        goals.save(new SavingsGoal(user, "A little trip to Kerala", new BigDecimal("50000.00"),
                new BigDecimal("34000.00"), LocalDate.now(INDIA).plusMonths(4), "#F8DCE6"));
    }

    private void saveTransaction(AppUser user, Account account, Account destination, Category category,
                                 String type, String amount, String title, String merchant, Instant at) {
        BigDecimal value = new BigDecimal(amount);
        switch (type) {
            case "INCOME" -> account.changeBalance(value);
            case "EXPENSE" -> account.changeBalance(value.negate());
            case "TRANSFER" -> { account.changeBalance(value.negate()); destination.changeBalance(value); }
            default -> throw new IllegalStateException("Unsupported development demo transaction type.");
        }
        transactions.save(new FinancialTransaction(user, account, destination, category, type, value,
                "INR", title, null, merchant, "UPI", at));
    }
}
