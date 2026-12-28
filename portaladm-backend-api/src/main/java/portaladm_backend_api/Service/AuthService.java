package portaladm_backend_api.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import portaladm_backend_api.DTO.ChangePasswordRequest;
import portaladm_backend_api.DTO.LoginRequest;
import portaladm_backend_api.DTO.LoginResponse;
import portaladm_backend_api.DTO.UserResponse;
import portaladm_backend_api.dateBase.Model.User;
import portaladm_backend_api.dateBase.Model.UserSession;
import portaladm_backend_api.dateBase.Repository.UserRepository;
import portaladm_backend_api.dateBase.Repository.UserSessionRepository;
import portaladm_backend_api.exception.InvalidRequestException;
import portaladm_backend_api.exception.UnauthorizedException;
import portaladm_backend_api.utils.CurrentUser;
import portaladm_backend_api.utils.LoginAttemptLimiter;

/** Login, sessões (token opaco guardado como hash no banco) e troca de senha. */
@Service
public class AuthService {

    /** O BCrypt só lê os 72 primeiros bytes da senha. */
    private static final int MAX_PASSWORD_BYTES = 72;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository users;
    private final UserSessionRepository sessions;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptLimiter limiter;
    private final Duration sessionTtl;
    /** Usado quando o email não existe, para a resposta demorar o mesmo e não revelar quais emails têm conta. */
    private final String dummyHash;

    public AuthService(
            UserRepository users,
            UserSessionRepository sessions,
            PasswordEncoder passwordEncoder,
            LoginAttemptLimiter limiter,
            @Value("${portaladm.auth.session-ttl:12h}") Duration sessionTtl) {
        this.users = users;
        this.sessions = sessions;
        this.passwordEncoder = passwordEncoder;
        this.limiter = limiter;
        this.sessionTtl = sessionTtl;
        this.dummyHash = passwordEncoder.encode("senha-que-nunca-sera-usada");
    }

    /** Confere email e senha e abre uma sessão. Email ou senha errados dão a mesma resposta (401). */
    public LoginResponse login(LoginRequest request) {
        limiter.acquire(request.email());

        Optional<User> found = users.findByEmail(request.email());
        String hash = found.map(User::getPasswordHash).orElse(dummyHash);
        boolean passwordOk = matches(request.password(), hash);
        if (found.isEmpty() || !passwordOk) {
            throw new UnauthorizedException();
        }
        limiter.reset(request.email());

        Instant now = Instant.now();
        sessions.purgeExpired(now);

        String token = newToken();
        Instant expiresAt = now.plus(sessionTtl);
        sessions.save(new UserSession(found.get().getId(), sha256(token), now, expiresAt));
        return new LoginResponse(token, expiresAt, UserResponse.from(found.get()));
    }

    /** Devolve quem é o dono do token, ou vazio se o token não existe ou venceu. */
    public Optional<CurrentUser> authenticate(String token) {
        Optional<UserSession> found = sessions.findByTokenHash(sha256(token));
        if (found.isEmpty()) {
            return Optional.empty();
        }
        UserSession session = found.get();
        if (session.isExpired(Instant.now())) {
            sessions.deleteById(session.getId());
            return Optional.empty();
        }
        return Optional.of(new CurrentUser(session.getUserId(), session.getId()));
    }

    @Transactional(readOnly = true)
    public UserResponse me(CurrentUser current) {
        return UserResponse.from(users.findById(current.userId()).orElseThrow(this::invalidSession));
    }

    public void logout(CurrentUser current) {
        sessions.deleteById(current.sessionId());
    }

    /** Troca a senha e encerra as outras sessões do usuário (a atual continua). */
    @Transactional
    public void changePassword(CurrentUser current, ChangePasswordRequest request) {
        User user = users.findById(current.userId()).orElseThrow(this::invalidSession);

        limiter.acquire(user.getEmail());
        if (!matches(request.currentPassword(), user.getPasswordHash())) {
            throw new InvalidRequestException("A senha atual está incorreta.");
        }
        limiter.reset(user.getEmail());

        if (matches(request.newPassword(), user.getPasswordHash())) {
            throw new InvalidRequestException("A nova senha precisa ser diferente da atual.");
        }
        user.changePasswordHash(passwordEncoder.encode(request.newPassword()));
        users.save(user);
        sessions.revokeOthers(user.getId(), current.sessionId());
    }

    /** Enquanto não existe nenhum usuário, o cadastro do primeiro é liberado (veja o AuthInterceptor). */
    @Transactional(readOnly = true)
    public boolean hasNoUsers() {
        return users.count() == 0;
    }

    private boolean matches(String rawPassword, String hash) {
        if (rawPassword.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            return false;
        }
        return passwordEncoder.matches(rawPassword, hash);
    }

    private UnauthorizedException invalidSession() {
        return new UnauthorizedException("Sessão inválida ou expirada. Entre novamente.");
    }

    /** 256 bits aleatórios, em texto seguro para cabeçalhos e cookies. */
    private static String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
