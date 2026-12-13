package com.test.krs.transaction.model;

import java.util.List;

import com.test.krs.base.model.Status;
import com.test.krs.transaction.entity.Krs;

public class KrsResponse {

    private Status status;
    private List<Krs> krs;

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public List<Krs> getKrs() {
        return krs;
    }

    public void setKrs(List<Krs> krs) {
        this.krs = krs;
    }
}
