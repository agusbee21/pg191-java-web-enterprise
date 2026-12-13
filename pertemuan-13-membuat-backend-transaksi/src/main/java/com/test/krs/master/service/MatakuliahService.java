package com.test.krs.master.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.test.krs.exception.ServiceException;
import com.test.krs.master.entity.Dosen;
import com.test.krs.master.entity.Matakuliah;
import com.test.krs.master.repository.DosenRepository;
import com.test.krs.master.repository.MatakuliahRepository;

@Service
public class MatakuliahService {

    private final MatakuliahRepository matakuliahRepository;
    private final DosenRepository dosenRepository;

    public MatakuliahService(
            MatakuliahRepository matakuliahRepository,
            DosenRepository dosenRepository) {
        this.matakuliahRepository = matakuliahRepository;
        this.dosenRepository = dosenRepository;
    }

    public List<Matakuliah> getAllMatakuliah() {
        return matakuliahRepository.findAll();
    }

    public Matakuliah getMatakuliahByKode(String kodeMatkul) throws ServiceException {
        return matakuliahRepository.findById(kodeMatkul)
                .orElseThrow(() -> new ServiceException("Matakuliah dengan kode " + kodeMatkul + " tidak ditemukan"));
    }

    public Matakuliah saveMatakuliah(Matakuliah matakuliah) throws ServiceException {
        if (matakuliah.getKodeMatkul() == null || matakuliah.getKodeMatkul().isBlank()) {
            throw new ServiceException("Kode matakuliah wajib diisi");
        }
        validateEditableFields(matakuliah);
        String kode = matakuliah.getKodeMatkul().trim();
        if (matakuliahRepository.existsById(kode)) {
            throw new ServiceException("Matakuliah dengan kode " + kode + " sudah terdaftar");
        }
        Dosen existingDosen = dosenRepository.findById(matakuliah.getDosen().getNip().trim())
                .orElseThrow(() -> new ServiceException(
                        "Dosen dengan NIP " + matakuliah.getDosen().getNip() + " tidak ditemukan"));

        matakuliah.setKodeMatkul(kode);
        matakuliah.setNama(matakuliah.getNama().trim());
        matakuliah.setDosen(existingDosen);
        if (matakuliah.getSks() == null || matakuliah.getSks() < 1) {
            matakuliah.setSks(3);
        }
        return matakuliahRepository.save(matakuliah);
    }

    public Matakuliah updateMatakuliah(String kodeMatkul, Matakuliah matakuliah) throws ServiceException {
        Matakuliah existing = matakuliahRepository.findById(kodeMatkul)
                .orElseThrow(() -> new ServiceException("Matakuliah dengan kode " + kodeMatkul + " tidak ditemukan"));
        validateEditableFields(matakuliah);
        Dosen existingDosen = dosenRepository.findById(matakuliah.getDosen().getNip().trim())
                .orElseThrow(() -> new ServiceException(
                        "Dosen dengan NIP " + matakuliah.getDosen().getNip() + " tidak ditemukan"));

        existing.setNama(matakuliah.getNama().trim());
        existing.setDosen(existingDosen);
        if (matakuliah.getSks() != null && matakuliah.getSks() > 0) {
            existing.setSks(matakuliah.getSks());
        }
        return matakuliahRepository.save(existing);
    }

    public void deleteMatakuliah(String kodeMatkul) throws ServiceException {
        if (!matakuliahRepository.existsById(kodeMatkul)) {
            throw new ServiceException("Matakuliah dengan kode " + kodeMatkul + " tidak ditemukan");
        }
        matakuliahRepository.deleteById(kodeMatkul);
    }

    private void validateEditableFields(Matakuliah matakuliah) throws ServiceException {
        if (matakuliah.getNama() == null || matakuliah.getNama().isBlank()) {
            throw new ServiceException("Nama matakuliah wajib diisi");
        }
        if (matakuliah.getDosen() == null || matakuliah.getDosen().getNip() == null
                || matakuliah.getDosen().getNip().isBlank()) {
            throw new ServiceException("NIP dosen pengampu wajib diisi");
        }
    }
}
