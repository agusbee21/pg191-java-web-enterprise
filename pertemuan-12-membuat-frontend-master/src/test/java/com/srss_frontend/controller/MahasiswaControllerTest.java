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
    void getAllMahasiswaRendersTableAndDeleteModal() throws Exception {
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
                .andExpect(content().string(containsString("Tambah Mahasiswa")))
                .andExpect(content().string(containsString("1911501111")))
                .andExpect(content().string(containsString("Jerry")))
                .andExpect(content().string(containsString("Teknik Informatika")))
                .andExpect(content().string(containsString("Indonesia, Tangerang")))
                .andExpect(content().string(containsString("Hapus Mahasiswa")))
                .andExpect(content().string(containsString("Apakah kamu yakin ingin menghapus mahasiswa ?")));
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
    void detailByQueryParamAndPathVariableRenderReadonlyDetailView() throws Exception {
        Mahasiswa mhs = new Mahasiswa(
                "1911501111", "Jerry", "L", "Teknik Informatika", "Indonesia, Tangerang");
        when(mahasiswaProcess.getMahasiswaByNim("1911501111")).thenReturn(mhs);

        mockMvc.perform(get("/mahasiswa/detail").param("nim", "1911501111"))
                .andExpect(status().isOk())
                .andExpect(view().name("mahasiswa/detail"))
                .andExpect(content().string(containsString("Mahasiswa Detail")))
                .andExpect(content().string(containsString("1911501111")))
                .andExpect(content().string(containsString("Jerry")))
                .andExpect(content().string(containsString("Kembali")));

        mockMvc.perform(get("/mahasiswa/detail/1911501111"))
                .andExpect(status().isOk())
                .andExpect(view().name("mahasiswa/detail"))
                .andExpect(content().string(containsString("Jerry")));
    }

    @Test
    void detailRedirectsWithErrorToastWhenNimNotFound() throws Exception {
        when(mahasiswaProcess.getMahasiswaByNim("999999"))
                .thenThrow(new ServiceException("Mahasiswa dengan NIM 999999 tidak ditemukan"));

        mockMvc.perform(get("/mahasiswa/detail").param("nim", "999999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mahasiswa/"))
                .andExpect(flash().attribute("toastType", "failed"))
                .andExpect(flash().attribute("toastMessage", "Mahasiswa dengan NIM 999999 tidak ditemukan"));
    }

    @Test
    void showUpdateFormPopulatesExistingMahasiswaData() throws Exception {
        Mahasiswa mhs = new Mahasiswa(
                "1911501111", "Jerry", "L", "Teknik Informatika", "Indonesia, Tangerang");
        when(mahasiswaProcess.getMahasiswaByNim("1911501111")).thenReturn(mhs);

        mockMvc.perform(get("/mahasiswa/update").param("nim", "1911501111"))
                .andExpect(status().isOk())
                .andExpect(view().name("mahasiswa/edit"))
                .andExpect(model().attributeExists("mahasiswa"))
                .andExpect(content().string(containsString("Edit Mahasiswa")))
                .andExpect(content().string(containsString("1911501111")))
                .andExpect(content().string(containsString("Jerry")))
                .andExpect(content().string(containsString("Simpan")))
                .andExpect(content().string(containsString("Batal")));

        mockMvc.perform(get("/mahasiswa/update/1911501111"))
                .andExpect(status().isOk())
                .andExpect(view().name("mahasiswa/edit"));
    }

    @Test
    void updateMahasiswaWithValidDataRedirectsWithSuccessToast() throws Exception {
        when(mahasiswaProcess.updateMahasiswa(eq("1911501111"), any(Mahasiswa.class)))
                .thenReturn(new Status(200, "Success"));

        mockMvc.perform(post("/mahasiswa/update")
                        .param("nim", "1911501111")
                        .param("nama", "Jerry Updated")
                        .param("jenisKelamin", "Laki-Laki")
                        .param("jurusan", "Sistem Informasi")
                        .param("alamat", "Tangerang"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mahasiswa/"))
                .andExpect(flash().attribute("toastType", "success"));

        verify(mahasiswaProcess).updateMahasiswa(eq("1911501111"), any(Mahasiswa.class));
    }

    @Test
    void updateMahasiswaRejectsDigitsInNama() throws Exception {
        mockMvc.perform(post("/mahasiswa/update")
                        .param("nim", "1911501111")
                        .param("nama", "Jerry123")
                        .param("jenisKelamin", "Laki-Laki")
                        .param("jurusan", "Teknik Informatika")
                        .param("alamat", "Tangerang"))
                .andExpect(status().isOk())
                .andExpect(view().name("mahasiswa/edit"))
                .andExpect(content().string(containsString("Nama Mahasiswa tidak boleh mengandung angka.")));

        verify(mahasiswaProcess, never()).updateMahasiswa(any(), any());
    }

    @Test
    void updateMahasiswaHandlesServiceExceptionWithFailedToast() throws Exception {
        when(mahasiswaProcess.updateMahasiswa(eq("1911501111"), any(Mahasiswa.class)))
                .thenThrow(new ServiceException("Data mahasiswa tidak ditemukan"));

        mockMvc.perform(post("/mahasiswa/update")
                        .param("nim", "1911501111")
                        .param("nama", "Jerry")
                        .param("jenisKelamin", "Laki-Laki")
                        .param("jurusan", "Teknik Informatika")
                        .param("alamat", "Tangerang"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mahasiswa/"))
                .andExpect(flash().attribute("toastType", "failed"))
                .andExpect(flash().attribute("toastMessage", "Data mahasiswa tidak ditemukan"));
    }

    @Test
    void deleteMahasiswaRedirectsWithSuccessToast() throws Exception {
        when(mahasiswaProcess.deleteMahasiswa("1911501111"))
                .thenReturn(new Status(200, "Success"));

        mockMvc.perform(post("/mahasiswa/delete")
                        .param("nim", "1911501111")
                        .param("nama", "Jerry"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mahasiswa/"))
                .andExpect(flash().attribute("toastType", "success"));

        verify(mahasiswaProcess).deleteMahasiswa("1911501111");
    }

    @Test
    void deleteMahasiswaHandlesServiceExceptionAndBlankNim() throws Exception {
        when(mahasiswaProcess.deleteMahasiswa("999999"))
                .thenThrow(new ServiceException("Mahasiswa dengan NIM 999999 tidak ditemukan"));

        mockMvc.perform(post("/mahasiswa/delete").param("nim", "999999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mahasiswa/"))
                .andExpect(flash().attribute("toastType", "failed"))
                .andExpect(flash().attribute("toastMessage", "Mahasiswa dengan NIM 999999 tidak ditemukan"));

        mockMvc.perform(post("/mahasiswa/delete").param("nim", "   "))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mahasiswa/"))
                .andExpect(flash().attribute("toastType", "failed"));
    }
}
