package com.test.krs.transaction.entity;

import com.test.krs.master.entity.Mahasiswa;
import com.test.krs.master.entity.Matakuliah;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "krs")
public class Krs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "nim", nullable = false)
    private Mahasiswa mahasiswa;

    @ManyToOne
    @JoinColumn(name = "kode_matkul", nullable = false)
    private Matakuliah matakuliah;

    @Column(name = "semester", nullable = false)
    private Integer semester;

    @Column(name = "tahun_akademik", nullable = false)
    private String tahunAkademik;

    public Krs() {
    }

    public Krs(Mahasiswa mahasiswa, Matakuliah matakuliah, Integer semester, String tahunAkademik) {
        this.mahasiswa = mahasiswa;
        this.matakuliah = matakuliah;
        this.semester = semester;
        this.tahunAkademik = tahunAkademik;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Mahasiswa getMahasiswa() {
        return mahasiswa;
    }

    public void setMahasiswa(Mahasiswa mahasiswa) {
        this.mahasiswa = mahasiswa;
    }

    public Matakuliah getMatakuliah() {
        return matakuliah;
    }

    public void setMatakuliah(Matakuliah matakuliah) {
        this.matakuliah = matakuliah;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public String getTahunAkademik() {
        return tahunAkademik;
    }

    public void setTahunAkademik(String tahunAkademik) {
        this.tahunAkademik = tahunAkademik;
    }
}
