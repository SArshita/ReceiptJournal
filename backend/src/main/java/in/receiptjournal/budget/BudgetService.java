package in.receiptjournal.budget;

import in.receiptjournal.category.Category;
import in.receiptjournal.category.CategoryService;
import in.receiptjournal.transaction.FinancialTransaction;
import in.receiptjournal.transaction.TransactionRepository;
import in.receiptjournal.user.AppUser;
import in.receiptjournal.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.UUID;

@Service
public class BudgetService {
    private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");
    private final BudgetRepository budgets;
    private final TransactionRepository transactions;
    private final UserRepository users;
    private final CategoryService categoryService;
    public BudgetService(BudgetRepository budgets, TransactionRepository transactions, UserRepository users, CategoryService categoryService) {
        this.budgets = budgets; this.transactions = transactions; this.users = users; this.categoryService = categoryService;
    }
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<BudgetView> list(UUID userId) {
        return budgets.findAllByUser_IdOrderByCreatedAtAsc(userId).stream().map(b -> view(b, spent(b, userId))).toList();
    }
    @Transactional
    public BudgetView create(UUID userId, @Valid BudgetInput input) {
        AppUser user = users.findById(userId).orElseThrow(EntityNotFoundException::new);
        Category category = input.categoryId() == null ? null : categoryService.owned(userId, input.categoryId());
        if (category != null && !category.getType().equals("EXPENSE"))
            throw new IllegalArgumentException("A budget can only be linked to an expense category.");
        Budget budget = budgets.save(new Budget(user, category, input.name().trim(), input.amount(),
                input.period(), input.warningThreshold()));
        return view(budget, BigDecimal.ZERO);
    }
    @Transactional
    public BudgetView update(UUID userId, UUID id, @Valid BudgetInput input) {
        Budget budget = owned(userId, id);
        Category category = input.categoryId() == null ? null : categoryService.owned(userId, input.categoryId());
        if (category != null && !category.getType().equals("EXPENSE"))
            throw new IllegalArgumentException("A budget can only be linked to an expense category.");
        budget.update(category, input.name().trim(), input.amount(), input.period(), input.warningThreshold());
        return view(budget, spent(budget, userId));
    }
    @Transactional
    public void delete(UUID userId, UUID id) { budgets.delete(owned(userId, id)); }
    private Budget owned(UUID userId, UUID id) {
        return budgets.findByIdAndUser_Id(id, userId).orElseThrow(EntityNotFoundException::new);
    }
    private BigDecimal spent(Budget budget, UUID userId) {
        LocalDate today = LocalDate.now(INDIA);
        LocalDate from = budget.getPeriod().equals("WEEKLY")
                ? today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                : today.withDayOfMonth(1);
        LocalDate untilDate = budget.getPeriod().equals("WEEKLY") ? from.plusWeeks(1) : from.plusMonths(1);
        Instant start = from.atStartOfDay(INDIA).toInstant();
        Instant end = untilDate.atStartOfDay(INDIA).toInstant();
        return transactions.findAllByUser_IdOrderByOccurredAtDesc(userId).stream()
                .filter(t -> t.getType().equals("EXPENSE") && !t.getOccurredAt().isBefore(start) && t.getOccurredAt().isBefore(end))
                .filter(t -> budget.getCategory() == null ||
                        (t.getCategory() != null && t.getCategory().getId().equals(budget.getCategory().getId())))
                .map(FinancialTransaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    private static BudgetView view(Budget budget, BigDecimal spent) {
        return new BudgetView(budget.getId(), budget.getName(), budget.getAmount(), spent, budget.getPeriod(),
                budget.getWarningThreshold(), budget.getCategory() == null ? null : budget.getCategory().getId(),
                budget.getCategory() == null ? null : budget.getCategory().getName());
    }
    public record BudgetInput(@NotBlank @Size(max = 100) String name,
                              @NotNull @DecimalMin(value = "0.01") @Digits(integer = 16, fraction = 2) BigDecimal amount,
                              @Pattern(regexp = "WEEKLY|MONTHLY") String period,
                              UUID categoryId,
                              @Min(1) @Max(100) int warningThreshold) {}
    public record BudgetView(UUID id, String name, BigDecimal amount, BigDecimal spent, String period,
                             int warningThreshold, UUID categoryId, String categoryName) {}
}
