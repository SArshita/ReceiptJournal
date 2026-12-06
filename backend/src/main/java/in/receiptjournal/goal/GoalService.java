package in.receiptjournal.goal;

import in.receiptjournal.user.AppUser;
import in.receiptjournal.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class GoalService {
    private final SavingsGoalRepository goals;
    private final GoalContributionRepository contributions;
    private final UserRepository users;
    public GoalService(SavingsGoalRepository goals, GoalContributionRepository contributions, UserRepository users) {
        this.goals = goals; this.contributions = contributions; this.users = users;
    }
    public List<GoalView> list(UUID userId) {
        return goals.findAllByUser_IdAndArchivedFalseOrderByCreatedAtAsc(userId).stream().map(GoalService::view).toList();
    }
    @Transactional
    public GoalView create(UUID userId, @Valid GoalInput input) {
        AppUser user = users.findById(userId).orElseThrow(EntityNotFoundException::new);
        SavingsGoal goal = goals.save(new SavingsGoal(user, input.name().trim(), input.targetAmount(),
                input.initialAmount(), input.targetDate(), input.color()));
        if (input.initialAmount().signum() > 0) contributions.save(new GoalContribution(goal, input.initialAmount(), "Initial saved amount"));
        return view(goal);
    }
    @Transactional
    public GoalView update(UUID userId, UUID id, @Valid GoalUpdate input) {
        SavingsGoal goal = owned(userId, id);
        goal.update(input.name().trim(), input.targetAmount(), input.targetDate(), input.color());
        return view(goal);
    }
    @Transactional
    public GoalView adjust(UUID userId, UUID id, @Valid ContributionInput input) {
        if (input.amount().signum() == 0) throw new IllegalArgumentException("Enter a contribution or withdrawal greater than zero.");
        SavingsGoal goal = owned(userId, id);
        goal.contribute(input.amount());
        contributions.save(new GoalContribution(goal, input.amount(), input.note()));
        return view(goal);
    }
    public List<ContributionView> history(UUID userId, UUID id) {
        SavingsGoal goal = owned(userId, id);
        return contributions.findAllByGoal_IdOrderByContributedAtDesc(goal.getId()).stream()
                .map(c -> new ContributionView(c.getId(), c.getAmount(), c.getNote(), c.getContributedAt())).toList();
    }
    @Transactional
    public void archive(UUID userId, UUID id) { owned(userId, id).archive(); }
    private SavingsGoal owned(UUID userId, UUID id) {
        return goals.findByIdAndUser_IdAndArchivedFalse(id, userId).orElseThrow(EntityNotFoundException::new);
    }
    private static GoalView view(SavingsGoal g) {
        return new GoalView(g.getId(), g.getName(), g.getTargetAmount(), g.getSavedAmount(), g.isCompleted(), g.getTargetDate(), g.getColor());
    }
    public record GoalInput(@NotBlank @Size(max = 100) String name,
                            @NotNull @DecimalMin(value = "0.01") @Digits(integer = 16, fraction = 2) BigDecimal targetAmount,
                            @NotNull @DecimalMin(value = "0.00") @Digits(integer = 16, fraction = 2) BigDecimal initialAmount,
                            LocalDate targetDate,
                            @Pattern(regexp = "#[0-9A-Fa-f]{6}") String color) {
        public GoalInput { if (initialAmount == null) initialAmount = BigDecimal.ZERO; if (color == null) color = "#EAE2FA"; }
    }
    public record GoalUpdate(@NotBlank @Size(max = 100) String name,
                             @NotNull @DecimalMin(value = "0.01") @Digits(integer = 16, fraction = 2) BigDecimal targetAmount,
                             LocalDate targetDate, @Pattern(regexp = "#[0-9A-Fa-f]{6}") String color) {}
    public record ContributionInput(@NotNull @Digits(integer = 16, fraction = 2) BigDecimal amount,
                                    @Size(max = 300) String note) {}
    public record GoalView(UUID id, String name, BigDecimal targetAmount, BigDecimal savedAmount,
                           boolean completed, LocalDate targetDate, String color) {}
    public record ContributionView(UUID id, BigDecimal amount, String note, Instant contributedAt) {}
}
