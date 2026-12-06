package in.receiptjournal.account;

import in.receiptjournal.audit.AuditService;
import in.receiptjournal.transaction.TransactionRepository;
import in.receiptjournal.user.AppUser;
import in.receiptjournal.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {
    private final AccountRepository accounts;
    private final UserRepository users;
    private final TransactionRepository transactions;
    private final AuditService audit;

    public AccountService(AccountRepository accounts, UserRepository users, TransactionRepository transactions, AuditService audit) {
        this.accounts = accounts; this.users = users; this.transactions = transactions; this.audit = audit;
    }

    public List<AccountView> list(UUID userId) {
        return accounts.findAllByUser_IdAndArchivedFalseOrderByCreatedAtAsc(userId).stream()
                .map(AccountService::view).toList();
    }

    @Transactional
    public AccountView create(UUID userId, @Valid AccountInput input) {
        AppUser user = users.findById(userId).orElseThrow(EntityNotFoundException::new);
        Account account = new Account(user, input.name().trim(), input.type(), input.currency(),
                input.openingBalance(), input.creditLimit());
        Account saved = accounts.save(account);
        audit.record(userId, "CREATE", "ACCOUNT", saved.getId());
        return view(saved);
    }

    @Transactional
    public AccountView update(UUID userId, UUID id, @Valid AccountUpdate input) {
        Account account = owned(userId, id);
        boolean hasTransactions = transactions.findAllByUser_IdOrderByOccurredAtDesc(userId).stream()
                .anyMatch(tx -> tx.getAccount().getId().equals(id) ||
                        (tx.getDestinationAccount() != null && tx.getDestinationAccount().getId().equals(id)));
        if (!account.getCurrency().equals(input.currency()) && hasTransactions) {
            throw new IllegalArgumentException("The currency cannot change while this account has transactions.");
        }
        account.update(input.name().trim(), input.type(), input.currency(), input.creditLimit());
        audit.record(userId, "UPDATE", "ACCOUNT", id);
        return view(account);
    }

    @Transactional
    public void archive(UUID userId, UUID id) {
        Account account = owned(userId, id);
        if (transactions.findAllByUser_IdOrderByOccurredAtDesc(userId).stream()
                .anyMatch(tx -> tx.getAccount().getId().equals(id) ||
                        (tx.getDestinationAccount() != null && tx.getDestinationAccount().getId().equals(id)))) {
            throw new IllegalArgumentException("Accounts with transaction history cannot be archived.");
        }
        account.archive();
        audit.record(userId, "ARCHIVE", "ACCOUNT", id);
    }

    public Account owned(UUID userId, UUID id) {
        return accounts.findByIdAndUser_IdAndArchivedFalse(id, userId).orElseThrow(EntityNotFoundException::new);
    }

    private static AccountView view(Account account) {
        return new AccountView(account.getId(), account.getName(), account.getType(), account.getCurrency(),
                account.getBalance(), account.getCreditLimit());
    }

    public record AccountInput(@NotBlank @Size(max = 100) String name,
                               @Pattern(regexp = "SAVINGS|CURRENT|CASH|CREDIT_CARD|DIGITAL_WALLET|INVESTMENT|OTHER") String type,
                               @Pattern(regexp = "[A-Z]{3}") String currency,
                               @Digits(integer = 16, fraction = 2) BigDecimal openingBalance,
                               @DecimalMin(value = "0.00") @Digits(integer = 16, fraction = 2) BigDecimal creditLimit) {
        public AccountInput {
            if (openingBalance == null) openingBalance = BigDecimal.ZERO;
            if (currency == null) currency = "INR";
        }
    }
    public record AccountUpdate(@NotBlank @Size(max = 100) String name,
                                @Pattern(regexp = "SAVINGS|CURRENT|CASH|CREDIT_CARD|DIGITAL_WALLET|INVESTMENT|OTHER") String type,
                                @Pattern(regexp = "[A-Z]{3}") String currency,
                                @DecimalMin(value = "0.00") @Digits(integer = 16, fraction = 2) BigDecimal creditLimit) {}
    public record AccountView(UUID id, String name, String type, String currency, BigDecimal balance, BigDecimal creditLimit) {}
}
