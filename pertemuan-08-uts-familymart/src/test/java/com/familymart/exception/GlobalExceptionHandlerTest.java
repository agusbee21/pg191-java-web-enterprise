package com.familymart.exception;

import com.familymart.model.ResponseWrapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void testServiceExceptionDipetakanMenjadiBadRequest() {
        // Arrange
        ServiceException exception = new ServiceException("Produk dengan id 99 tidak ditemukan");

        // Act
        ResponseEntity<ResponseWrapper<Object>> response = handler.handleServiceException(exception);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("400", response.getBody().getStatus().getResponseCode());
        assertEquals("Produk dengan id 99 tidak ditemukan", response.getBody().getStatus().getResponseMessage());
        assertNull(response.getBody().getData());
    }
}
