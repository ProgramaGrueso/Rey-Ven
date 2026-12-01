package pe.reyven.controller.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.reyven.service.NegocioException;

import java.util.Map;

/** Traduce las reglas de negocio violadas a HTTP 422 con un mensaje legible. */
@RestControllerAdvice(basePackages = "pe.reyven.controller.api")
public class ApiErrores {
    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<Map<String, String>> negocio(NegocioException e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Map.of("error", e.getMessage()));
    }
}
