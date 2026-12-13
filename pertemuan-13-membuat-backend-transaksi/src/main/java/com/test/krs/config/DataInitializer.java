package com.test.krs.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.test.krs.master.entity.Dosen;
import com.test.krs.master.entity.Mahasiswa;
import com.test.krs.master.entity.Matakuliah;
import com.test.krs.master.repository.DosenRepository;
import com.test.krs.master.repository.MahasiswaRepository;
import com.test.krs.master.repository.MatakuliahRepository;

@Configuration
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer {

    @Bean
    CommandLineRunner seedMasterData(
            DosenRepository dosenRepository,
            MatakuliahRepository matakuliahRepository,
            MahasiswaRepository mahasiswaRepository) {
        return args -> {
            Dosen dosen1 = dosenRepository.findById("198501012010121001")
                    .orElseGet(() -> dosenRepository.save(
                            new Dosen("198501012010121001", "Dr. Ahmad Susanto, M.Kom")));
            Dosen dosen2 = dosenRepository.findById("198703152012012002")
                    .orElseGet(() -> dosenRepository.save(
                            new Dosen("198703152012012002", "Dr. Dewi Lestari, M.T.")));

            if (!matakuliahRepository.existsById("IF101")) {
                matakuliahRepository.save(new Matakuliah("IF101", "Pemrograman Dasar", dosen1, 3));
            }
            if (!matakuliahRepository.existsById("PG191")) {
                matakuliahRepository.save(
                        new Matakuliah("PG191", "Pemrograman Java Web dan Enterprise", dosen2, 3));
            }

            if (!mahasiswaRepository.existsById("2021001")) {
                mahasiswaRepository.save(
                        new Mahasiswa("2021001", "Ahmad Rizki", "Jakarta", "Informatika", "L"));
            }
            if (!mahasiswaRepository.existsById("2311510420")) {
                mahasiswaRepository.save(
                        new Mahasiswa("2311510420", "Agus Budi Hartoyo", "Jakarta Selatan", "Teknik Informatika", "L"));
            }
        };
    }
}
