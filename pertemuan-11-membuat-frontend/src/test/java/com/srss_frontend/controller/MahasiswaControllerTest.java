package com.srss_frontend.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.srss_frontend.base.model.Status;
import com.srss_frontend.exception.ServiceException;
import com.srss_frontend.mahasiswa.model.Mahasiswa;
import com.srss_frontend.mahasiswa.model.MahasiswaResponse;
import com.srss_frontend.process.MahasiswaProcess;

@WebMvcTest({MahasiswaController.class, HomeController.class})
class MahasiswaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MahasiswaProcess mahasiswaProcess;

    @Test
    void rootRedirectsToMahasiswaList() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mahasiswa/"));
    }

    @Test
    void getAllMahasiswaRendersSidebarAndTableWithoutError() throws Exception {
        Mahasiswa mhs = new Mahasiswa(
                "1911501111", "Jerry", "Laki-Laki", "Teknik Informatika", "Indonesia, Tangerang");
        MahasiswaResponse response = new MahasiswaResponse();
        response.setStatus(new Status(200, "Success"));
        response.setMahasiswaList(List.of(mhs));

        when(mahasiswaProcess.getAllMahasiswa()).thenReturn(response);

        mockMvc.perform(get("/mahasiswa/"))
                .andExpect(status().isOk())
                .andExpect(view().name("mahasiswa/showAll"))
                .andExpect(model().attributeExists("mahasiswaList"))
                .andExpect(content().string(containsString("MASTER")))
                .andExpect(content().string(containsString("Master Mahasiswa")))
                .andExpect(content().string(containsString("1911501111")))
                .andExpect(content().string(containsString("Jerry")))
                .andExpect(content().string(containsString("Laki-Laki")))
                .andExpect(content().string(containsString("Teknik Informatika")))
                .andExpect(content().string(containsString("Indonesia, Tangerang")));
    }

    @Test
    void showAddFormRendersAllRequiredInputs() throws Exception {
        mockMvc.perform(get("/mahasiswa/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("mahasiswa/add"))
                .andExpect(model().attributeExists("mahasiswa"))
                .andExpect(content().string(containsString("Add Mahasiswa")))
                .andExpect(content().string(containsString("name=\"nim\"")))
                .andExpect(content().string(containsString("name=\"nama\"")))
                .andExpect(content().string(containsString("type=\"radio\"")))
                .andExpect(content().string(containsString("Laki-Laki")))
                .andExpect(content().string(containsString("Perempuan")))
                .andExpect(content().string(containsString("<select")))
                .andExpect(content().string(containsString("<textarea")));
    }

    @Test
    void addMahasiswaWithValidDataSavesAndRedirectsWithSuccessToast() throws Exception {
        when(mahasiswaProcess.saveMahasiswa(any(Mahasiswa.class)))
                .thenReturn(new Status(200, "Success"));

        mockMvc.perform(post("/mahasiswa/add")
                        .param("nim", "2311510420")
                        .param("nama", "Agus Budi Hartoyo")
                        .param("jenisKelamin", "Laki-Laki")
                        .param("jurusan", "Teknik Informatika")
                        .param("alamat", "Jl. Ciledug Raya No. 1, Jakarta Selatan"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mahasiswa/"))
                .andExpect(flash().attribute("toastType", "success"));

        verify(mahasiswaProcess).saveMahasiswa(any(Mahasiswa.class));
    }

    @Test
    void addMahasiswaRejectsLettersInNim() throws Exception {
        mockMvc.perform(post("/mahasiswa/add")
                        .param("nim", "2311ABC420")
                        .param("nama", "Agus Budi Hartoyo")
                        .param("jenisKelamin", "Laki-Laki")
                        .param("jurusan", "Teknik Informatika")
                        .param("alamat", "Jakarta Selatan"))
                .andExpect(status().isOk())
                .andExpect(view().name("mahasiswa/add"))
                .andExpect(content().string(containsString("NIM hanya boleh berisi angka (tidak boleh huruf).")));

        verify(mahasiswaProcess, never()).saveMahasiswa(any());
    }

    @Test
    void addMahasiswaRejectsDigitsInNama() throws Exception {
        mockMvc.perform(post("/mahasiswa/add")
                        .param("nim", "2311510420")
                        .param("nama", "Agus123")
                        .param("jenisKelamin", "Laki-Laki")
                        .param("jurusan", "Teknik Informatika")
                        .param("alamat", "Jakarta Selatan"))
                .andExpect(status().isOk())
                .andExpect(view().name("mahasiswa/add"))
                .andExpect(content().string(containsString("Nama Mahasiswa tidak boleh mengandung angka.")));

        verify(mahasiswaProcess, never()).saveMahasiswa(any());
    }

    @Test
    void addMahasiswaHandlesBackendServiceException() throws Exception {
        when(mahasiswaProcess.saveMahasiswa(any(Mahasiswa.class)))
                .thenThrow(new ServiceException("NIM 2311510420 sudah terdaftar"));

        mockMvc.perform(post("/mahasiswa/add")
                        .param("nim", "2311510420")
                        .param("nama", "Agus Budi Hartoyo")
                        .param("jenisKelamin", "Laki-Laki")
                        .param("jurusan", "Teknik Informatika")
                        .param("alamat", "Jakarta Selatan"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mahasiswa/"))
                .andExpect(flash().attribute("toastType", "failed"))
                .andExpect(flash().attribute("toastMessage", "NIM 2311510420 sudah terdaftar"));
    }

    @Test
    void detailUpdateAndDeleteRoutesWork() throws Exception {
        Mahasiswa mhs = new Mahasiswa(
                "1911501111", "Jerry", "Laki-Laki", "Teknik Informatika", "Indonesia, Tangerang");
        when(mahasiswaProcess.getMahasiswaByNim("1911501111")).thenReturn(mhs);
        when(mahasiswaProcess.updateMahasiswa(eq("1911501111"), any(Mahasiswa.class)))
                .thenReturn(new Status(200, "Success"));
        when(mahasiswaProcess.deleteMahasiswa("1911501111"))
                .thenReturn(new Status(200, "Success"));

        mockMvc.perform(get("/mahasiswa/detail").param("nim", "1911501111"))
                .andExpect(status().isOk())
                .andExpect(view().name("mahasiswa/detail"))
                .andExpect(content().string(containsString("Jerry")));

        mockMvc.perform(get("/mahasiswa/update").param("nim", "1911501111"))
                .andExpect(status().isOk())
                .andExpect(view().name("mahasiswa/edit"))
                .andExpect(content().string(containsString("Edit Mahasiswa")));

        mockMvc.perform(post("/mahasiswa/update")
                        .param("nim", "1911501111")
                        .param("nama", "Jerry Updated")
                        .param("jenisKelamin", "Laki-Laki")
                        .param("jurusan", "Sistem Informasi")
                        .param("alamat", "Tangerang"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mahasiswa/"))
                .andExpect(flash().attribute("toastType", "success"));

        mockMvc.perform(post("/mahasiswa/delete").param("nim", "1911501111"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mahasiswa/"))
                .andExpect(flash().attribute("toastType", "success"));
    }
}
