package com.test.krs.master.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "matakuliah")
public class Matakuliah {

    @Id
    @Column(name = "kode_matkul", nullable = false)
    private String kodeMatkul;

    @Column(name = "nama", nullable = false)
    private String nama;

    @ManyToOne
    @JoinColumn(name = "nip_dosen", nullable = false)
    private Dosen dosen;

    @Column(name = "sks", nullable = false)
    private Integer sks;

    public Matakuliah() {
    }

    public Matakuliah(String kodeMatkul, String nama, Dosen dosen, Integer sks) {
        this.kodeMatkul = kodeMatkul;
        this.nama = nama;
        this.dosen = dosen;
        this.sks = sks;
    }

    public String getKodeMatkul() {
        return kodeMatkul;
    }

    public void setKodeMatkul(String kodeMatkul) {
        this.kodeMatkul = kodeMatkul;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public Dosen getDosen() {
        return dosen;
    }

    public void setDosen(Dosen dosen) {
        this.dosen = dosen;
    }

    public Integer getSks() {
        return sks;
    }

    public void setSks(Integer sks) {
        this.sks = sks;
    }
}
