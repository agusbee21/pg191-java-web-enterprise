package com.test.krs.master.model;

import java.util.List;

import com.test.krs.base.model.Status;
import com.test.krs.master.entity.Dosen;

public class DosenResponse {

    private Status status;
    private List<Dosen> dosen;

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public List<Dosen> getDosen() {
        return dosen;
    }

    public void setDosen(List<Dosen> dosen) {
        this.dosen = dosen;
    }
}
