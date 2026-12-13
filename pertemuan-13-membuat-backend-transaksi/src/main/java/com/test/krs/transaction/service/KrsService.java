package com.test.krs.transaction.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.test.krs.exception.ServiceException;
import com.test.krs.master.entity.Mahasiswa;
import com.test.krs.master.entity.Matakuliah;
import com.test.krs.master.repository.MahasiswaRepository;
import com.test.krs.master.repository.MatakuliahRepository;
import com.test.krs.transaction.entity.Krs;
import com.test.krs.transaction.repository.KrsRepository;

@Service
public class KrsService {

    private final KrsRepository krsRepository;
    private final MahasiswaRepository mahasiswaRepository;
    private final MatakuliahRepository matakuliahRepository;

    public KrsService(
            KrsRepository krsRepository,
            MahasiswaRepository mahasiswaRepository,
            MatakuliahRepository matakuliahRepository) {
        this.krsRepository = krsRepository;
        this.mahasiswaRepository = mahasiswaRepository;
        this.matakuliahRepository = matakuliahRepository;
    }

    public List<Krs> getAllKrs() throws ServiceException {
        try {
            return krsRepository.findAll();
        } catch (Exception e) {
            throw new ServiceException("Gagal mengambil data KRS: " + e.getMessage());
        }
    }

    public Krs getKrsById(Long id) throws ServiceException {
        return krsRepository.findById(id)
                .orElseThrow(() -> new ServiceException("KRS with ID " + id + " not found"));
    }

    public Krs saveKrs(Krs krs) throws ServiceException {
        validateKrsInput(krs);

        String nim = krs.getMahasiswa().getNim().trim();
        String kodeMatkul = krs.getMatakuliah().getKodeMatkul().trim();

        Mahasiswa existingMahasiswa = mahasiswaRepository.findById(nim)
                .orElseThrow(() -> new ServiceException("Mahasiswa dengan NIM " + nim + " tidak ditemukan"));
        Matakuliah existingMatakuliah = matakuliahRepository.findById(kodeMatkul)
                .orElseThrow(() -> new ServiceException("Matakuliah dengan kode " + kodeMatkul + " tidak ditemukan"));

        krs.setId(null);
        krs.setMahasiswa(existingMahasiswa);
        krs.setMatakuliah(existingMatakuliah);
        krs.setTahunAkademik(krs.getTahunAkademik().trim());

        return krsRepository.save(krs);
    }

    public Krs updateKrs(Long id, Krs krs) throws ServiceException {
        Krs existingKrs = krsRepository.findById(id)
                .orElseThrow(() -> new ServiceException("KRS with ID " + id + " not found"));

        validateKrsInput(krs);

        String nim = krs.getMahasiswa().getNim().trim();
        String kodeMatkul = krs.getMatakuliah().getKodeMatkul().trim();

        Mahasiswa existingMahasiswa = mahasiswaRepository.findById(nim)
                .orElseThrow(() -> new ServiceException("Mahasiswa dengan NIM " + nim + " tidak ditemukan"));
        Matakuliah existingMatakuliah = matakuliahRepository.findById(kodeMatkul)
                .orElseThrow(() -> new ServiceException("Matakuliah dengan kode " + kodeMatkul + " tidak ditemukan"));

        existingKrs.setMahasiswa(existingMahasiswa);
        existingKrs.setMatakuliah(existingMatakuliah);
        existingKrs.setSemester(krs.getSemester());
        existingKrs.setTahunAkademik(krs.getTahunAkademik().trim());

        return krsRepository.save(existingKrs);
    }

    public void deleteKrsById(Long id) throws ServiceException {
        if (!krsRepository.existsById(id)) {
            throw new ServiceException("KRS with ID " + id + " not found");
        }
        krsRepository.deleteById(id);
    }

    private void validateKrsInput(Krs krs) throws ServiceException {
        if (krs == null) {
            throw new ServiceException("Data KRS tidak boleh kosong");
        }
        if (krs.getMahasiswa() == null || krs.getMahasiswa().getNim() == null
                || krs.getMahasiswa().getNim().isBlank()) {
            throw new ServiceException("NIM mahasiswa wajib diisi");
        }
        if (krs.getMatakuliah() == null || krs.getMatakuliah().getKodeMatkul() == null
                || krs.getMatakuliah().getKodeMatkul().isBlank()) {
            throw new ServiceException("Kode matakuliah wajib diisi");
        }
        if (krs.getSemester() == null || krs.getSemester() < 1) {
            throw new ServiceException("Semester wajib diisi dan bernilai minimal 1");
        }
        if (krs.getTahunAkademik() == null || krs.getTahunAkademik().isBlank()) {
            throw new ServiceException("Tahun akademik wajib diisi");
        }
    }
}
