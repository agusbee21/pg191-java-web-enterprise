# PG191 — Pemrograman Java Web dan Enterprise

| Mahasiswa | NIM | Prodi | Fakultas | Semester |
|-----------|-----|-------|----------|----------|
| **Agus Budi Hartoyo** | `2311510420` | Teknik Informatika | FTI — Universitas Budi Luhur | Ganjil 2026/2027 |

---

## Peta Perkuliahan (Pertemuan 01 – 13)

```mermaid
flowchart LR
    subgraph G1["1 · Fondasi & ORM"]
        P01["01 · Catalog Produk"] --> P02["02 · Konsep FE & BE"]
        P02 --> P03["03 · Spring Framework"]
        P03 --> P04["04 · Framework ORM"]
    end

    subgraph G2["2 · Backend API, Testing & UTS"]
        P05["05 · API Mahasiswa"] --> P06["06 · API CRUD Lengkap"]
        P06 --> P07["07 · Unit Testing"]
        P07 --> P08["08 · UTS FamilyMart API"]
    end

    subgraph G3["3 · Web & Frontend Master"]
        P09["09 · HTML, CSS, JS"] --> P10["10 · Spring Web & Thymeleaf"]
        P10 --> P11["11 · Frontend Simpan & Ambil"]
        P11 --> P12["12 · Frontend Master CRUD"]
    end

    subgraph G4["4 · Transaksi"]
        P13["13 · API Transaksi KRS"]
    end

    P04 --> P05
    P06 --> P11
    P06 --> P13
    P08 -.-> P09
```

---

## Arsitektur Integrasi Frontend ↔ Backend

```mermaid
flowchart LR
    Browser["Browser / Postman"]
    FE["Frontend Spring Boot + Thymeleaf (:8080) — P10, P11, P12"]
    BE["Backend REST API (:8090) — P05, P06, P13"]
    DB[("MySQL / H2 Database")]

    Browser -->|"HTTP HTML / Form"| FE
    Browser -->|"HTTP JSON"| BE
    FE -->|"RestTemplate (JSON)"| BE
    BE -->|"Spring Data JPA / Hibernate"| DB
```

---

## Skema Relasi Transaksi KRS (Pertemuan 13)

```mermaid
erDiagram
    MAHASISWA {
        string nim PK
        string nama
        string alamat
        string jurusan
        string jenis_kelamin
    }
    DOSEN {
        string nip PK
        string nama
    }
    MATAKULIAH {
        string kode_matkul PK
        string nama
        int sks
        string nip_dosen FK
    }
    KRS {
        bigint id PK
        string nim FK
        string kode_matkul FK
        int semester
        string tahun_akademik
    }

    DOSEN ||--o{ MATAKULIAH : "mengampu"
    MAHASISWA ||--o{ KRS : "mengambil"
    MATAKULIAH ||--o{ KRS : "terdaftar di"
```

---

## Daftar Tugas & Quick Run

| # | Topik | Stack | Port | Folder |
|---|-------|-------|------|--------|
| **01** | Catalog Produk | Java 26, Maven | CLI | [`pertemuan-01-catalog-produk/`](pertemuan-01-catalog-produk/) |
| **02** | Konsep Frontend & Backend | Dokumen & Verifikasi | — | [`pertemuan-02-konsep-frontend-backend/`](pertemuan-02-konsep-frontend-backend/) |
| **03** | Pengenalan Spring Framework | Spring Boot, Java 17 | `9090` | [`pertemuan-03-spring-framework/`](pertemuan-03-spring-framework/) |
| **04** | Framework ORM (JDBC, MyBatis, JPA) | Spring Boot, H2 | `9091` | [`pertemuan-04-framework-orm/`](pertemuan-04-framework-orm/) |
| **05** | Backend REST API (Ambil & Simpan) | Spring Boot, JPA, MySQL/H2 | `8090` | [`pertemuan-05-membuat-backend/`](pertemuan-05-membuat-backend/) |
| **06** | Backend CRUD Lengkap (Ubah & Hapus) | Spring Boot, JPA, Postman | `8090` | [`pertemuan-06-membuat-backend-lanjutan/`](pertemuan-06-membuat-backend-lanjutan/) |
| **07** | Pengujian Unit/Kode | JUnit 5, Mockito | Test | [`pertemuan-07-pengujian-unit/`](pertemuan-07-pengujian-unit/) |
| **08** | **UTS — Backend API FamilyMart** | Spring Boot 4.2, JPA, MySQL/H2, JUnit 5 | `8080` | [`pertemuan-08-uts-familymart/`](pertemuan-08-uts-familymart/) |
| **09** | Pengenalan Web | HTML, CSS, JavaScript | `8000` | [`pertemuan-09-pengenalan-web/`](pertemuan-09-pengenalan-web/) |
| **10** | Spring Web & Thymeleaf | Spring Boot, Thymeleaf | `8080` | [`pertemuan-10-spring-web-thymeleaf/`](pertemuan-10-spring-web-thymeleaf/) |
| **11** | Frontend Simpan & Ambil Mahasiswa | Thymeleaf, RestTemplate | `8080` | [`pertemuan-11-membuat-frontend/`](pertemuan-11-membuat-frontend/) |
| **12** | Frontend Master CRUD Mahasiswa | Thymeleaf, RestTemplate | `8080` | [`pertemuan-12-membuat-frontend-master/`](pertemuan-12-membuat-frontend-master/) |
| **13** | Backend Transaksi KRS | Spring Boot, JPA Relasional | `8090` | [`pertemuan-13-membuat-backend-transaksi/`](pertemuan-13-membuat-backend-transaksi/) |

---

## Perintah Menjalankan (Ringkas)

```bash
# Backend API (P05 / P06 / P13) — port 8090 (H2 tanpa MySQL)
cd pertemuan-06-membuat-backend-lanjutan   # atau pertemuan-05 / pertemuan-13
mvn spring-boot:run -Dspring-boot.run.profiles=h2

# Frontend Thymeleaf (P10 / P11 / P12) — port 8080
cd pertemuan-12-membuat-frontend-master    # atau pertemuan-10 / pertemuan-11
mvn spring-boot:run

# Unit Test (P07)
cd pertemuan-07-pengujian-unit && mvn clean test

# UTS FamilyMart API (P08) — port 8080 & Unit Test (H2 tanpa MySQL)
cd pertemuan-08-uts-familymart
./mvnw test
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2

# Web Statis (P09) — port 8000
cd pertemuan-09-pengenalan-web && python3 -m http.server 8000
```

> Detail endpoint, kredensial MySQL via environment variable, koleksi Postman, dan hasil uji tersedia pada `README.md` masing-masing folder pertemuan.
