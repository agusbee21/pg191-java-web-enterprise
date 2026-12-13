package com.srss.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.srss.backend.entity.Patient;
import com.srss.backend.exception.ServiceException;
import com.srss.backend.repository.PatientRepository;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService;

    private Patient existingPatient;
    private Patient updatedPayload;

    @BeforeEach
    void setUp() {
        existingPatient = new Patient();
        existingPatient.setPatientId(1L);
        existingPatient.setPatientNumber("PAT-001");
        existingPatient.setPatientName("John Doe");
        existingPatient.setGender("L");
        existingPatient.setPhoneNumber("081234567890");
        existingPatient.setCategory("Umum");
        existingPatient.setAddress("Jl. Budi Luhur No. 1");
        existingPatient.setDateOfBirth("2001-05-19");

        updatedPayload = new Patient();
        updatedPayload.setPatientId(999L); // Harus ditimpa kembali oleh ID lama
        updatedPayload.setPatientNumber("PAT-HACK"); // Harus ditimpa kembali oleh nomor pasien lama
        updatedPayload.setPatientName("Ryan Updated");
        updatedPayload.setGender("L");
        updatedPayload.setPhoneNumber("089999999999");
        updatedPayload.setCategory("BPJS");
        updatedPayload.setAddress("Jl. Ciledug Raya No. 99");
        updatedPayload.setDateOfBirth("2001-05-19");
    }

    @Test
    void testGetAllPatient() {
        // Arrange
        when(patientRepository.findAll()).thenReturn(Arrays.asList(existingPatient));

        // Act
        List<Patient> result = patientService.getAllPatient();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getPatientName());
        verify(patientRepository, times(1)).findAll();
    }

    @Test
    void testGetAllPatientEmpty() {
        // Arrange
        when(patientRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<Patient> result = patientService.getAllPatient();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(patientRepository, times(1)).findAll();
    }

    @Test
    void testSavePatientSuccess() {
        // Arrange
        when(patientRepository.save(any(Patient.class))).thenReturn(existingPatient);

        // Act
        patientService.savePatient(existingPatient);

        // Assert
        verify(patientRepository, times(1)).save(existingPatient);
    }

    @Test
    void testSavePatientBlankNameThrowsServiceException() {
        // Arrange
        Patient invalidPatient = new Patient();
        invalidPatient.setPatientName("   ");

        // Act & Assert
        ServiceException ex = assertThrows(ServiceException.class,
                () -> patientService.savePatient(invalidPatient));
        assertEquals("Patient name is required", ex.getMessage());
        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void testUpdatePatientSuccessPreservesIdAndPatientNumber() {
        // Arrange
        when(patientRepository.findById(1L)).thenReturn(Optional.of(existingPatient));
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        patientService.updatePatient(1L, updatedPayload);

        // Assert
        ArgumentCaptor<Patient> captor = ArgumentCaptor.forClass(Patient.class);
        verify(patientRepository, times(1)).findById(1L);
        verify(patientRepository, times(1)).save(captor.capture());

        Patient saved = captor.getValue();
        assertEquals(1L, saved.getPatientId());
        assertEquals("PAT-001", saved.getPatientNumber());
        assertEquals("Ryan Updated", saved.getPatientName());
        assertEquals("BPJS", saved.getCategory());
    }

    @Test
    void testUpdatePatientNotFoundThrowsServiceException() {
        // Arrange
        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        ServiceException ex = assertThrows(ServiceException.class,
                () -> patientService.updatePatient(99L, updatedPayload));
        assertEquals("Patient with id 99 not found", ex.getMessage());
        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void testUpdatePatientNullPayloadThrowsServiceException() {
        // Arrange, Act & Assert (skenario ekstrem 1: payload null)
        ServiceException ex = assertThrows(ServiceException.class,
                () -> patientService.updatePatient(1L, null));
        assertEquals("Patient payload cannot be null", ex.getMessage());
        verify(patientRepository, never()).findById(any());
        verify(patientRepository, never()).save(any());
    }

    @Test
    void testUpdatePatientInvalidIdThrowsServiceException() {
        // Arrange, Act & Assert (skenario ekstrem 2: ID negatif / tidak valid)
        ServiceException ex = assertThrows(ServiceException.class,
                () -> patientService.updatePatient(-5L, updatedPayload));
        assertEquals("Invalid patient id", ex.getMessage());
        verify(patientRepository, never()).findById(any());
        verify(patientRepository, never()).save(any());
    }

    @Test
    void testUpdatePatientBlankNameThrowsServiceException() {
        // Arrange
        updatedPayload.setPatientName("");

        // Act & Assert (skenario ekstrem: field wajib nama kosong)
        ServiceException ex = assertThrows(ServiceException.class,
                () -> patientService.updatePatient(1L, updatedPayload));
        assertEquals("Patient name is required", ex.getMessage());
        verify(patientRepository, never()).findById(any());
        verify(patientRepository, never()).save(any());
    }

    @Test
    void testDeletePatientByIdSuccess() {
        // Arrange
        when(patientRepository.existsById(1L)).thenReturn(true);
        doNothing().when(patientRepository).deleteById(1L);

        // Act
        patientService.deletePatientById(1L);

        // Assert
        verify(patientRepository, times(1)).existsById(1L);
        verify(patientRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeletePatientByIdNotFoundThrowsServiceException() {
        // Arrange
        when(patientRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        ServiceException ex = assertThrows(ServiceException.class,
                () -> patientService.deletePatientById(99L));
        assertEquals("Patient with id 99 not found", ex.getMessage());
        verify(patientRepository, never()).deleteById(any());
    }
}
