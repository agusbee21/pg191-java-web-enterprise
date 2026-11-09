package com.test.model;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Employee {
    @Value("${employee.divisi:IT}")
    private String divisi;

    @Value("${employee.nama:Name Programmer}")
    private String nama;

    @Value("${employee.nik:87654321}")
    private String nik;

    @Value("${employee.subDivisi:Programmer}")
    private String subDivisi;

    public String getDivisi() {
        return divisi;
    }

    public void setDivisi(String divisi) {
        this.divisi = divisi;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNik() {
        return nik;
    }

    public void setNik(String nik) {
        this.nik = nik;
    }

    public String getSubDivisi() {
        return subDivisi;
    }

    public void setSubDivisi(String subDivisi) {
        this.subDivisi = subDivisi;
    }
}
