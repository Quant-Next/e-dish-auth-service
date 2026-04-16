package com.edish.auth_service.shared.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = new MockHttpServletRequest();
        request.setRequestURI("/test");
    }

    @Test
    void shouldReturn404OnResourceNotFoundException() {
        ResourceNotFoundException ex = new ResourceNotFoundException("User", UUID.randomUUID());
        ResponseEntity<Map<String, Object>> response = handler.handleNotFound(ex, request);
        assertThat(response.getStatusCode().value()).isEqualTo(404);
    }

    @Test
    void shouldReturn400OnBusinessException() {
        BusinessException ex = new BusinessException("TEST", "test error");
        ResponseEntity<Map<String, Object>> response = handler.handleBusiness(ex, request);
        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(ex.getCode()).isEqualTo("TEST");
    }

    @Test
    void shouldReturn500OnGenericException() {
        RuntimeException ex = new RuntimeException("unexpected");
        ResponseEntity<Map<String, Object>> response = handler.handleGeneric(ex, request);
        assertThat(response.getStatusCode().value()).isEqualTo(500);
    }
}