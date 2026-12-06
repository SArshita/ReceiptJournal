package in.receiptjournal.analytics;

import in.receiptjournal.account.AccountRepository;
import in.receiptjournal.transaction.FinancialTransaction;
import in.receiptjournal.transaction.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class AnalyticsService {
    private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");
    private final TransactionRepository transactions;
    private final AccountRepository accounts;
    public AnalyticsService(TransactionRepository transactions, AccountRepository accounts) { this.transactions = transactions; this.accounts = accounts; }

    @Transactional(readOnly = true)
    public Overview overview(UUID userId, YearMonth selectedMonth) {
        LocalDate monthStart = selectedMonth.atDay(1);
        Instant start = monthStart.atStartOfDay(INDIA).toInstant();
        Instant end = monthStart.plusMonths(1).atStartOfDay(INDIA).toInstant();
        var all = transactions.findAllByUser_IdOrderByOccurredAtDesc(userId);
        var month = all.stream().filter(t -> !t.getOccurredAt().isBefore(start) && t.getOccurredAt().isBefore(end)).toList();
        BigDecimal income = sum(month, "INCOME");
        BigDecimal expenses = sum(month, "EXPENSE");
        BigDecimal savings = income.subtract(expenses);
        int savingsRate = income.signum() == 0 ? 0 : savings.multiply(BigDecimal.valueOf(100))
                .divide(income, 0, RoundingMode.HALF_UP).intValue();
        BigDecimal balance = accounts.findAllByUser_IdAndArchivedFalseOrderByCreatedAtAsc(userId).stream()
                .map(account -> account.getBalance()).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, BigDecimal> categoryTotals = new LinkedHashMap<>();
        month.stream().filter(t -> t.getType().equals("EXPENSE"))
                .forEach(t -> categoryTotals.merge(t.getCategory() == null ? "Uncategorised" : t.getCategory().getName(),
                        t.getAmount(), BigDecimal::add));
        var categoryData = categoryTotals.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed()).limit(6)
                .map(entry -> new CategorySpend(entry.getKey(), entry.getValue())).toList();
        ArrayList<MonthSpend> months = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            LocalDate first = monthStart.minusMonths(i);
            Instant from = first.atStartOfDay(INDIA).toInstant();
            Instant until = first.plusMonths(1).atStartOfDay(INDIA).toInstant();
            var transactionsInMonth = all.stream().filter(t -> !t.getOccurredAt().isBefore(from) && t.getOccurredAt().isBefore(until)).toList();
            String label = first.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            months.add(new MonthSpend(label, sum(transactionsInMonth, "INCOME"), sum(transactionsInMonth, "EXPENSE")));
        }
        return new Overview(income, expenses, savings, balance, savingsRate, months, categoryData);
    }

    private static BigDecimal sum(java.util.List<FinancialTransaction> transactions, String type) {
        return transactions.stream().filter(t -> t.getType().equals(type)).map(FinancialTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public record Overview(BigDecimal income, BigDecimal expenses, BigDecimal savings, BigDecimal balance,
                           int savingsRate, java.util.List<MonthSpend> monthly, java.util.List<CategorySpend> categories) {}
    public record MonthSpend(String month, BigDecimal income, BigDecimal expenses) {}
    public record CategorySpend(String name, BigDecimal amount) {}
}
