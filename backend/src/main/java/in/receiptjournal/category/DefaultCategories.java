package in.receiptjournal.category;

import in.receiptjournal.user.AppUser;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DefaultCategories {
    private static final List<String> EXPENSES = List.of(
            "Food", "Groceries", "Transport", "Shopping", "Housing", "Utilities", "Healthcare", "Education",
            "Travel", "Entertainment", "Subscriptions", "Insurance", "Investments", "Gifts", "Taxes", "Business",
            "Personal Care", "Pets", "Family", "Donations", "Fitness", "EMI & Loans", "Miscellaneous");
    private static final List<String> INCOMES = List.of(
            "Salary", "Freelance", "Business", "Interest", "Rental", "Dividends", "Bonus", "Gifts", "Other Income");
    private static final List<String> COLORS = List.of("#F8DCE6", "#DDF2E8", "#DDEBFA", "#FFF0C7", "#EAE2FA");

    private DefaultCategories() {}

    public static Map<String, Category> seed(AppUser user, CategoryRepository repository) {
        Map<String, Category> seeded = new LinkedHashMap<>();
        add(user, repository, seeded, EXPENSES, "EXPENSE");
        add(user, repository, seeded, INCOMES, "INCOME");
        return seeded;
    }

    private static void add(AppUser user, CategoryRepository repository, Map<String, Category> result,
                            List<String> names, String type) {
        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i);
            result.put(name, repository.save(new Category(user, name, type, COLORS.get(i % COLORS.size()))));
        }
    }
}
