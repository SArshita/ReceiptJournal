package in.receiptjournal.transaction;

import in.receiptjournal.account.Account;
import in.receiptjournal.account.AccountRepository;
import in.receiptjournal.audit.AuditService;
import in.receiptjournal.category.CategoryService;
import in.receiptjournal.user.AppUser;
import in.receiptjournal.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TransactionServiceTest {
    private final TransactionRepository transactions = mock(TransactionRepository.class);
    private final AccountRepository accounts = mock(AccountRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final CategoryService categories = mock(CategoryService.class);
    private final AuditService audit = mock(AuditService.class);
    private final UUID userId = UUID.randomUUID();
    private final AppUser user = new AppUser("Samira Rao", "samira@example.in", "test-hash");
    private final Account savings = new Account(user, "Savings", "SAVINGS", "INR", new BigDecimal("1000.00"), null);
    private final Account wallet = new Account(user, "Wallet", "CASH", "INR", new BigDecimal("500.00"), null);
    private TransactionService service;

    @BeforeEach
    void setUp() {
        service = new TransactionService(transactions, accounts, users, categories, audit);
        when(users.findById(userId)).thenReturn(Optional.of(user));
        when(accounts.findByIdAndUser_IdAndArchivedFalse(savings.getId(), userId)).thenReturn(Optional.of(savings));
        when(accounts.findByIdAndUser_IdAndArchivedFalse(wallet.getId(), userId)).thenReturn(Optional.of(wallet));
        when(transactions.save(any(FinancialTransaction.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void expenseReducesBalanceAndDeletingItRestoresBalance() {
        var expense = input("EXPENSE", "125.40", savings.getId(), null);
        var saved = service.create(userId, expense);
        assertEquals(new BigDecimal("874.60"), savings.getBalance());

        when(transactions.findByIdAndUser_Id(saved.id(), userId)).thenReturn(
                Optional.of(new FinancialTransaction(user, savings, null, null, "EXPENSE", expense.amount(), "INR",
                        "Coffee", null, null, null, expense.occurredAt())));
        service.delete(userId, saved.id());

        assertEquals(new BigDecimal("1000.00"), savings.getBalance());
    }

    @Test
    void transferMovesMoneyWithoutChangingCombinedAccountBalance() {
        service.create(userId, input("TRANSFER", "225.15", savings.getId(), wallet.getId()));

        assertEquals(new BigDecimal("774.85"), savings.getBalance());
        assertEquals(new BigDecimal("725.15"), wallet.getBalance());
        assertEquals(new BigDecimal("1500.00"), savings.getBalance().add(wallet.getBalance()));
    }

    @Test
    void updatingAnExpenseReversesItsOldPostingBeforeApplyingTheNewOne() {
        var originalInput = input("EXPENSE", "100.00", savings.getId(), null);
        var original = service.create(userId, originalInput);
        var stored = new FinancialTransaction(user, savings, null, null, "EXPENSE", originalInput.amount(), "INR",
                "Coffee", null, null, null, originalInput.occurredAt());
        when(transactions.findByIdAndUser_Id(original.id(), userId)).thenReturn(Optional.of(stored));

        service.update(userId, original.id(), input("EXPENSE", "300.00", savings.getId(), null));

        assertEquals(new BigDecimal("700.00"), savings.getBalance());
    }

    private TransactionService.TransactionInput input(String type, String amount, UUID accountId, UUID destination) {
        return new TransactionService.TransactionInput(type, new BigDecimal(amount), "INR", "Coffee",
                null, null, "UPI", accountId, destination, null, Instant.parse("2026-02-01T10:00:00Z"));
    }
}
