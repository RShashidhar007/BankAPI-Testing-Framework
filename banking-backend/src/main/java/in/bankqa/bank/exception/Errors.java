package in.bankqa.bank.exception;

import in.bankqa.bank.dto.Api.Problem;

import org.slf4j.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class Errors {
    private static final Logger log = LoggerFactory.getLogger(Errors.class);

    @ExceptionHandler(BankError.class)
    public ResponseEntity<Problem> handle(BankError e) {
        return ResponseEntity.status(e.status).body(new Problem(e.status, e.code, e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Problem> fields(MethodArgumentNotValidException e) {
        String field = e.getBindingResult().getFieldErrors().getFirst().getField();
        return handle(BankError.invalid("Check field " + field));
    }

    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class
    })
    ResponseEntity<Problem> unreadable() {
        return handle(BankError.invalid("Invalid request format"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Problem> duplicate() {
        return handle(BankError.conflict("Duplicate or inconsistent record"));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Problem> unexpected(Exception e) {
        if (e instanceof ErrorResponse r)
            return handle(
                    new BankError(
                            r.getStatusCode().value(),
                            "REQUEST_ERROR",
                            "Check request path, method and headers"));
        log.error("Request failed with {}", e.getClass().getSimpleName());
        return handle(new BankError(500, "INTERNAL", "Operation failed"));
    }
}
