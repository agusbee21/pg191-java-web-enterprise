package com.contohspringwebdanthymeleaf.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TugasMandiriControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void indexPageRendersLinks() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("/profile")))
                .andExpect(content().string(containsString("/welcome/Andi")))
                .andExpect(content().string(containsString("/matakuliah")))
                .andExpect(content().string(containsString("/dashboard")))
                .andExpect(content().string(containsString("/info")));
    }

    @Test
    void helloExampleRendersGreeting() throws Exception {
        mockMvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(view().name("greeting"))
                .andExpect(model().attribute("name", "Ajie"))
                .andExpect(content().string(containsString("Halo, <span>Ajie</span>!")));
    }

    @Test
    void tugas1ProfileRendersMahasiswaData() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attribute("nama", "Agus Budi Hartoyo"))
                .andExpect(model().attribute("nim", "2311510420"))
                .andExpect(model().attribute("jurusan", "Teknik Informatika"))
                .andExpect(content().string(containsString("Agus Budi Hartoyo")))
                .andExpect(content().string(containsString("2311510420")))
                .andExpect(content().string(containsString("Teknik Informatika")));
    }

    @Test
    void tugas2WelcomeRendersPathVariableName() throws Exception {
        mockMvc.perform(get("/welcome/Andi"))
                .andExpect(status().isOk())
                .andExpect(view().name("welcome"))
                .andExpect(model().attribute("nama", "Andi"))
                .andExpect(content().string(containsString("Selamat datang, <span>Andi</span>!")));
    }

    @Test
    void tugas3MataKuliahRendersTableWithThEach() throws Exception {
        mockMvc.perform(get("/matakuliah"))
                .andExpect(status().isOk())
                .andExpect(view().name("matakuliah"))
                .andExpect(model().attribute("mataKuliah", List.of(
                        "Pemrograman Java",
                        "Basis Data",
                        "Kecerdasan Tiruan",
                        "Web Programming"
                )))
                .andExpect(content().string(containsString("Pemrograman Java")))
                .andExpect(content().string(containsString("Basis Data")))
                .andExpect(content().string(containsString("Kecerdasan Tiruan")))
                .andExpect(content().string(containsString("Web Programming")));
    }

    @Test
    void tugas4DashboardRendersInternalCssAndJs() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attribute("namaUser", "Agus Budi Hartoyo"))
                .andExpect(content().string(containsString("<style>")))
                .andExpect(content().string(containsString("<script>")))
                .andExpect(content().string(containsString("Agus Budi Hartoyo")))
                .andExpect(content().string(containsString("Ubah Pesan")))
                .andExpect(content().string(containsString("Selamat datang di halaman dashboard!")));
    }

    @Test
    void tugas5InfoRendersExternalAssetsAndModelAttributes() throws Exception {
        mockMvc.perform(get("/info"))
                .andExpect(status().isOk())
                .andExpect(view().name("info"))
                .andExpect(model().attribute("judul", "Pengenalan Spring Boot"))
                .andExpect(model().attribute("deskripsi", "Framework Java untuk pengembangan aplikasi web"))
                .andExpect(content().string(containsString("<link rel=\"stylesheet\" href=\"/css/style.css\">")))
                .andExpect(content().string(containsString("<script src=\"/js/script.js\"></script>")))
                .andExpect(content().string(containsString("Pengenalan Spring Boot")))
                .andExpect(content().string(containsString("Framework Java untuk pengembangan aplikasi web")))
                .andExpect(content().string(containsString("Tampilkan Info")));
    }

    @Test
    void tugas5StaticCssAndJsAreServed() throws Exception {
        mockMvc.perform(get("/css/style.css"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("#3498db")));

        mockMvc.perform(get("/js/script.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("function tampilkanInfo()")));
    }
}
