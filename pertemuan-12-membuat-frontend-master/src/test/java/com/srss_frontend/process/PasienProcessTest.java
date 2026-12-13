package com.srss_frontend.process;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import com.srss_frontend.base.model.Status;
import com.srss_frontend.exception.ServiceException;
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
    void getPatientByIdQueriesBackendWithPatientIdParam() throws Exception {
        String responseJson = """
                {
                  "status": { "responseCode": 200, "responseMessage": "Success" },
                  "patient": [
                    {
                      "patientId": 5,
                      "patientNumber": "14052025595",
                      "patientName": "Charlie",
                      "phoneNumber": "081912368429"
                    }
                  ]
                }
                """;

        mockServer.expect(requestTo(BASE_URL + "/patient/getById?patientId=5"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        PatientResponse response = pasienProcess.getPatientById(5L);

        mockServer.verify();
        assertThat(response.getPatient()).hasSize(1);
        assertThat(response.getPatient().get(0).getPatientId()).isEqualTo(5L);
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

    @Test
    void updatePatientSendsPutRequestToBackend() throws Exception {
        Patient patient = new Patient();
        patient.setPatientId(5L);
        patient.setPatientName("Charlie Updated");

        mockServer.expect(requestTo(BASE_URL + "/patient/update/5"))
                .andExpect(method(HttpMethod.PUT))
                .andRespond(withSuccess(
                        "{\"responseCode\":200,\"responseMessage\":\"Updated\"}",
                        MediaType.APPLICATION_JSON));

        Status status = pasienProcess.updatePatient(patient);

        mockServer.verify();
        assertThat(status.getResponseCode()).isEqualTo(200);
        assertThat(status.getResponseMessage()).isEqualTo("Updated");
    }

    @Test
    void deletePatientByIdSendsDeleteRequestAndHandlesErrors() throws Exception {
        mockServer.expect(requestTo(BASE_URL + "/patient/deleteById/5"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withSuccess(
                        "{\"responseCode\":200,\"responseMessage\":\"Deleted\"}",
                        MediaType.APPLICATION_JSON));

        Status status = pasienProcess.deletePatientById(5L);

        mockServer.verify();
        assertThat(status.getResponseCode()).isEqualTo(200);

        mockServer.reset();
        mockServer.expect(requestTo(BASE_URL + "/patient/deleteById/99"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withBadRequest()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"responseCode\":400,\"responseMessage\":\"Patient not found\"}"));

        assertThatThrownBy(() -> pasienProcess.deletePatientById(99L))
                .isInstanceOf(ServiceException.class)
                .hasMessage("Patient not found");
    }
}
