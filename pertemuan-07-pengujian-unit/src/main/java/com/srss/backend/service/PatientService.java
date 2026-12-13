package com.srss.backend.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.srss.backend.entity.Patient;
import com.srss.backend.exception.ServiceException;
import com.srss.backend.repository.PatientRepository;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<Patient> getAllPatient() throws ServiceException {
        try {
            return patientRepository.findAll();
        } catch (Exception e) {
            throw new ServiceException("Failed to fetch patient list");
        }
    }

    public void savePatient(Patient patient) throws ServiceException {
        if (patient == null) {
            throw new ServiceException("Patient payload cannot be null");
        }
        if (patient.getPatientName() == null || patient.getPatientName().isBlank()) {
            throw new ServiceException("Patient name is required");
        }
        patientRepository.save(patient);
    }

    public void updatePatient(Long patientId, Patient patient) throws ServiceException {
        if (patientId == null || patientId <= 0) {
            throw new ServiceException("Invalid patient id");
        }
        if (patient == null) {
            throw new ServiceException("Patient payload cannot be null");
        }
        if (patient.getPatientName() == null || patient.getPatientName().isBlank()) {
            throw new ServiceException("Patient name is required");
        }

        try {
            Patient existingPatient = patientRepository.findById(patientId).get();

            patient.setPatientId(existingPatient.getPatientId());
            patient.setPatientNumber(existingPatient.getPatientNumber());
            patientRepository.save(patient);
        } catch (NoSuchElementException e) {
            throw new ServiceException("Patient with id " + patientId + " not found");
        }
    }

    public void deletePatientById(Long id) throws ServiceException {
        if (id == null || id <= 0) {
            throw new ServiceException("Invalid patient id");
        }
        if (!patientRepository.existsById(id)) {
            throw new ServiceException("Patient with id " + id + " not found");
        }
        patientRepository.deleteById(id);
    }
}
