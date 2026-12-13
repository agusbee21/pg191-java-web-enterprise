package com.srss.backend.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.srss.backend.base.model.PatientResponse;
import com.srss.backend.base.model.Status;
import com.srss.backend.entity.Patient;
import com.srss.backend.exception.ServiceException;
import com.srss.backend.service.PatientService;

@RestController
@RequestMapping("/patient")
public class PatientController {

    private static final Logger log = LoggerFactory.getLogger(PatientController.class);

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping(value = "/getAll")
    public HttpEntity<PatientResponse> getAllPatient() {
        Status status = new Status();
        PatientResponse response = new PatientResponse();
        HttpStatus httpStatus;
        try {
            response.setPatient(patientService.getAllPatient());
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            log.error("Unexpected error: {}", e.getMessage());
        }
        response.setStatus(status);
        return new ResponseEntity<>(response, httpStatus);
    }

    @PostMapping(value = "/add")
    public HttpEntity<Status> addPatient(@RequestBody Patient patient) {
        Status status = new Status();
        HttpStatus httpStatus;
        try {
            patientService.savePatient(patient);
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            log.error("Unexpected error: {}", e.getMessage());
        }
        return new ResponseEntity<>(status, httpStatus);
    }

    @PutMapping(value = "/update/{patientId}")
    public HttpEntity<Status> updatePatient(@PathVariable Long patientId, @RequestBody Patient patient) {
        Status status = new Status();
        HttpStatus httpStatus;
        try {
            patientService.updatePatient(patientId, patient);
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            log.error("Unexpected error: {}", e.getMessage());
        }
        return new ResponseEntity<>(status, httpStatus);
    }

    @DeleteMapping(value = "/deleteById/{patientId}")
    public HttpEntity<Status> deletePatientById(@PathVariable Long patientId) {
        Status status = new Status();
        HttpStatus httpStatus;
        try {
            patientService.deletePatientById(patientId);
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            log.error("Unexpected error: {}", e.getMessage());
        }
        return new ResponseEntity<>(status, httpStatus);
    }
}
