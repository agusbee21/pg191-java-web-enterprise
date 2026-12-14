package com.familymart.controller;

import com.familymart.entity.Produk;
import com.familymart.exception.ServiceException;
import com.familymart.model.ResponseWrapper;
import com.familymart.service.ProdukService;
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
class ProdukControllerTest {

    @Mock
    private ProdukService produkService;

    @InjectMocks
    private ProdukController produkController;

    private Produk contohProduk() {
        Produk produk = new Produk();
        produk.setId(1L);
        produk.setNama("Teh Botol");
        produk.setKategori("Minuman");
        produk.setHarga(5000.0);
        produk.setStok(100);
        return produk;
    }

    @Test
    void testGetAll() {
        // Arrange
        when(produkService.getAll()).thenReturn(List.of(contohProduk()));

        // Act
        ResponseEntity<ResponseWrapper<List<Produk>>> response = produkController.getAll();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("200", response.getBody().getStatus().getResponseCode());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Teh Botol", response.getBody().getData().get(0).getNama());
    }

    @Test
    void testAdd() {
        // Arrange
        Produk produk = contohProduk();
        when(produkService.add(any(Produk.class))).thenReturn(produk);

        // Act
        ResponseEntity<ResponseWrapper<Produk>> response = produkController.add(produk);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("200", response.getBody().getStatus().getResponseCode());
        assertEquals("Teh Botol", response.getBody().getData().getNama());
    }

    @Test
    void testGetByIdTidakDitemukan() {
        // Arrange
        when(produkService.getById(99L))
                .thenThrow(new ServiceException("Produk dengan id 99 tidak ditemukan"));

        // Act & Assert
        ServiceException exception = assertThrows(ServiceException.class,
                () -> produkController.getById(99L));
        assertEquals("Produk dengan id 99 tidak ditemukan", exception.getMessage());
    }
}
