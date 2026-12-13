package com.test.krs.master.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.test.krs.exception.ServiceException;
import com.test.krs.master.entity.Dosen;
import com.test.krs.master.repository.DosenRepository;

@Service
public class DosenService {

    private final DosenRepository dosenRepository;

    public DosenService(DosenRepository dosenRepository) {
        this.dosenRepository = dosenRepository;
    }

    public List<Dosen> getAllDosen() {
        return dosenRepository.findAll();
    }

    public Dosen getDosenByNip(String nip) throws ServiceException {
        return dosenRepository.findById(nip)
                .orElseThrow(() -> new ServiceException("Dosen dengan NIP " + nip + " tidak ditemukan"));
    }

    public Dosen saveDosen(Dosen dosen) throws ServiceException {
        if (dosen.getNip() == null || dosen.getNip().isBlank()) {
            throw new ServiceException("NIP dosen wajib diisi");
        }
        if (dosen.getNama() == null || dosen.getNama().isBlank()) {
            throw new ServiceException("Nama dosen wajib diisi");
        }
        String nip = dosen.getNip().trim();
        if (dosenRepository.existsById(nip)) {
            throw new ServiceException("Dosen dengan NIP " + nip + " sudah terdaftar");
        }
        dosen.setNip(nip);
        dosen.setNama(dosen.getNama().trim());
        return dosenRepository.save(dosen);
    }

    public Dosen updateDosen(String nip, Dosen dosen) throws ServiceException {
        Dosen existing = dosenRepository.findById(nip)
                .orElseThrow(() -> new ServiceException("Dosen dengan NIP " + nip + " tidak ditemukan"));
        if (dosen.getNama() == null || dosen.getNama().isBlank()) {
            throw new ServiceException("Nama dosen wajib diisi");
        }
        existing.setNama(dosen.getNama().trim());
        return dosenRepository.save(existing);
    }

    public void deleteDosen(String nip) throws ServiceException {
        if (!dosenRepository.existsById(nip)) {
            throw new ServiceException("Dosen dengan NIP " + nip + " tidak ditemukan");
        }
        dosenRepository.deleteById(nip);
    }
}
