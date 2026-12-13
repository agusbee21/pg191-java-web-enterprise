package com.test.krs.master.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.test.krs.exception.ServiceException;
import com.test.krs.master.entity.Mahasiswa;
import com.test.krs.master.repository.MahasiswaRepository;

@Service
public class MahasiswaService {

    private final MahasiswaRepository mahasiswaRepository;

    public MahasiswaService(MahasiswaRepository mahasiswaRepository) {
        this.mahasiswaRepository = mahasiswaRepository;
    }

    public List<Mahasiswa> getAllMahasiswa() {
        return mahasiswaRepository.findAll();
    }

    public Mahasiswa getMahasiswaByNim(String nim) throws ServiceException {
        return mahasiswaRepository.findById(nim)
                .orElseThrow(() -> new ServiceException("Mahasiswa dengan NIM " + nim + " tidak ditemukan"));
    }

    public Mahasiswa saveMahasiswa(Mahasiswa mahasiswa) throws ServiceException {
        if (mahasiswa.getNim() == null || mahasiswa.getNim().isBlank()) {
            throw new ServiceException("NIM wajib diisi");
        }
        validateEditableFields(mahasiswa);
        if (mahasiswaRepository.existsById(mahasiswa.getNim().trim())) {
            throw new ServiceException("NIM " + mahasiswa.getNim() + " sudah terdaftar");
        }
        mahasiswa.setNim(mahasiswa.getNim().trim());
        return mahasiswaRepository.save(mahasiswa);
    }

    public Mahasiswa updateMahasiswa(String nim, Mahasiswa mahasiswa) throws ServiceException {
        Mahasiswa existing = mahasiswaRepository.findById(nim)
                .orElseThrow(() -> new ServiceException("Mahasiswa dengan NIM " + nim + " tidak ditemukan"));
        validateEditableFields(mahasiswa);
        existing.setNama(mahasiswa.getNama().trim());
        existing.setAlamat(mahasiswa.getAlamat().trim());
        existing.setJurusan(mahasiswa.getJurusan().trim());
        existing.setJenisKelamin(mahasiswa.getJenisKelamin().trim());
        return mahasiswaRepository.save(existing);
    }

    public void deleteMahasiswa(String nim) throws ServiceException {
        if (!mahasiswaRepository.existsById(nim)) {
            throw new ServiceException("Mahasiswa dengan NIM " + nim + " tidak ditemukan");
        }
        mahasiswaRepository.deleteById(nim);
    }

    private void validateEditableFields(Mahasiswa mahasiswa) throws ServiceException {
        if (mahasiswa.getNama() == null || mahasiswa.getNama().isBlank()) {
            throw new ServiceException("Nama wajib diisi");
        }
        if (mahasiswa.getAlamat() == null || mahasiswa.getAlamat().isBlank()) {
            throw new ServiceException("Alamat wajib diisi");
        }
        if (mahasiswa.getJurusan() == null || mahasiswa.getJurusan().isBlank()) {
            throw new ServiceException("Jurusan wajib diisi");
        }
        if (mahasiswa.getJenisKelamin() == null || mahasiswa.getJenisKelamin().isBlank()) {
            throw new ServiceException("Jenis kelamin wajib diisi");
        }
    }
}
