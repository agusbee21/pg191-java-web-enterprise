package com.familymart.controller;

import com.familymart.entity.Karyawan;
import com.familymart.exception.ServiceException;
import com.familymart.model.ResponseWrapper;
import com.familymart.service.KaryawanService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KaryawanControllerTest {

    @Mock
    private KaryawanService karyawanService;

    @InjectMocks
    private KaryawanController karyawanController;

    private Karyawan contohKaryawan() {
        Karyawan karyawan = new Karyawan();
        karyawan.setId(1L);
        karyawan.setNama("Siti");
        karyawan.setJabatan("Kasir");
        karyawan.setNoHp("08987654321");
        karyawan.setGaji(4500000.0);
        return karyawan;
    }

    @Test
    void testGetAll() {
        // Arrange
        when(karyawanService.getAll()).thenReturn(List.of(contohKaryawan()));

        // Act
        ResponseEntity<ResponseWrapper<List<Karyawan>>> response = karyawanController.getAll();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("200", response.getBody().getStatus().getResponseCode());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Siti", response.getBody().getData().get(0).getNama());
    }

    @Test
    void testAdd() {
        // Arrange
        Karyawan karyawan = contohKaryawan();
        when(karyawanService.add(any(Karyawan.class))).thenReturn(karyawan);

        // Act
        ResponseEntity<ResponseWrapper<Karyawan>> response = karyawanController.add(karyawan);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("200", response.getBody().getStatus().getResponseCode());
        assertEquals("Siti", response.getBody().getData().getNama());
    }

    @Test
    void testGetByIdTidakDitemukan() {
        // Arrange
        when(karyawanService.getById(99L))
                .thenThrow(new ServiceException("Karyawan dengan id 99 tidak ditemukan"));

        // Act & Assert
        ServiceException exception = assertThrows(ServiceException.class,
                () -> karyawanController.getById(99L));
        assertEquals("Karyawan dengan id 99 tidak ditemukan", exception.getMessage());
    }
}
