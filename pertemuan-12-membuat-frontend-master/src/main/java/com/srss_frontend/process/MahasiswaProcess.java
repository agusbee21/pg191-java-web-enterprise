package com.srss_frontend.process;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.srss_frontend.base.model.Status;
import com.srss_frontend.exception.ServiceException;
import com.srss_frontend.mahasiswa.model.Mahasiswa;
import com.srss_frontend.mahasiswa.model.MahasiswaResponse;

@Component
public class MahasiswaProcess {

    private final RestTemplate restTemplate;
    private final String backendUrl;

    public MahasiswaProcess(
            RestTemplate restTemplate,
            @Value("${backend.mahasiswa.url:http://localhost:8090}") String backendUrl) {
        this.restTemplate = restTemplate;
        this.backendUrl = backendUrl;
    }

    public MahasiswaResponse getAllMahasiswa() throws Exception {
        MahasiswaResponse mahasiswaResponse = new MahasiswaResponse();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = backendUrl + "/mahasiswa/getAll";
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url);
        HttpEntity<?> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<MahasiswaResponse> response = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    entity,
                    MahasiswaResponse.class);
            if (response != null && response.getBody() != null) {
                MahasiswaResponse body = response.getBody();
                if (body.getStatus() != null && body.getStatus().getResponseCode() == 200) {
                    mahasiswaResponse = body;
                }
            }
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw new ServiceException(extractMahasiswaResponseError(he), he);
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }
        return mahasiswaResponse;
    }

    public Status saveMahasiswa(Mahasiswa mahasiswa) throws Exception {
        Status status = new Status();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = backendUrl + "/mahasiswa/add";
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url);
        HttpEntity<Mahasiswa> entity = new HttpEntity<>(mahasiswa, headers);

        try {
            ResponseEntity<Status> response = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.POST,
                    entity,
                    Status.class);
            if (response != null && response.getBody() != null) {
                if (response.getBody().getResponseCode() == 200) {
                    status = response.getBody();
                }
            }
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw new ServiceException(extractStatusError(he), he);
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }
        return status;
    }

    public Mahasiswa getMahasiswaByNim(String nim) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = backendUrl + "/mahasiswa/getByNim/{nim}";
        String uri = UriComponentsBuilder.fromUriString(url)
                .buildAndExpand(nim)
                .toUriString();
        HttpEntity<?> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<MahasiswaResponse> response = restTemplate.exchange(
                    uri,
                    HttpMethod.GET,
                    entity,
                    MahasiswaResponse.class);
            if (response != null && response.getBody() != null
                    && response.getBody().getMahasiswaList() != null
                    && !response.getBody().getMahasiswaList().isEmpty()) {
                return response.getBody().getMahasiswaList().get(0);
            }
            throw new ServiceException("Mahasiswa dengan NIM " + nim + " tidak ditemukan");
        } catch (ServiceException se) {
            throw se;
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw new ServiceException(extractMahasiswaResponseError(he), he);
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }
    }

    public Status updateMahasiswa(String nim, Mahasiswa mahasiswa) throws Exception {
        Status status = new Status();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = backendUrl + "/mahasiswa/update/{nim}";
        String uri = UriComponentsBuilder.fromUriString(url)
                .buildAndExpand(nim)
                .toUriString();
        HttpEntity<Mahasiswa> entity = new HttpEntity<>(mahasiswa, headers);

        try {
            ResponseEntity<Status> response = restTemplate.exchange(
                    uri,
                    HttpMethod.PUT,
                    entity,
                    Status.class);
            if (response != null && response.getBody() != null) {
                if (response.getBody().getResponseCode() == 200) {
                    status = response.getBody();
                }
            }
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw new ServiceException(extractStatusError(he), he);
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }
        return status;
    }

    public Status deleteMahasiswa(String nim) throws Exception {
        Status status = new Status();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = backendUrl + "/mahasiswa/delete/{nim}";
        String uri = UriComponentsBuilder.fromUriString(url)
                .buildAndExpand(nim)
                .toUriString();
        HttpEntity<?> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<Status> response = restTemplate.exchange(
                    uri,
                    HttpMethod.DELETE,
                    entity,
                    Status.class);
            if (response != null && response.getBody() != null) {
                if (response.getBody().getResponseCode() == 200) {
                    status = response.getBody();
                }
            }
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw new ServiceException(extractStatusError(he), he);
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }
        return status;
    }

    private String extractStatusError(HttpStatusCodeException he) {
        try {
            Status errorStatus = he.getResponseBodyAs(Status.class);
            if (errorStatus != null && errorStatus.getResponseMessage() != null
                    && !errorStatus.getResponseMessage().isBlank()) {
                return errorStatus.getResponseMessage();
            }
        } catch (Exception ignored) {
            // fallback ke pesan HTTP default
        }
        return he.getMessage();
    }

    private String extractMahasiswaResponseError(HttpStatusCodeException he) {
        try {
            MahasiswaResponse errorResponse = he.getResponseBodyAs(MahasiswaResponse.class);
            if (errorResponse != null && errorResponse.getStatus() != null
                    && errorResponse.getStatus().getResponseMessage() != null
                    && !errorResponse.getStatus().getResponseMessage().isBlank()) {
                return errorResponse.getStatus().getResponseMessage();
            }
        } catch (Exception ignored) {
            // fallback ke Status langsung atau pesan HTTP default
        }
        return extractStatusError(he);
    }
}
