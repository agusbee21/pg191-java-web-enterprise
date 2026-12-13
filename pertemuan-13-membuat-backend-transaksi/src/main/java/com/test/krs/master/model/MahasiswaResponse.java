package com.test.krs.master.model;

import java.util.List;

import com.test.krs.base.model.Status;
import com.test.krs.master.entity.Mahasiswa;

public class MahasiswaResponse {

    private Status status;
    private List<Mahasiswa> mahasiswa;

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public List<Mahasiswa> getMahasiswa() {
        return mahasiswa;
    }

    public void setMahasiswa(List<Mahasiswa> mahasiswa) {
        this.mahasiswa = mahasiswa;
    }
}
