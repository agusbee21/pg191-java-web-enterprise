package com.srss.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.srss.backend.base.model.PatientResponse;
import com.srss.backend.base.model.Status;
import com.srss.backend.entity.Patient;
import com.srss.backend.exception.ServiceException;
import com.srss.backend.service.PatientService;

@ExtendWith(MockitoExtension.class)
class PatientControllerTest {

    @Mock
    private PatientService patientService;

    @InjectMocks
    private PatientController patientController;

    private Patient samplePatient;

    @BeforeEach
    void setUp() {
        samplePatient = new Patient();
        samplePatient.setPatientId(1L);
        samplePatient.setPatientNumber("PAT-001");
        samplePatient.setPatientName("John Doe");
        samplePatient.setGender("L");
        samplePatient.setPhoneNumber("081234567890");
        samplePatient.setCategory("Umum");
        samplePatient.setAddress("Jl. Budi Luhur No. 1");
        samplePatient.setDateOfBirth("2001-05-19");
    }

    @Test
    void testGetAllPatient() {
        // Arrange
        List<Patient> patients = Arrays.asList(samplePatient);
        when(patientService.getAllPatient()).thenReturn(patients);

        // Act
        ResponseEntity<?> response = (ResponseEntity<?>) patientController.getAllPatient();
        PatientResponse patientResponse = (PatientResponse) response.getBody();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(patientResponse);
        assertEquals(1, patientResponse.getPatient().size());
        assertEquals("John Doe", patientResponse.getPatient().get(0).getPatientName());
    }

    @Test
    void testAddPatient() {
        // Arrange
        doNothing().when(patientService).savePatient(any(Patient.class));

        // Act
        ResponseEntity<?> response = (ResponseEntity<?>) patientController.addPatient(samplePatient);
        Status status = (Status) response.getBody();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(status);
        assertEquals("Success", status.getResponseMessage());
    }

    @Test
    void testUpdatePatient() {
        // Arrange
        doNothing().when(patientService).updatePatient(eq(1L), any(Patient.class));

        // Act
        ResponseEntity<?> response = (ResponseEntity<?>) patientController.updatePatient(1L, samplePatient);
        Status status = (Status) response.getBody();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(status);
        assertEquals("Success", status.getResponseMessage());
    }

    @Test
    void testDeletePatientById() {
        // Arrange
        doNothing().when(patientService).deletePatientById(1L);

        // Act
        ResponseEntity<?> response = (ResponseEntity<?>) patientController.deletePatientById(1L);
        Status status = (Status) response.getBody();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(status);
        assertEquals("Success", status.getResponseMessage());
    }

    @Test
    void testUpdatePatientNotFound() {
        // Arrange
        doThrow(new ServiceException("Patient with id 99 not found"))
                .when(patientService).updatePatient(eq(99L), any(Patient.class));

        // Act
        ResponseEntity<?> response = (ResponseEntity<?>) patientController.updatePatient(99L, samplePatient);
        Status status = (Status) response.getBody();

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(status);
        assertEquals("Patient with id 99 not found", status.getResponseMessage());
    }

    @Test
    void testUpdatePatientUnexpectedErrorReturns500() {
        // Arrange: skenario ekstrem kegagalan sistem/database tak terduga
        doThrow(new RuntimeException("Database connection lost"))
                .when(patientService).updatePatient(eq(1L), any(Patient.class));

        // Act
        ResponseEntity<?> response = (ResponseEntity<?>) patientController.updatePatient(1L, samplePatient);
        Status status = (Status) response.getBody();

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(status);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), status.getResponseCode());
        assertEquals("We are having server's problem. Sorry for this inconvenience", status.getResponseMessage());
    }
}
