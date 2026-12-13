package com.srss.backend.base.model;

import java.util.ArrayList;
import java.util.List;

import com.srss.backend.entity.Patient;

public class PatientResponse {

    private Status status;
    private List<Patient> patient = new ArrayList<>();

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public List<Patient> getPatient() {
        return patient;
    }

    public void setPatient(List<Patient> patient) {
        this.patient = patient;
    }
}
