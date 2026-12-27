package br.dev.pedidos.resource;

import br.dev.pedidos.service.NotFound;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;

@RestControllerAdvice
public class ApiErrors {
    record StandardError(Instant timestamp, int status, String error, String message, String path) {}

    @ExceptionHandler({NotFound.class, DataIntegrityViolationException.class, MethodArgumentNotValidException.class,
        HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<StandardError> handle(Exception ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String message = "Confira o ID e os campos enviados.";
        if (ex instanceof NotFound) {
            status = HttpStatus.NOT_FOUND;
            message = ex.getMessage();
        } else if (ex instanceof DataIntegrityViolationException) {
            status = HttpStatus.CONFLICT;
            message = request.getMethod().equals("DELETE")
                ? "Cliente com pedidos vinculados." : "Verifique se o e-mail já está cadastrado.";
        } else if (ex instanceof MethodArgumentNotValidException invalid) {
            message = "Campos inválidos: " + invalid.getBindingResult().getFieldErrors()
                .stream().map(e -> e.getField()).distinct().toList();
        }
        return ResponseEntity.status(status).body(new StandardError(Instant.now(), status.value(),
            status.getReasonPhrase(), message, request.getRequestURI()));
    }
}
