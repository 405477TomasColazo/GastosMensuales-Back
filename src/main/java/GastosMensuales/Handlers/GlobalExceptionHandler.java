package GastosMensuales.Handlers;

import GastosMensuales.Dtos.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.io.PrintWriter;
import java.io.StringWriter;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception e) {
        log.error("Unhandled exception occurred", e);
        
        String stackTrace = getStackTrace(e);
        String location = e.getStackTrace().length > 0 ? 
            e.getStackTrace()[0].toString() : "Unknown location";
        
        ErrorResponse errorResponse = new ErrorResponse(
            "INTERNAL_ERROR",
            e.getClass().getSimpleName(),
            e.getMessage() != null ? e.getMessage() : "No message provided",
            location
        );
        
        log.error("Error response: {}", errorResponse);
        
        return ResponseEntity.status(500).body(errorResponse);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("Illegal argument provided: {}", e.getMessage());
        
        ErrorResponse errorResponse = new ErrorResponse(
            "BAD_REQUEST",
            "IllegalArgumentException",
            e.getMessage()
        );
        
        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleDataAccessException(DataAccessException e) {
        log.error("Database access error occurred", e);
        
        String location = e.getStackTrace().length > 0 ? 
            e.getStackTrace()[0].toString() : "Database layer";
        
        ErrorResponse errorResponse = new ErrorResponse(
            "DATABASE_ERROR",
            e.getClass().getSimpleName(),
            "Database operation failed: " + (e.getMessage() != null ? e.getMessage() : "Unknown database error"),
            location
        );
        
        return ResponseEntity.status(500).body(errorResponse);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException e) {
        log.error("Runtime exception occurred", e);
        
        String location = e.getStackTrace().length > 0 ? 
            e.getStackTrace()[0].toString() : "Runtime";
        
        ErrorResponse errorResponse = new ErrorResponse(
            "RUNTIME_ERROR",
            e.getClass().getSimpleName(),
            e.getMessage() != null ? e.getMessage() : "Runtime error occurred",
            location
        );
        
        return ResponseEntity.status(500).body(errorResponse);
    }

    private String getStackTrace(Exception e) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        e.printStackTrace(pw);
        return sw.toString();
    }
}