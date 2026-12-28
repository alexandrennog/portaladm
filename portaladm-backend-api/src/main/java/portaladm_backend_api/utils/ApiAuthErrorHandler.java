package portaladm_backend_api.utils;

import java.io.IOException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Respostas 401 e 403 geradas pelo Spring Security, no mesmo formato (ProblemDetail) do ApiExceptionHandler.
 * O filtro de segurança roda antes do Spring MVC, então o @RestControllerAdvice não alcança estes erros.
 * Os textos são fixos (sem dados do pedido), por isso o JSON é montado direto, sem escapar nada.
 */
public class ApiAuthErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    /** 401: sem token, token inválido ou sessão vencida. */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception)
            throws IOException {
        response.setHeader("WWW-Authenticate", "Bearer");
        write(response, HttpServletResponse.SC_UNAUTHORIZED, "Não autenticado", "Sessão inválida ou expirada. Entre novamente.");
    }

    /** 403: logado, mas sem permissão. */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException exception)
            throws IOException {
        write(response, HttpServletResponse.SC_FORBIDDEN, "Acesso negado", "Você não tem permissão para esta ação.");
    }

    private static void write(HttpServletResponse response, int status, String title, String detail) throws IOException {
        response.setStatus(status);
        response.setContentType("application/problem+json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"detail\":\"" + detail + "\",\"status\":" + status + ",\"title\":\"" + title + "\"}");
    }
}
