package com.test.mahasiswa.model;

import java.util.ArrayList;
import java.util.List;

import com.test.mahasiswa.entity.Mahasiswa;

public class MahasiswaResponse {

    private Status status;

    private List<Mahasiswa> mahasiswaList = new ArrayList<>();

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public List<Mahasiswa> getMahasiswaList() {
        return mahasiswaList;
    }

    public void setMahasiswaList(List<Mahasiswa> mahasiswaList) {
        this.mahasiswaList = mahasiswaList;
    }
}
