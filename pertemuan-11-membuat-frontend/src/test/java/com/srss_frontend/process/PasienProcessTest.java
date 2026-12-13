package com.srss_frontend.process;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import com.srss_frontend.base.model.Status;
import com.srss_frontend.patient.model.Patient;
import com.srss_frontend.patient.model.PatientResponse;

class PasienProcessTest {

    private static final String BASE_URL = "http://localhost:8090";

    private MockRestServiceServer mockServer;
    private PasienProcess pasienProcess;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        mockServer = MockRestServiceServer.createServer(restTemplate);
        pasienProcess = new PasienProcess(restTemplate, BASE_URL);
    }

    @Test
    void getAllPatientReturnsPatientsFromBackend() throws Exception {
        String responseJson = """
                {
                  "status": { "responseCode": 200, "responseMessage": "Success" },
                  "patient": [
                    {
                      "patientId": 1,
                      "patientNumber": "14052025595",
                      "patientName": "Charlie",
                      "phoneNumber": "081912368429"
                    }
                  ]
                }
                """;

        mockServer.expect(requestTo(BASE_URL + "/patient/getAll"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        PatientResponse response = pasienProcess.getAllPatient();

        mockServer.verify();
        assertThat(response.getPatient()).hasSize(1);
        assertThat(response.getPatient().get(0).getPatientName()).isEqualTo("Charlie");
    }

    @Test
    void savePatientPostsToBackend() throws Exception {
        Patient patient = new Patient();
        patient.setPatientName("Charlie");
        patient.setPhoneNumber("081912368429");
        patient.setDateOfBirth(LocalDate.of(2000, 5, 14));
        patient.setGender("Male");
        patient.setCategory("Umum");
        patient.setAddress("Jakarta");

        mockServer.expect(requestTo(BASE_URL + "/patient/add"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(
                        "{\"responseCode\":200,\"responseMessage\":\"Success\"}",
                        MediaType.APPLICATION_JSON));

        Status status = pasienProcess.savePatient(patient);

        mockServer.verify();
        assertThat(status.getResponseCode()).isEqualTo(200);
    }
}
