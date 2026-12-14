package com.familymart.service;

import com.familymart.entity.Karyawan;
import com.familymart.exception.ServiceException;
import com.familymart.repository.KaryawanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KaryawanService {

    @Autowired
    private KaryawanRepository karyawanRepository;

    public List<Karyawan> getAll() {
        return karyawanRepository.findAll();
    }

    public Karyawan add(Karyawan karyawan) {
        validate(karyawan);
        karyawan.setId(null);
        return karyawanRepository.save(karyawan);
    }

    public Karyawan getById(Long id) {
        return karyawanRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Karyawan dengan id " + id + " tidak ditemukan"));
    }

    public Karyawan update(Long id, Karyawan karyawan) {
        Karyawan existing = getById(id);
        validate(karyawan);
        existing.setNama(karyawan.getNama());
        existing.setJabatan(karyawan.getJabatan());
        existing.setNoHp(karyawan.getNoHp());
        existing.setGaji(karyawan.getGaji());
        existing.setTanggalMasuk(karyawan.getTanggalMasuk());
        return karyawanRepository.save(existing);
    }

    public void deleteById(Long id) {
        Karyawan existing = getById(id);
        karyawanRepository.delete(existing);
    }

    private void validate(Karyawan karyawan) {
        if (karyawan.getNama() == null || karyawan.getNama().trim().isEmpty()) {
            throw new ServiceException("Nama karyawan tidak boleh kosong");
        }
        if (karyawan.getNoHp() == null || karyawan.getNoHp().trim().isEmpty()) {
            throw new ServiceException("No HP karyawan tidak boleh kosong");
        }
        if (karyawan.getGaji() == null || karyawan.getGaji() <= 0) {
            throw new ServiceException("Gaji karyawan harus lebih dari 0");
        }
    }
}
