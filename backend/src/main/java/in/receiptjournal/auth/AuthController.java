package in.receiptjournal.auth;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    private final Duration refreshTtl;
    private final boolean secureCookie;

    public AuthController(AuthService auth, @Value("${app.jwt.refresh-ttl}") Duration refreshTtl,
                          @Value("${app.cookie.secure:false}") boolean secureCookie) {
        this.auth = auth; this.refreshTtl = refreshTtl; this.secureCookie = secureCookie;
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody Registration request, HttpServletResponse response) {
        return response(auth.register(request.name(), request.email(), request.password()), response);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody Login request, HttpServletResponse response) {
        return response(auth.login(request.email(), request.password()), response);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@CookieValue(name = "RJ_REFRESH", required = false) String token,
                                HttpServletResponse response) {
        return response(auth.refresh(token), response);
    }

    @PostMapping("/logout")
    public void logout(@CookieValue(name = "RJ_REFRESH", required = false) String token,
                       HttpServletResponse response) {
        auth.revoke(token);
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie("", Duration.ZERO).toString());
    }

    private AuthResponse response(AuthService.Session session, HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie(session.refreshToken(), refreshTtl).toString());
        return new AuthResponse(session.accessToken(), session.user());
    }

    private ResponseCookie refreshCookie(String value, Duration maxAge) {
        return ResponseCookie.from("RJ_REFRESH", value).httpOnly(true).secure(secureCookie)
                .sameSite("Strict").path("/api/auth").maxAge(maxAge).build();
    }

    public record Registration(@NotBlank @Size(min = 2, max = 100) String name,
                               @NotBlank @Email @Size(max = 254) String email,
                               @NotBlank @Size(min = 8, max = 72) String password) {}
    public record Login(@NotBlank @Email @Size(max = 254) String email,
                        @NotBlank @Size(min = 8, max = 72) String password) {}
    public record AuthResponse(String accessToken, AuthService.UserView user) {}
}
