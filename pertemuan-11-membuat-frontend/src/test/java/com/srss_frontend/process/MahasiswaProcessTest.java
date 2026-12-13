package com.srss_frontend.process;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import com.srss_frontend.base.model.Status;
import com.srss_frontend.exception.ServiceException;
import com.srss_frontend.mahasiswa.model.Mahasiswa;
import com.srss_frontend.mahasiswa.model.MahasiswaResponse;

class MahasiswaProcessTest {

    private static final String BASE_URL = "http://localhost:8090";

    private MockRestServiceServer mockServer;
    private MahasiswaProcess mahasiswaProcess;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        mockServer = MockRestServiceServer.createServer(restTemplate);
        mahasiswaProcess = new MahasiswaProcess(restTemplate, BASE_URL);
    }

    @Test
    void getAllMahasiswaReturnsListFromBackend() throws Exception {
        String responseJson = """
                {
                  "status": { "responseCode": 200, "responseMessage": "Success" },
                  "mahasiswaList": [
                    {
                      "nim": "2311510420",
                      "nama": "Agus Budi Hartoyo",
                      "jenisKelamin": "Laki-Laki",
                      "jurusan": "Teknik Informatika",
                      "alamat": "Jakarta Selatan"
                    }
                  ]
                }
                """;

        mockServer.expect(requestTo(BASE_URL + "/mahasiswa/getAll"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        MahasiswaResponse response = mahasiswaProcess.getAllMahasiswa();

        mockServer.verify();
        assertThat(response.getStatus().getResponseCode()).isEqualTo(200);
        assertThat(response.getMahasiswaList()).hasSize(1);
        assertThat(response.getMahasiswaList().get(0).getNim()).isEqualTo("2311510420");
    }

    @Test
    void saveMahasiswaPostsJsonAndReturnsStatus() throws Exception {
        Mahasiswa mahasiswa = new Mahasiswa(
                "1911501111", "Jerry", "Laki-Laki", "Teknik Informatika", "Indonesia, Tangerang");

        mockServer.expect(requestTo(BASE_URL + "/mahasiswa/add"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andRespond(withSuccess(
                        "{\"responseCode\":200,\"responseMessage\":\"Success\"}",
                        MediaType.APPLICATION_JSON));

        Status status = mahasiswaProcess.saveMahasiswa(mahasiswa);

        mockServer.verify();
        assertThat(status.getResponseCode()).isEqualTo(200);
        assertThat(status.getResponseMessage()).isEqualTo("Success");
    }

    @Test
    void saveMahasiswaThrowsServiceExceptionOnBackendBadRequest() {
        Mahasiswa mahasiswa = new Mahasiswa(
                "1911501111", "Jerry", "Laki-Laki", "Teknik Informatika", "Indonesia, Tangerang");

        mockServer.expect(requestTo(BASE_URL + "/mahasiswa/add"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withBadRequest()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"responseCode\":400,\"responseMessage\":\"NIM 1911501111 sudah terdaftar\"}"));

        assertThatThrownBy(() -> mahasiswaProcess.saveMahasiswa(mahasiswa))
                .isInstanceOf(ServiceException.class)
                .hasMessage("NIM 1911501111 sudah terdaftar");
        mockServer.verify();
    }

    @Test
    void updateMahasiswaPutsJsonAndReturnsStatus() throws Exception {
        Mahasiswa updated = new Mahasiswa(
                "1911501111", "Jerry Santoso", "Laki-Laki", "Sistem Informasi", "Tangerang");

        mockServer.expect(requestTo(BASE_URL + "/mahasiswa/update/1911501111"))
                .andExpect(method(HttpMethod.PUT))
                .andRespond(withSuccess(
                        "{\"responseCode\":200,\"responseMessage\":\"Success\"}",
                        MediaType.APPLICATION_JSON));

        Status status = mahasiswaProcess.updateMahasiswa("1911501111", updated);
        assertThat(status.getResponseCode()).isEqualTo(200);
        mockServer.verify();
    }

    @Test
    void deleteMahasiswaCallsDeleteEndpoint() throws Exception {
        mockServer.expect(requestTo(BASE_URL + "/mahasiswa/delete/1911501111"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withSuccess(
                        "{\"responseCode\":200,\"responseMessage\":\"Success\"}",
                        MediaType.APPLICATION_JSON));

        Status status = mahasiswaProcess.deleteMahasiswa("1911501111");
        assertThat(status.getResponseCode()).isEqualTo(200);
        mockServer.verify();
    }
}
