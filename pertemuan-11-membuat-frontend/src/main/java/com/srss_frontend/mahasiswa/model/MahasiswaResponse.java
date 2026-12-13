package com.srss_frontend.mahasiswa.model;

import java.util.ArrayList;
import java.util.List;

import com.srss_frontend.base.model.Status;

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
