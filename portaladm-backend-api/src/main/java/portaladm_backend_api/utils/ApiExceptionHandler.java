package portaladm_backend_api.utils;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import portaladm_backend_api.exception.ApiException;
import tools.jackson.core.JacksonException;

/** Respostas de erro no formato ProblemDetail (RFC 9457). */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /** Campos inválidos de um @Valid: devolve a lista "errors" com uma mensagem por campo. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Revise os campos informados.");
        problem.setTitle("Dados inválidos");
        problem.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(problem);
    }

    /** Valor de URL ou parâmetro no formato errado (ex.: id que não é UUID, page=abc). */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String field = ex.getPropertyName() == null ? "parâmetro" : "'" + ex.getPropertyName() + "'";
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Valor inválido para " + field + ".");
        problem.setTitle("Pedido inválido");
        return ResponseEntity.badRequest().body(problem);
    }

    /**
     * Corpo ausente, JSON quebrado ou valor que não existe (ex.: plano "Ouro"). Quando dá para saber o campo,
     * a resposta o aponta em "errors", no mesmo formato da validação.
     */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Pedido inválido");

        String field = failedField(ex);
        if (field == null) {
            problem.setDetail("O corpo do pedido está ausente ou mal formado.");
        } else {
            String message = "Valor inválido para '" + field + "'.";
            problem.setDetail(message);
            problem.setProperty("errors", Map.of(field, message));
        }
        return ResponseEntity.badRequest().body(problem);
    }

    /** Todas as exceções da API (pacote exception): usa o status e o título que cada uma define. */
    @ExceptionHandler(ApiException.class)
    public ProblemDetail handleApiException(ApiException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(ex.getStatus(), ex.getMessage());
        problem.setTitle(ex.getTitle());
        if (!ex.getFieldErrors().isEmpty()) {
            problem.setProperty("errors", ex.getFieldErrors());
        }
        return problem;
    }

    /** Nome do campo onde o Jackson tropeçou ("plan", "expiresAt"...), ou null se não der para saber. */
    private static String failedField(HttpMessageNotReadableException ex) {
        for (Throwable cause = ex.getCause(); cause != null; cause = cause.getCause()) {
            if (cause instanceof JacksonException jackson && !jackson.getPath().isEmpty()) {
                String name = jackson.getPath().get(jackson.getPath().size() - 1).getPropertyName();
                if (name != null && !name.isBlank()) {
                    return name;
                }
            }
            if (cause.getCause() == cause) {
                break;
            }
        }
        return null;
    }

    /** Qualquer erro inesperado: registra no log e responde 500 sem expor detalhes internos. */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Erro inesperado", ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Algo deu errado. Tente novamente em instantes.");
        problem.setTitle("Erro interno");
        return problem;
    }
}
