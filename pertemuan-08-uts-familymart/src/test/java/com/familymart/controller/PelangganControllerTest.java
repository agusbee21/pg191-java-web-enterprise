package com.familymart.controller;

import com.familymart.entity.Pelanggan;
import com.familymart.exception.ServiceException;
import com.familymart.model.ResponseWrapper;
import com.familymart.service.PelangganService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PelangganControllerTest {

    @Mock
    private PelangganService pelangganService;

    @InjectMocks
    private PelangganController pelangganController;

    private Pelanggan contohPelanggan() {
        Pelanggan pelanggan = new Pelanggan();
        pelanggan.setId(1L);
        pelanggan.setNama("Budi");
        pelanggan.setNoHp("08123456789");
        pelanggan.setAlamat("Jakarta");
        pelanggan.setTanggalDaftar(LocalDate.of(2026, 11, 28));
        return pelanggan;
    }

    @Test
    void testGetAll() {
        // Arrange
        when(pelangganService.getAll()).thenReturn(List.of(contohPelanggan()));

        // Act
        ResponseEntity<ResponseWrapper<List<Pelanggan>>> response = pelangganController.getAll();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("200", response.getBody().getStatus().getResponseCode());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Budi", response.getBody().getData().get(0).getNama());
    }

    @Test
    void testAdd() {
        // Arrange
        Pelanggan pelanggan = contohPelanggan();
        when(pelangganService.add(any(Pelanggan.class))).thenReturn(pelanggan);

        // Act
        ResponseEntity<ResponseWrapper<Pelanggan>> response = pelangganController.add(pelanggan);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("200", response.getBody().getStatus().getResponseCode());
        assertEquals("Budi", response.getBody().getData().getNama());
    }

    @Test
    void testGetByIdTidakDitemukan() {
        // Arrange
        when(pelangganService.getById(99L))
                .thenThrow(new ServiceException("Pelanggan dengan id 99 tidak ditemukan"));

        // Act & Assert
        ServiceException exception = assertThrows(ServiceException.class,
                () -> pelangganController.getById(99L));
        assertEquals("Pelanggan dengan id 99 tidak ditemukan", exception.getMessage());
    }
}
