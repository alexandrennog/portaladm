package portaladm_backend_api.utils;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import portaladm_backend_api.Service.AuthService;
import portaladm_backend_api.exception.UnauthorizedException;

/**
 * Exige "Authorization: Bearer &lt;token&gt;" válido em toda rota de /api (o login fica de fora, veja WebConfig).
 * Quem passa recebe o {@link CurrentUser} como atributo do pedido. A única exceção é o cadastro do
 * primeiro usuário, liberado só enquanto a tabela de usuários está vazia.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String CURRENT_USER = "portaladm.currentUser";
    private static final String BEARER = "bearer ";
    private static final int MAX_TOKEN_LENGTH = 200;

    private final AuthService auth;

    public AuthInterceptor(AuthService auth) {
        this.auth = auth;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equals(request.getMethod()) || isFirstUserSignup(request)) {
            return true;
        }

        CurrentUser current = readToken(request).flatMap(auth::authenticate).orElse(null);
        if (current == null) {
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
            throw new UnauthorizedException("Sessão inválida ou expirada. Entre novamente.");
        }
        request.setAttribute(CURRENT_USER, current);
        return true;
    }

    private boolean isFirstUserSignup(HttpServletRequest request) {
        return "POST".equals(request.getMethod())
                && "/api/v1/user".equals(request.getRequestURI())
                && auth.hasNoUsers();
    }

    private static java.util.Optional<String> readToken(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || header.length() <= BEARER.length() || !header.regionMatches(true, 0, BEARER, 0, BEARER.length())) {
            return java.util.Optional.empty();
        }
        String token = header.substring(BEARER.length()).strip();
        return token.isEmpty() || token.length() > MAX_TOKEN_LENGTH ? java.util.Optional.empty() : java.util.Optional.of(token);
    }
}
