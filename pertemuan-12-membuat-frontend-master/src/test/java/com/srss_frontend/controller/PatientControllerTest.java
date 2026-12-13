package com.srss_frontend.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.srss_frontend.base.model.Status;
import com.srss_frontend.exception.ServiceException;
import com.srss_frontend.patient.model.Patient;
import com.srss_frontend.patient.model.PatientResponse;
import com.srss_frontend.process.PasienProcess;

@WebMvcTest(PatientController.class)
class PatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PasienProcess pasienProcess;

    private Patient samplePatient() {
        Patient patient = new Patient();
        patient.setPatientId(1L);
        patient.setPatientNumber("14052025595");
        patient.setPatientName("Charlie");
        patient.setPhoneNumber("081912368429");
        patient.setDateOfBirth(LocalDate.of(2000, 5, 14));
        patient.setGender("Male");
        patient.setCategory("Umum");
        patient.setAddress("Jakarta");
        return patient;
    }

    @Test
    void getAllPatientRendersShowAllViewWithDeleteModal() throws Exception {
        PatientResponse response = new PatientResponse();
        response.setStatus(new Status(200, "Success"));
        response.setPatient(List.of(samplePatient()));

        when(pasienProcess.getAllPatient()).thenReturn(response);

        mockMvc.perform(get("/patient/"))
                .andExpect(status().isOk())
                .andExpect(view().name("patient/showAll"))
                .andExpect(content().string(containsString("Master Patient")))
                .andExpect(content().string(containsString("14052025595")))
                .andExpect(content().string(containsString("Charlie")))
                .andExpect(content().string(containsString("Delete Pasien")))
                .andExpect(content().string(containsString("data-patient-id=\"1\"")));
    }

    @Test
    void addPatientFormAndPostWork() throws Exception {
        when(pasienProcess.savePatient(any(Patient.class)))
                .thenReturn(new Status(200, "Success"));

        mockMvc.perform(get("/patient/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("patient/add"))
                .andExpect(content().string(containsString("Add Patient")));

        mockMvc.perform(post("/patient/add")
                        .param("patientName", "Charlie")
                        .param("phoneNumber", "081912368429")
                        .param("dateOfBirth", "2000-05-14")
                        .param("gender", "Male")
                        .param("category", "Umum")
                        .param("address", "Jakarta"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patient/"))
                .andExpect(flash().attribute("toastType", "success"));
    }

    @Test
    void detailAndEditPatientViewsRenderExistingPatient() throws Exception {
        PatientResponse response = new PatientResponse();
        response.setStatus(new Status(200, "Success"));
        response.setPatient(List.of(samplePatient()));

        when(pasienProcess.getPatientById(1L)).thenReturn(response);

        mockMvc.perform(get("/patient/detail").param("id", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("patient/detail"))
                .andExpect(content().string(containsString("Patient Detail")))
                .andExpect(content().string(containsString("Charlie")));

        mockMvc.perform(get("/patient/update").param("id", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("patient/edit"))
                .andExpect(content().string(containsString("Patient Edit")))
                .andExpect(content().string(containsString("Charlie")));
    }

    @Test
    void updateAndDeletePatientRedirectWithNotifications() throws Exception {
        when(pasienProcess.updatePatient(any(Patient.class)))
                .thenReturn(new Status(200, "Patient updated"));
        when(pasienProcess.deletePatientById(1L))
                .thenReturn(new Status(200, "Patient deleted"));

        mockMvc.perform(post("/patient/update")
                        .param("patientId", "1")
                        .param("patientNumber", "14052025595")
                        .param("patientName", "Charlie Updated")
                        .param("phoneNumber", "081912368429")
                        .param("dateOfBirth", "2000-05-14")
                        .param("gender", "Male")
                        .param("category", "BPJS")
                        .param("address", "Bandung"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patient/"))
                .andExpect(flash().attribute("toastType", "success"))
                .andExpect(flash().attribute("toastMessage", "Patient updated"));

        mockMvc.perform(post("/patient/delete")
                        .param("patientId", "1")
                        .param("patientName", "Charlie"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patient/"))
                .andExpect(flash().attribute("toastType", "success"))
                .andExpect(flash().attribute("toastMessage", "Patient deleted"));

        verify(pasienProcess).deletePatientById(1L);
    }

    @Test
    void deletePatientHandlesServiceException() throws Exception {
        when(pasienProcess.deletePatientById(99L))
                .thenThrow(new ServiceException("Patient not found"));

        mockMvc.perform(post("/patient/delete").param("patientId", "99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patient/"))
                .andExpect(flash().attribute("toastType", "failed"))
                .andExpect(flash().attribute("toastMessage", "Patient not found"));
    }
}
