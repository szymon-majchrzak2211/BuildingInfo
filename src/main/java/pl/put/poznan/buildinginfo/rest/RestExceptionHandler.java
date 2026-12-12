package pl.put.poznan.buildinginfo.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.put.poznan.buildinginfo.json.InvalidBuildingException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Zamienia wyjątki na odpowiedzi z kodem HTTP i ciałem JSON:
 * <pre>{ "status": 400, "error": "Bad Request", "message": "floors[0].rooms[0].area: pole wymagane" }</pre>
 * <ul>
 *     <li>400 – ciało żądania nie jest poprawnym JSON-em albo nie opisuje poprawnego budynku;</li>
 *     <li>404 – nieznane {@code locationId};</li>
 *     <li>501 – funkcja nie jest jeszcze zaimplementowana w modelu (zaślepka {@code TODO}).</li>
 * </ul>
 */
@RestControllerAdvice
public class RestExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(RestExceptionHandler.class);

    /** Niepoprawny składniowo JSON lub zły typ pola (np. tekst zamiast liczby). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> unreadable(HttpMessageNotReadableException e) {
        return error(HttpStatus.BAD_REQUEST, "Niepoprawny JSON w ciele żądania");
    }

    /** JSON poprawny składniowo, ale dane budynku są niepoprawne. */
    @ExceptionHandler(InvalidBuildingException.class)
    public ResponseEntity<Map<String, Object>> invalidBuilding(InvalidBuildingException e) {
        return error(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /** Nieznane {@code locationId}. */
    @ExceptionHandler(LocationNotFoundException.class)
    public ResponseEntity<Map<String, Object>> notFound(LocationNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /** Funkcja modelu to jeszcze zaślepka. */
    @ExceptionHandler(UnsupportedOperationException.class)
    public ResponseEntity<Map<String, Object>> notImplemented(UnsupportedOperationException e) {
        return error(HttpStatus.NOT_IMPLEMENTED, e.getMessage());
    }

    private static ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        logger.info("Error response {}: {}", status.value(), message);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
