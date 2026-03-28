/** ================================================================
 * AUTHOR  : Dikshya Runuwal
 * CLASS   : GlobalExceptionHandler (operator-service)
 * DESCRIPTION:
 *   Global exception handler for the Operator Service.
 *   Catches RuntimeException thrown anywhere in the service
 *   and returns a structured JSON error response with HTTP 404.
 * ================================================================ */
package com.capg.RechargeHub.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
}
