package com.familymart.service;

import com.familymart.entity.Pelanggan;
import com.familymart.exception.ServiceException;
import com.familymart.repository.PelangganRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PelangganService {

    @Autowired
    private PelangganRepository pelangganRepository;

    public List<Pelanggan> getAll() {
        return pelangganRepository.findAll();
    }

    public Pelanggan add(Pelanggan pelanggan) {
        validate(pelanggan);
        pelanggan.setId(null);
        return pelangganRepository.save(pelanggan);
    }

    public Pelanggan getById(Long id) {
        return pelangganRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Pelanggan dengan id " + id + " tidak ditemukan"));
    }

    public Pelanggan update(Long id, Pelanggan pelanggan) {
        Pelanggan existing = getById(id);
        validate(pelanggan);
        existing.setNama(pelanggan.getNama());
        existing.setNoHp(pelanggan.getNoHp());
        existing.setAlamat(pelanggan.getAlamat());
        existing.setEmail(pelanggan.getEmail());
        existing.setTanggalDaftar(pelanggan.getTanggalDaftar());
        return pelangganRepository.save(existing);
    }

    public void deleteById(Long id) {
        Pelanggan existing = getById(id);
        pelangganRepository.delete(existing);
    }

    private void validate(Pelanggan pelanggan) {
        if (pelanggan.getNama() == null || pelanggan.getNama().trim().isEmpty()) {
            throw new ServiceException("Nama pelanggan tidak boleh kosong");
        }
        if (pelanggan.getNoHp() == null || pelanggan.getNoHp().trim().isEmpty()) {
            throw new ServiceException("No HP pelanggan tidak boleh kosong");
        }
    }
}
