package in.receiptjournal.auth;

import in.receiptjournal.category.CategoryRepository;
import in.receiptjournal.category.DefaultCategories;
import in.receiptjournal.config.JwtService;
import in.receiptjournal.user.AppUser;
import in.receiptjournal.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

@Service
public class AuthService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final UserRepository users;
    private final CategoryRepository categories;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final Duration refreshTtl;
    private final String demoEmail;
    private final String demoPassword;

    public AuthService(UserRepository users, CategoryRepository categories, RefreshTokenRepository refreshTokens,
                       PasswordEncoder passwordEncoder, JwtService jwtService,
                       @Value("${app.jwt.refresh-ttl}") Duration refreshTtl,
                       @Value("${DEMO_EMAIL:demo@receiptjournal.in}") String demoEmail,
                       @Value("${DEMO_PASSWORD:JournalDemo2026!}") String demoPassword) {
        this.users = users; this.categories = categories; this.refreshTokens = refreshTokens;
        this.passwordEncoder = passwordEncoder; this.jwtService = jwtService; this.refreshTtl = refreshTtl;
        this.demoEmail = demoEmail.toLowerCase(java.util.Locale.ROOT); this.demoPassword = demoPassword;
    }

    @Transactional
    public Session register(String name, String email, String password) {
        String normalizedEmail = email.trim().toLowerCase(java.util.Locale.ROOT);
        if (users.existsByEmailIgnoreCase(normalizedEmail)) throw new IllegalArgumentException("An account with that email already exists.");
        AppUser user = users.save(new AppUser(name.trim(), normalizedEmail, passwordEncoder.encode(password)));
        seedCategories(user);
        return createSession(user);
    }

    @Transactional
    public Session login(String email, String password) {
        AppUser user = users.findByEmailIgnoreCase(email.trim())
                .filter(value -> passwordEncoder.matches(password, value.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("The email or password is not correct."));
        return createSession(user);
    }

    @Transactional
    public Session refresh(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) throw new BadCredentialsException("A valid session is required.");
        RefreshToken oldToken = refreshTokens.findByTokenHashAndRevokedAtIsNullAndExpiresAtAfter(hash(rawToken), Instant.now())
                .orElseThrow(() -> new BadCredentialsException("A valid session is required."));
        oldToken.revoke();
        return createSession(oldToken.getUser());
    }

    @Transactional
    public void revoke(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) return;
        refreshTokens.findByTokenHashAndRevokedAtIsNullAndExpiresAtAfter(hash(rawToken), Instant.now())
                .ifPresent(RefreshToken::revoke);
    }

    @Transactional
    public UserView changeProfile(java.util.UUID userId, String name) {
        AppUser user = users.findById(userId).orElseThrow(EntityNotFoundException::new);
        user.setName(name.trim());
        return view(user);
    }

    public UserView user(java.util.UUID id) {
        return view(users.findById(id).orElseThrow(EntityNotFoundException::new));
    }

    private Session createSession(AppUser user) {
        byte[] bytes = new byte[48]; RANDOM.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        refreshTokens.save(new RefreshToken(user, hash(rawToken), Instant.now().plus(refreshTtl)));
        return new Session(jwtService.issueAccessToken(user), rawToken, view(user));
    }

    private void seedCategories(AppUser user) {
        DefaultCategories.seed(user, categories);
    }

    public static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is required to protect refresh tokens.", exception);
        }
    }

    private UserView view(AppUser user) { return new UserView(user.getId(), user.getName(), user.getEmail()); }
    public record UserView(java.util.UUID id, String name, String email) {}
    public record Session(String accessToken, String refreshToken, UserView user) {}
    public String demoEmail() { return demoEmail; }
    public String demoPassword() { return demoPassword; }
}
