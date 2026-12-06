package in.receiptjournal.transaction;

import in.receiptjournal.account.Account;
import in.receiptjournal.account.AccountRepository;
import in.receiptjournal.audit.AuditService;
import in.receiptjournal.category.Category;
import in.receiptjournal.category.CategoryService;
import in.receiptjournal.user.AppUser;
import in.receiptjournal.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {
    private final TransactionRepository transactions;
    private final AccountRepository accounts;
    private final UserRepository users;
    private final CategoryService categoryService;
    private final AuditService audit;

    public TransactionService(TransactionRepository transactions, AccountRepository accounts,
                              UserRepository users, CategoryService categoryService, AuditService audit) {
        this.transactions = transactions; this.accounts = accounts; this.users = users;
        this.categoryService = categoryService; this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<TransactionView> list(UUID userId) {
        return transactions.findAllByUser_IdOrderByOccurredAtDesc(userId).stream()
                .map(TransactionService::view).toList();
    }

    @Transactional
    public TransactionView create(UUID userId, @Valid TransactionInput input) {
        FinancialTransaction transaction = createEntity(userId, input);
        post(transaction);
        FinancialTransaction saved = transactions.save(transaction);
        audit.record(userId, "CREATE", "TRANSACTION", saved.getId());
        return view(saved);
    }

    @Transactional
    public TransactionView update(UUID userId, UUID id, @Valid TransactionInput input) {
        FinancialTransaction previous = owned(userId, id);
        reverse(previous);
        FinancialTransaction replacement = createEntity(userId, input);
        previous.updateFrom(replacement);
        post(previous);
        FinancialTransaction saved = transactions.save(previous);
        audit.record(userId, "UPDATE", "TRANSACTION", saved.getId());
        return view(saved);
    }

    @Transactional
    public void delete(UUID userId, UUID id) {
        FinancialTransaction transaction = owned(userId, id);
        reverse(transaction);
        transactions.delete(transaction);
        audit.record(userId, "DELETE", "TRANSACTION", id);
    }

    private FinancialTransaction createEntity(UUID userId, TransactionInput input) {
        AppUser user = users.findById(userId).orElseThrow(EntityNotFoundException::new);
        Account account = accounts.findByIdAndUser_IdAndArchivedFalse(input.accountId(), userId)
                .orElseThrow(() -> new IllegalArgumentException("Choose one of your active accounts."));
        Account destination = null;
        if (input.type().equals("TRANSFER")) {
            if (input.destinationAccountId() == null) throw new IllegalArgumentException("Choose a destination account for a transfer.");
            destination = accounts.findByIdAndUser_IdAndArchivedFalse(input.destinationAccountId(), userId)
                    .orElseThrow(() -> new IllegalArgumentException("Choose one of your active destination accounts."));
            if (account.getId().equals(destination.getId())) throw new IllegalArgumentException("A transfer needs two different accounts.");
            if (!account.getCurrency().equals(destination.getCurrency())) throw new IllegalArgumentException("Transfers must use accounts with the same currency.");
        } else if (input.destinationAccountId() != null) {
            throw new IllegalArgumentException("Only a transfer can have a destination account.");
        }
        String currency = input.currency() == null ? account.getCurrency() : input.currency();
        if (!account.getCurrency().equals(currency)) throw new IllegalArgumentException("The selected account and transaction currencies must match.");
        Category category = input.categoryId() == null ? null : categoryService.owned(userId, input.categoryId());
        if (category != null) {
            String expected = input.type().equals("INCOME") ? "INCOME" : "EXPENSE";
            if (!category.getType().equals(expected)) throw new IllegalArgumentException("Choose a category matching this transaction type.");
        }
        BigDecimal amount = input.amount().setScale(2, RoundingMode.UNNECESSARY);
        return new FinancialTransaction(user, account, destination, category, input.type(), amount,
                currency, input.title().trim(), input.description(), input.merchantName(),
                input.paymentMethod(), input.occurredAt());
    }

    private void post(FinancialTransaction transaction) {
        BigDecimal amount = transaction.getAmount();
        switch (transaction.getType()) {
            case "INCOME", "REFUND" -> transaction.getAccount().changeBalance(amount);
            case "EXPENSE", "INVESTMENT", "LOAN_PAYMENT" -> transaction.getAccount().changeBalance(amount.negate());
            case "TRANSFER" -> {
                transaction.getAccount().changeBalance(amount.negate());
                transaction.getDestinationAccount().changeBalance(amount);
            }
            default -> throw new IllegalArgumentException("Choose a supported transaction type.");
        }
    }

    private void reverse(FinancialTransaction transaction) {
        BigDecimal amount = transaction.getAmount();
        switch (transaction.getType()) {
            case "INCOME", "REFUND" -> transaction.getAccount().changeBalance(amount.negate());
            case "EXPENSE", "INVESTMENT", "LOAN_PAYMENT" -> transaction.getAccount().changeBalance(amount);
            case "TRANSFER" -> {
                transaction.getAccount().changeBalance(amount);
                transaction.getDestinationAccount().changeBalance(amount.negate());
            }
            default -> throw new IllegalStateException("A stored transaction has an unsupported type.");
        }
    }

    private FinancialTransaction owned(UUID userId, UUID id) {
        return transactions.findByIdAndUser_Id(id, userId).orElseThrow(EntityNotFoundException::new);
    }

    private static TransactionView view(FinancialTransaction t) {
        return new TransactionView(t.getId(), t.getType(), t.getAmount(), t.getCurrency(), t.getTitle(),
                t.getDescription(), t.getMerchantName(), t.getPaymentMethod(), t.getOccurredAt(),
                t.getCategory() == null ? null : t.getCategory().getId(),
                t.getCategory() == null ? null : t.getCategory().getName(), t.getAccount().getId(),
                t.getAccount().getName(), t.getDestinationAccount() == null ? null : t.getDestinationAccount().getId(),
                t.getDestinationAccount() == null ? null : t.getDestinationAccount().getName());
    }

    public record TransactionInput(
            @Pattern(regexp = "INCOME|EXPENSE|TRANSFER|REFUND|INVESTMENT|LOAN_PAYMENT") String type,
            @NotNull @DecimalMin(value = "0.01") @Digits(integer = 16, fraction = 2) BigDecimal amount,
            @Pattern(regexp = "[A-Z]{3}") String currency,
            @NotBlank @Size(max = 160) String title,
            @Size(max = 1000) String description,
            @Size(max = 120) String merchantName,
            @Size(max = 40) String paymentMethod,
            @NotNull UUID accountId,
            UUID destinationAccountId,
            UUID categoryId,
            @NotNull @PastOrPresent Instant occurredAt) {}

    public record TransactionView(UUID id, String type, BigDecimal amount, String currency, String title,
                                  String description, String merchantName, String paymentMethod, Instant occurredAt,
                                  UUID categoryId, String categoryName, UUID accountId, String accountName,
                                  UUID destinationAccountId, String destinationAccountName) {}
}
