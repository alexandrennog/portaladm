package portaladm_backend_api.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;

import portaladm_backend_api.support.FakeHttp;

class ApiAuthErrorHandlerTest {

    private final ApiAuthErrorHandler handler = new ApiAuthErrorHandler();

    @Test
    @DisplayName("401: ProblemDetail em português e cabeçalho WWW-Authenticate")
    void unauthorized() throws Exception {
        FakeHttp http = new FakeHttp("GET", "/api/v1/user");

        handler.commence(http.request(), http.response(), new InsufficientAuthenticationException("detalhe interno"));

        assertEquals(401, http.responseStatus);
        assertEquals("application/problem+json", http.responseContentType);
        assertEquals("UTF-8", http.responseEncoding);
        assertEquals("Bearer", http.responseHeaders.get("WWW-Authenticate"));
        String body = http.responseBody.toString();
        assertTrue(body.contains("\"status\":401"), body);
        assertTrue(body.contains("\"title\":\"Não autenticado\""), body);
        assertTrue(body.contains("\"detail\":\"Sessão inválida ou expirada. Entre novamente.\""), body);
    }

    @Test
    @DisplayName("401 não vaza a mensagem interna da exceção")
    void unauthorizedDoesNotLeakInternalMessage() throws Exception {
        FakeHttp http = new FakeHttp("GET", "/x");

        handler.commence(http.request(), http.response(), new InsufficientAuthenticationException("detalhe interno"));

        assertTrue(!http.responseBody.toString().contains("detalhe interno"));
    }

    @Test
    @DisplayName("403: ProblemDetail e sem WWW-Authenticate")
    void forbidden() throws Exception {
        FakeHttp http = new FakeHttp("DELETE", "/api/v1/user/1");

        handler.handle(http.request(), http.response(), new AccessDeniedException("detalhe interno"));

        assertEquals(403, http.responseStatus);
        assertEquals("application/problem+json", http.responseContentType);
        assertNull(http.responseHeaders.get("WWW-Authenticate"));
        String body = http.responseBody.toString();
        assertTrue(body.contains("\"status\":403"), body);
        assertTrue(body.contains("\"title\":\"Acesso negado\""), body);
        assertTrue(!body.contains("detalhe interno"));
    }
}
