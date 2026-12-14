package com.familymart.service;

import com.familymart.entity.Produk;
import com.familymart.exception.ServiceException;
import com.familymart.repository.ProdukRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProdukService {

    @Autowired
    private ProdukRepository produkRepository;

    public List<Produk> getAll() {
        return produkRepository.findAll();
    }

    public Produk add(Produk produk) {
        validate(produk);
        produk.setId(null);
        return produkRepository.save(produk);
    }

    public Produk getById(Long id) {
        return produkRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Produk dengan id " + id + " tidak ditemukan"));
    }

    public Produk update(Long id, Produk produk) {
        Produk existing = getById(id);
        validate(produk);
        existing.setNama(produk.getNama());
        existing.setKategori(produk.getKategori());
        existing.setHarga(produk.getHarga());
        existing.setStok(produk.getStok());
        existing.setDeskripsi(produk.getDeskripsi());
        return produkRepository.save(existing);
    }

    public void deleteById(Long id) {
        Produk existing = getById(id);
        produkRepository.delete(existing);
    }

    private void validate(Produk produk) {
        if (produk.getNama() == null || produk.getNama().trim().isEmpty()) {
            throw new ServiceException("Nama produk tidak boleh kosong");
        }
        if (produk.getHarga() == null || produk.getHarga() <= 0) {
            throw new ServiceException("Harga produk harus lebih dari 0");
        }
        if (produk.getStok() == null || produk.getStok() < 0) {
            throw new ServiceException("Stok produk tidak boleh negatif");
        }
    }
}
