package portaladm_backend_api.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.TypeMismatchException;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import portaladm_backend_api.exception.ApiException;
import portaladm_backend_api.exception.EmailAlreadyInUseException;
import portaladm_backend_api.exception.ForbiddenException;
import portaladm_backend_api.exception.InvalidRequestException;
import portaladm_backend_api.exception.ResourceNotFoundException;
import portaladm_backend_api.exception.TooManyAttemptsException;
import portaladm_backend_api.exception.UnauthorizedException;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    private void check(ApiException error, HttpStatus status, String title) {
        ProblemDetail problem = handler.handleApiException(error);

        assertEquals(status.value(), problem.getStatus());
        assertEquals(title, problem.getTitle());
        assertEquals(error.getMessage(), problem.getDetail());
    }

    @Test
    @DisplayName("cada exceção da API vira o status e o título certos")
    void apiExceptionsMapToStatus() {
        check(new InvalidRequestException("x"), HttpStatus.BAD_REQUEST, "Pedido inválido");
        check(new UnauthorizedException(), HttpStatus.UNAUTHORIZED, "Não autenticado");
        check(new ForbiddenException(), HttpStatus.FORBIDDEN, "Acesso negado");
        check(new ResourceNotFoundException("Usuário", 7), HttpStatus.NOT_FOUND, "Não encontrado");
        check(new EmailAlreadyInUseException("a@x.com"), HttpStatus.CONFLICT, "Email já cadastrado");
        check(new TooManyAttemptsException(15), HttpStatus.TOO_MANY_REQUESTS, "Muitas tentativas");
    }

    @Test
    @DisplayName("mensagens das exceções")
    void messages() {
        assertEquals("Email ou senha inválidos.", new UnauthorizedException().getMessage());
        assertEquals("Outra.", new UnauthorizedException("Outra.").getMessage());
        assertEquals("Você não tem permissão para esta ação.", new ForbiddenException().getMessage());
        assertEquals("Só um.", new ForbiddenException("Só um.").getMessage());
        assertEquals("Usuário não encontrado: 7.", new ResourceNotFoundException("Usuário", 7).getMessage());
        assertTrue(new EmailAlreadyInUseException("a@x.com").getMessage().contains("a@x.com"));
        assertTrue(new TooManyAttemptsException(15).getMessage().contains("15 minuto"));
    }

    @Test
    @DisplayName("erro inesperado vira 500 genérico, sem vazar a causa")
    void unexpectedErrorDoesNotLeak() {
        ProblemDetail problem = handler.handleUnexpected(new IllegalStateException("senha do banco = 123"));

        assertEquals(500, problem.getStatus());
        assertEquals("Erro interno", problem.getTitle());
        assertFalse(problem.getDetail().contains("senha do banco"));
    }

    @Test
    @DisplayName("tipo errado na URL vira 400 com mensagem em português")
    void typeMismatch() {
        ResponseEntity<Object> response = handler.handleTypeMismatch(
                new TypeMismatchException("abc", UUID.class), new HttpHeaders(), HttpStatus.BAD_REQUEST, null);

        ProblemDetail problem = (ProblemDetail) response.getBody();
        assertEquals(400, response.getStatusCode().value());
        assertEquals("Pedido inválido", problem.getTitle());
        assertTrue(problem.getDetail().startsWith("Valor inválido para"));
    }

    static void sample(Object body) {
    }

    @Test
    @DisplayName("campos inválidos viram 400 com a lista errors (uma mensagem por campo)")
    @SuppressWarnings("unchecked")
    void validationErrors() throws Exception {
        BeanPropertyBindingResult binding = new BeanPropertyBindingResult(new Object(), "request");
        binding.addError(new FieldError("request", "email", "Informe um email válido."));
        binding.addError(new FieldError("request", "email", "outra mensagem do mesmo campo"));
        binding.addError(new FieldError("request", "name", "Informe o nome."));
        MethodParameter parameter = new MethodParameter(ApiExceptionHandlerTest.class.getDeclaredMethod("sample", Object.class), 0);

        ResponseEntity<Object> response = handler.handleMethodArgumentNotValid(
                new MethodArgumentNotValidException(parameter, binding), new HttpHeaders(), HttpStatus.BAD_REQUEST, null);

        ProblemDetail problem = (ProblemDetail) response.getBody();
        Map<String, String> errors = (Map<String, String>) problem.getProperties().get("errors");
        assertEquals(400, response.getStatusCode().value());
        assertEquals("Dados inválidos", problem.getTitle());
        assertEquals(2, errors.size());
        assertEquals("Informe um email válido.", errors.get("email"), "fica a primeira mensagem do campo");
        assertEquals("Informe o nome.", errors.get("name"));
    }
}
