package com.planchella.shared.exception;

import com.planchella.shared.dto.MessageResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void mapsExceptionsToExpectedStatuses() {
        ResponseEntity<MessageResponse> notFound = handler.handleApiException(
                new ApiException(HttpStatus.NOT_FOUND, "missing"));
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
        assertEquals("missing", notFound.getBody().message());

        assertEquals(HttpStatus.BAD_REQUEST, handler.handleIllegalArgument(new IllegalArgumentException("bad")).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, handler.handleIllegalState(new IllegalStateException("denied")).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, handler.handleNotFound(new IOException("gone")).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, handler.handleAuth(new BadCredentialsException("nope")).getStatusCode());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, handler.handleGeneric(new RuntimeException("boom")).getStatusCode());
    }
}
