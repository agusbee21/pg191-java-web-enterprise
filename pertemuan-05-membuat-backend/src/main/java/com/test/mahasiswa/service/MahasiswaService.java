package com.test.mahasiswa.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.test.mahasiswa.entity.Mahasiswa;
import com.test.mahasiswa.exception.ServiceException;
import com.test.mahasiswa.repository.MahasiswaRepository;

@Service
public class MahasiswaService {

    private final MahasiswaRepository mahasiswaRepository;

    public MahasiswaService(MahasiswaRepository mahasiswaRepository) {
        this.mahasiswaRepository = mahasiswaRepository;
    }

    public List<Mahasiswa> getAllMahasiswa() throws ServiceException {
        try {
            return mahasiswaRepository.findAll();
        } catch (Exception e) {
            throw new ServiceException("Gagal mengambil data mahasiswa");
        }
    }

    public Mahasiswa saveMahasiswa(Mahasiswa mahasiswa) throws ServiceException {
        validate(mahasiswa);
        if (mahasiswaRepository.existsById(mahasiswa.getNim())) {
            throw new ServiceException("NIM " + mahasiswa.getNim() + " sudah terdaftar");
        }
        try {
            return mahasiswaRepository.save(mahasiswa);
        } catch (Exception e) {
            throw new ServiceException("Gagal menyimpan data mahasiswa");
        }
    }

    public Mahasiswa getMahasiswaByNim(String nim) throws ServiceException {
        return mahasiswaRepository.findByNim(nim)
                .orElseThrow(() -> new ServiceException("Mahasiswa dengan NIM " + nim + " tidak ditemukan"));
    }

    private void validate(Mahasiswa mahasiswa) throws ServiceException {
        if (mahasiswa.getNim() == null || mahasiswa.getNim().isBlank()) {
            throw new ServiceException("NIM wajib diisi");
        }
        if (mahasiswa.getNama() == null || mahasiswa.getNama().isBlank()) {
            throw new ServiceException("Nama wajib diisi");
        }
        if (mahasiswa.getJurusan() == null || mahasiswa.getJurusan().isBlank()) {
            throw new ServiceException("Jurusan wajib diisi");
        }
        if (mahasiswa.getJenisKelamin() == null || mahasiswa.getJenisKelamin().isBlank()) {
            throw new ServiceException("Jenis kelamin wajib diisi");
        }
        if (mahasiswa.getAlamat() == null || mahasiswa.getAlamat().isBlank()) {
            throw new ServiceException("Alamat wajib diisi");
        }
    }
}
