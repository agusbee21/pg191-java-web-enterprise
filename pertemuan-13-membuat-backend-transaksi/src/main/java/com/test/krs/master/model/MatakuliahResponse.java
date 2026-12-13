package com.test.krs.master.model;

import java.util.List;

import com.test.krs.base.model.Status;
import com.test.krs.master.entity.Matakuliah;

public class MatakuliahResponse {

    private Status status;
    private List<Matakuliah> matakuliah;

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public List<Matakuliah> getMatakuliah() {
        return matakuliah;
    }

    public void setMatakuliah(List<Matakuliah> matakuliah) {
        this.matakuliah = matakuliah;
    }
}
