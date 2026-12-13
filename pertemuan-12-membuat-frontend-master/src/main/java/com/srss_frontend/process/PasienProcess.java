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
import com.srss_frontend.patient.model.Patient;
import com.srss_frontend.patient.model.PatientResponse;

@Component
public class PasienProcess {

    private final RestTemplate restTemplate;
    private final String srssUrl;

    public PasienProcess(
            RestTemplate restTemplate,
            @Value("${srss.backend.url:http://localhost:8090}") String srssUrl) {
        this.restTemplate = restTemplate;
        this.srssUrl = srssUrl;
    }

    public PatientResponse getAllPatient() throws Exception {
        PatientResponse patientResponse = new PatientResponse();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = srssUrl + "/patient/getAll";
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url);
        HttpEntity<?> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<PatientResponse> response = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    entity,
                    PatientResponse.class);
            if (response != null && response.getBody() != null) {
                PatientResponse body = response.getBody();
                if (body.getStatus() != null && body.getStatus().getResponseCode() == 200) {
                    patientResponse = body;
                }
            }
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw new ServiceException(extractError(he), he);
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }
        return patientResponse;
    }

    public PatientResponse getPatientById(Long idPatient) throws Exception {
        PatientResponse patientResponse = new PatientResponse();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = srssUrl + "/patient/getById";
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url)
                .queryParam("patientId", idPatient);
        HttpEntity<?> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<PatientResponse> response = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    entity,
                    PatientResponse.class);
            if (response != null && response.getBody() != null) {
                PatientResponse body = response.getBody();
                if (body.getStatus() != null && body.getStatus().getResponseCode() == 200) {
                    patientResponse = body;
                }
            }
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw new ServiceException(extractError(he), he);
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }
        return patientResponse;
    }

    public Status savePatient(Patient patient) throws Exception {
        Status status = new Status();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = srssUrl + "/patient/add";
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url);
        HttpEntity<Patient> entity = new HttpEntity<>(patient, headers);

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
            throw new ServiceException(extractError(he), he);
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }
        return status;
    }

    public Status updatePatient(Patient patient) throws Exception {
        Status status = new Status();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = srssUrl + "/patient/update/" + patient.getPatientId();
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url);
        HttpEntity<Patient> entity = new HttpEntity<>(patient, headers);

        try {
            ResponseEntity<Status> response = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.PUT,
                    entity,
                    Status.class);
            if (response != null && response.getBody() != null) {
                if (response.getBody().getResponseCode() == 200) {
                    status = response.getBody();
                }
            }
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw new ServiceException(extractError(he), he);
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }
        return status;
    }

    public Status deletePatientById(Long patientId) throws Exception {
        Status status = new Status();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = srssUrl + "/patient/deleteById/" + patientId;
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url);
        HttpEntity<?> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<Status> response = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.DELETE,
                    entity,
                    Status.class);
            if (response != null && response.getBody() != null) {
                if (response.getBody().getResponseCode() == 200) {
                    status = response.getBody();
                }
            }
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw new ServiceException(extractError(he), he);
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }
        return status;
    }

    private String extractError(HttpStatusCodeException he) {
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
}
