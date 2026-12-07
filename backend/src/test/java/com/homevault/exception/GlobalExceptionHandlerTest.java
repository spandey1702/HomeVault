package com.homevault.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void notFound_returns404WithMessage() {
        ResponseEntity<Map<String, String>> res = handler.handleNotFound(new NotFoundException("Item not found"));

        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
        assertEquals("Item not found", res.getBody().get("error"));
    }

    @Test
    void forbidden_returns403() {
        ResponseEntity<Map<String, String>> res = handler.handleForbidden(new ForbiddenException("Not yours"));

        assertEquals(HttpStatus.FORBIDDEN, res.getStatusCode());
    }

    @Test
    void badRequest_returns400() {
        ResponseEntity<Map<String, String>> res = handler.handleBadRequest(new BadRequestException("Email already registered"));

        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
    }

    @Test
    void unexpectedError_hidesInternalMessage() {
        ResponseEntity<Map<String, String>> res = handler.handleUnexpected(new IllegalStateException("db password wrong"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
        assertEquals("Something went wrong", res.getBody().get("error"));
    }
}
