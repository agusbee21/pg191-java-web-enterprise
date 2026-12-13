package com.test.mahasiswa;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.test.mahasiswa.repository.MahasiswaRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class MahasiswaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MahasiswaRepository mahasiswaRepository;

    @BeforeEach
    void setUp() {
        mahasiswaRepository.deleteAll();
    }

    @Test
    void crudMahasiswaLengkap() throws Exception {
        String createBody1 = """
                {
                    "nim": "2311510420",
                    "nama": "Agus Budi Hartoyo",
                    "jurusan": "Teknik Informatika",
                    "jenisKelamin": "L",
                    "alamat": "Jl. Budi Luhur No. 1, Jakarta"
                }
                """;
        String createBody2 = """
                {
                    "nim": "2311510421",
                    "nama": "Budi Santoso",
                    "jurusan": "Sistem Informasi",
                    "jenisKelamin": "L",
                    "alamat": "Jl. Sudirman No. 2, Jakarta"
                }
                """;

        // 1. Tambah data (POST)
        mockMvc.perform(post("/mahasiswa/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode", is(200)))
                .andExpect(jsonPath("$.responseMessage", is("Success")));

        mockMvc.perform(post("/mahasiswa/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode", is(200)));

        // 2. Ambil semua data (GET /getAll)
        mockMvc.perform(get("/mahasiswa/getAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status.responseCode", is(200)))
                .andExpect(jsonPath("$.mahasiswaList", hasSize(2)));

        // 3. Ubah data berdasarkan NIM (PUT /update/{nim}) tanpa menyertakan NIM di body
        String updateBody = """
                {
                    "nama": "Budi Santoso Updated",
                    "jurusan": "Teknik Informatika",
                    "jenisKelamin": "L",
                    "alamat": "Jl. Ciledug Raya No. 99, Jakarta Selatan"
                }
                """;
        mockMvc.perform(put("/mahasiswa/update/2311510421")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode", is(200)))
                .andExpect(jsonPath("$.responseMessage", is("Success")));

        // 4. Verifikasi perubahan via GET /getByNim?nim=... dan /getByNim/{nim}
        mockMvc.perform(get("/mahasiswa/getByNim").param("nim", "2311510421"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status.responseCode", is(200)))
                .andExpect(jsonPath("$.mahasiswaList[0].nim", is("2311510421")))
                .andExpect(jsonPath("$.mahasiswaList[0].nama", is("Budi Santoso Updated")))
                .andExpect(jsonPath("$.mahasiswaList[0].jurusan", is("Teknik Informatika")))
                .andExpect(jsonPath("$.mahasiswaList[0].alamat", is("Jl. Ciledug Raya No. 99, Jakarta Selatan")));

        mockMvc.perform(get("/mahasiswa/getByNim/2311510421"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mahasiswaList[0].nama", is("Budi Santoso Updated")));

        // 5. Hapus data berdasarkan NIM (DELETE /delete/{nim})
        mockMvc.perform(delete("/mahasiswa/delete/2311510421"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode", is(200)))
                .andExpect(jsonPath("$.responseMessage", is("Success")));

        // 6. Pastikan data yang sudah dihapus mengembalikan 400 saat dicari lagi
        mockMvc.perform(get("/mahasiswa/getByNim").param("nim", "2311510421"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status.responseCode", is(400)))
                .andExpect(jsonPath("$.status.responseMessage", containsString("tidak ditemukan")));

        // 7. Pastikan sisa data di getAll tinggal 1
        mockMvc.perform(get("/mahasiswa/getAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mahasiswaList", hasSize(1)))
                .andExpect(jsonPath("$.mahasiswaList[0].nim", is("2311510420")));
    }

    @Test
    void updateDanDeleteNimTidakDitemukanMengembalikan400() throws Exception {
        String updateBody = """
                {
                    "nama": "Tidak Ada",
                    "jurusan": "Teknik Informatika",
                    "jenisKelamin": "P",
                    "alamat": "Jakarta"
                }
                """;

        mockMvc.perform(put("/mahasiswa/update/9999999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.responseCode", is(400)))
                .andExpect(jsonPath("$.responseMessage", containsString("tidak ditemukan")));

        mockMvc.perform(delete("/mahasiswa/delete/9999999999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.responseCode", is(400)))
                .andExpect(jsonPath("$.responseMessage", containsString("tidak ditemukan")));
    }

    @Test
    void updateDenganFieldKosongMengembalikan400() throws Exception {
        String createBody = """
                {
                    "nim": "2311510420",
                    "nama": "Agus Budi Hartoyo",
                    "jurusan": "Teknik Informatika",
                    "jenisKelamin": "L",
                    "alamat": "Jakarta"
                }
                """;
        mockMvc.perform(post("/mahasiswa/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isOk());

        String invalidUpdate = """
                {
                    "nama": "",
                    "jurusan": "Teknik Informatika",
                    "jenisKelamin": "L",
                    "alamat": "Jakarta"
                }
                """;
        mockMvc.perform(put("/mahasiswa/update/2311510420")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidUpdate))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.responseCode", is(400)))
                .andExpect(jsonPath("$.responseMessage", is("Nama wajib diisi")));
    }
}
