package portaladm_backend_api.utils;

import java.io.IOException;
import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import portaladm_backend_api.Service.AuthService;

/**
 * Lê "Authorization: Bearer &lt;token&gt;" e, se o token vale, diz ao Spring Security quem é o usuário.
 * Não recusa ninguém: token ausente ou inválido só deixa o pedido anônimo, e quem responde 401
 * é o SecurityConfig (rotas que exigem login). Por isso NÃO é um bean: criado em SecurityConfig,
 * senão o Spring Boot o registraria também fora da cadeia do Spring Security.
 */
public class BearerTokenFilter extends OncePerRequestFilter {

    private static final String BEARER = "bearer ";
    private static final int MAX_TOKEN_LENGTH = 200;
    /** Hoje todo usuário é administrador. O papel já existe para regras futuras (hasRole("ADMIN")). */
    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    private final AuthService auth;

    public BearerTokenFilter(AuthService auth) {
        this.auth = auth;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        readToken(request).flatMap(auth::authenticate).ifPresent(BearerTokenFilter::signIn);
        chain.doFilter(request, response);
    }

    private static void signIn(CurrentUser user) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                user, null, AuthorityUtils.createAuthorityList(ROLE_ADMIN)));
        SecurityContextHolder.setContext(context);
    }

    private static Optional<String> readToken(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || header.length() <= BEARER.length() || !header.regionMatches(true, 0, BEARER, 0, BEARER.length())) {
            return Optional.empty();
        }
        String token = header.substring(BEARER.length()).strip();
        return token.isEmpty() || token.length() > MAX_TOKEN_LENGTH ? Optional.empty() : Optional.of(token);
    }
}
