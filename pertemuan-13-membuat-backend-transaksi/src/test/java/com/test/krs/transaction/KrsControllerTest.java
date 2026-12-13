package com.test.krs.transaction;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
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

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.test.krs.master.entity.Dosen;
import com.test.krs.master.entity.Mahasiswa;
import com.test.krs.master.entity.Matakuliah;
import com.test.krs.master.repository.DosenRepository;
import com.test.krs.master.repository.MahasiswaRepository;
import com.test.krs.master.repository.MatakuliahRepository;
import com.test.krs.transaction.repository.KrsRepository;

@SpringBootTest(properties = "app.seed.enabled=false")
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class KrsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private KrsRepository krsRepository;

    @Autowired
    private MatakuliahRepository matakuliahRepository;

    @Autowired
    private DosenRepository dosenRepository;

    @Autowired
    private MahasiswaRepository mahasiswaRepository;

    @BeforeEach
    void setUp() {
        krsRepository.deleteAll();
        matakuliahRepository.deleteAll();
        dosenRepository.deleteAll();
        mahasiswaRepository.deleteAll();

        Dosen dosen = dosenRepository.save(new Dosen("198501012010121001", "Dr. Ahmad Susanto, M.Kom"));
        matakuliahRepository.save(new Matakuliah("IF101", "Pemrograman Dasar", dosen, 3));
        mahasiswaRepository.save(new Mahasiswa("2021001", "Ahmad Rizki", "Jakarta", "Informatika", "L"));
    }

    @Test
    void fullCrudLifecycleWorksEndToEnd() throws Exception {
        String addPayload = """
                {
                  "mahasiswa": { "nim": "2021001" },
                  "matakuliah": { "kodeMatkul": "IF101" },
                  "semester": 1,
                  "tahunAkademik": "2023/2024"
                }
                """;

        // 1. POST /krs/add
        mockMvc.perform(post("/krs/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode", is(200)))
                .andExpect(jsonPath("$.responseMessage", is("Success")));

        // 2. GET /krs/getAll
        String getAllBody = mockMvc.perform(get("/krs/getAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status.responseCode", is(200)))
                .andExpect(jsonPath("$.krs", hasSize(1)))
                .andExpect(jsonPath("$.krs[0].mahasiswa.nim", is("2021001")))
                .andExpect(jsonPath("$.krs[0].mahasiswa.nama", is("Ahmad Rizki")))
                .andExpect(jsonPath("$.krs[0].matakuliah.kodeMatkul", is("IF101")))
                .andExpect(jsonPath("$.krs[0].matakuliah.dosen.nip", is("198501012010121001")))
                .andExpect(jsonPath("$.krs[0].matakuliah.sks", is(3)))
                .andExpect(jsonPath("$.krs[0].semester", is(1)))
                .andExpect(jsonPath("$.krs[0].tahunAkademik", is("2023/2024")))
                .andReturn().getResponse().getContentAsString();

        JsonNode root = objectMapper.readTree(getAllBody);
        long createdId = root.get("krs").get(0).get("id").asLong();

        // 3. GET /krs/getById?id={id}
        mockMvc.perform(get("/krs/getById").param("id", String.valueOf(createdId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status.responseCode", is(200)))
                .andExpect(jsonPath("$.krs", hasSize(1)))
                .andExpect(jsonPath("$.krs[0].id", is((int) createdId)))
                .andExpect(jsonPath("$.krs[0].tahunAkademik", is("2023/2024")));

        // 4. PUT /krs/update/{id}
        String updatePayload = """
                {
                  "mahasiswa": { "nim": "2021001" },
                  "matakuliah": { "kodeMatkul": "IF101" },
                  "semester": 1,
                  "tahunAkademik": "2025/2026"
                }
                """;

        mockMvc.perform(put("/krs/update/{id}", createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode", is(200)))
                .andExpect(jsonPath("$.responseMessage", is("Success")));

        mockMvc.perform(get("/krs/getById").param("id", String.valueOf(createdId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.krs[0].tahunAkademik", is("2025/2026")));

        // 5. DELETE /krs/delete/{id}
        mockMvc.perform(delete("/krs/delete/{id}", createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode", is(200)))
                .andExpect(jsonPath("$.responseMessage", is("Success")));

        // 6. GET /krs/getById?id={id} setelah hapus -> 400 Bad Request, krs: null
        mockMvc.perform(get("/krs/getById").param("id", String.valueOf(createdId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status.responseCode", is(400)))
                .andExpect(jsonPath("$.status.responseMessage", is("KRS with ID " + createdId + " not found")))
                .andExpect(jsonPath("$.krs", nullValue()));
    }

    @Test
    void addKrsRejectsUnknownMahasiswaOrMatakuliah() throws Exception {
        String missingMahasiswa = """
                {
                  "mahasiswa": { "nim": "9999999" },
                  "matakuliah": { "kodeMatkul": "IF101" },
                  "semester": 1,
                  "tahunAkademik": "2023/2024"
                }
                """;

        mockMvc.perform(post("/krs/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(missingMahasiswa))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.responseCode", is(400)))
                .andExpect(jsonPath("$.responseMessage", is("Mahasiswa dengan NIM 9999999 tidak ditemukan")));

        String missingMatkul = """
                {
                  "mahasiswa": { "nim": "2021001" },
                  "matakuliah": { "kodeMatkul": "XX999" },
                  "semester": 1,
                  "tahunAkademik": "2023/2024"
                }
                """;

        mockMvc.perform(post("/krs/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(missingMatkul))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.responseCode", is(400)))
                .andExpect(jsonPath("$.responseMessage", is("Matakuliah dengan kode XX999 tidak ditemukan")));
    }

    @Test
    void updateAndDeleteNonExistentKrsReturnBadRequest() throws Exception {
        String payload = """
                {
                  "mahasiswa": { "nim": "2021001" },
                  "matakuliah": { "kodeMatkul": "IF101" },
                  "semester": 2,
                  "tahunAkademik": "2025/2026"
                }
                """;

        mockMvc.perform(put("/krs/update/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.responseCode", is(400)))
                .andExpect(jsonPath("$.responseMessage", is("KRS with ID 999 not found")));

        mockMvc.perform(delete("/krs/delete/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.responseCode", is(400)))
                .andExpect(jsonPath("$.responseMessage", is("KRS with ID 999 not found")));
    }

    @Test
    void masterEndpointsWorkForDosenMatakuliahAndMahasiswa() throws Exception {
        mockMvc.perform(post("/dosen/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nip\":\"199001012015011001\",\"nama\":\"Dr. Budi Raharjo\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode", is(200)));

        mockMvc.perform(post("/matakuliah/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kodeMatkul\":\"IF202\",\"nama\":\"Basis Data\",\"dosen\":{\"nip\":\"199001012015011001\"},\"sks\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode", is(200)));

        mockMvc.perform(get("/matakuliah/getByKode/IF202"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matakuliah[0].dosen.nama", is("Dr. Budi Raharjo")));
    }
}
