# Pertemuan 13 — Membuat Backend Transaksi (RESTful API KRS)

**Mata Kuliah:** Pemrograman Java Web dan Enterprise (PG191, 3 SKS)
**Nama:** Agus Budi Hartoyo
**NIM:** 2311510420
**Program Studi:** Teknik Informatika — Universitas Budi Luhur
**Semester:** Ganjil 2026/2027

Folder ini berisi implementasi **Tugas Mandiri Pertemuan 13**: **RESTful API Transaksi KRS** menggunakan **Spring Boot**, **Spring Data JPA / Hibernate** dengan relasi `@ManyToOne` & `@JoinColumn`, validasi relasional pada lapisan Service, serta koleksi pengujian **Postman**.

---

## Teknologi

- Java 17
- Spring Boot 3.4.5 (Spring Web + Spring Data JPA / Hibernate)
- MySQL lokal (konfigurasi utama)
- H2 in-memory (profil alternatif untuk pengujian tanpa MySQL)
- JUnit 5 + Spring MockMvc (pengujian integrasi otomatis)
- Postman (koleksi siap impor tersedia di `postman/`)

---

## Model & Relasi Entitas

| Entitas | Tabel | Atribut & Relasi |
|---------|-------|------------------|
| **Mahasiswa** (Master) | `mahasiswa` | `nim` (PK), `nama`, `alamat`, `jurusan`, `jenis_kelamin` |
| **Dosen** (Master) | `dosen` | `nip` (PK), `nama` |
| **Matakuliah** (Master) | `matakuliah` | `kode_matkul` (PK), `nama`, `sks`, `@ManyToOne` `dosen` (`@JoinColumn(name = "nip_dosen")`) |
| **KRS** (Transaksi) | `krs` | `id` (PK, auto-increment), `@ManyToOne` `mahasiswa` (`@JoinColumn(name = "nim")`), `@ManyToOne` `matakuliah` (`@JoinColumn(name = "kode_matkul")`), `semester`, `tahun_akademik` |

Saat aplikasi dijalankan pertama kali pada database kosong, `DataInitializer` otomatis mengisi data master contoh (sesuai contoh slide 22):
- **Dosen**: `198501012010121001` (`Dr. Ahmad Susanto, M.Kom`), `198703152012012002` (`Dr. Dewi Lestari, M.T.`)
- **Matakuliah**: `IF101` (`Pemrograman Dasar`, 3 SKS), `PG191` (`Pemrograman Java Web dan Enterprise`, 3 SKS)
- **Mahasiswa**: `2021001` (`Ahmad Rizki`), `2311510420` (`Agus Budi Hartoyo`)

---

## Struktur Project

```
pertemuan-13-membuat-backend-transaksi/
├── pom.xml
├── postman/
│   └── PG191-Pertemuan-13-KRS.postman_collection.json
├── src/main/java/com/test/krs/
│   ├── KrsBackendApplication.java
│   ├── config/DataInitializer.java                  # Seed data master awal jika kosong
│   ├── exception/ServiceException.java
│   ├── base/model/Status.java                       # responseCode, responseMessage
│   ├── master/
│   │   ├── entity/{Mahasiswa,Dosen,Matakuliah}.java
│   │   ├── model/{Mahasiswa,Dosen,Matakuliah}Response.java
│   │   ├── repository/{Mahasiswa,Dosen,Matakuliah}Repository.java
│   │   ├── service/{Mahasiswa,Dosen,Matakuliah}Service.java
│   │   └── controller/{Mahasiswa,Dosen,Matakuliah}Controller.java
│   └── transaction/
│       ├── entity/Krs.java                          # id, mahasiswa(nim), matakuliah(kode_matkul), semester, tahun_akademik
│       ├── model/KrsResponse.java                   # status, krs
│       ├── repository/KrsRepository.java
│       ├── service/KrsService.java                  # validasi relasi Mahasiswa & Matakuliah + CRUD
│       └── controller/KrsController.java            # GET/POST/PUT/DELETE /krs/*
├── src/main/resources/
│   ├── application.properties                       # MySQL (env var), port 8090
│   └── application-h2.properties                    # H2 in-memory
├── src/test/java/com/test/krs/transaction/
│   └── KrsControllerTest.java                       # 4 integration test CRUD & validasi relasional
└── verifikasi/
    ├── 01-hasil-uji.txt                             # Hasil uji live seluruh endpoint (11/11 lulus)
    └── 02-h2-berjalan.txt                           # Log aplikasi & SQL Hibernate (DDL + INSERT/UPDATE/DELETE)
```

---

## Daftar Endpoint RESTful API

### Transaksi KRS (`/krs`)

| Fitur | Metode | Endpoint | Response |
|-------|--------|----------|----------|
| Tambah data KRS | `POST` | `/krs/add` | `Status` |
| Tampil semua KRS | `GET` | `/krs/getAll` | `KrsResponse` |
| Tampil KRS berdasarkan ID (query) | `GET` | `/krs/getById?id={id}` | `KrsResponse` |
| Tampil KRS berdasarkan ID (path) | `GET` | `/krs/getById/{id}` | `KrsResponse` |
| Ubah KRS berdasarkan ID | `PUT` | `/krs/update/{id}` | `Status` |
| Hapus KRS berdasarkan ID | `DELETE` | `/krs/delete/{id}` *(alias `/krs/deleteById/{id}`)* | `Status` |

### Master Pendukung

- **Mahasiswa (`/mahasiswa`)**: `GET /getAll`, `GET /getByNim?nim=...`, `POST /add`, `PUT /update/{nim}`, `DELETE /delete/{nim}`
- **Dosen (`/dosen`)**: `GET /getAll`, `GET /getByNip?nip=...`, `POST /add`, `PUT /update/{nip}`, `DELETE /delete/{nip}`
- **Matakuliah (`/matakuliah`)**: `GET /getAll`, `GET /getByKode?kodeMatkul=...`, `POST /add`, `PUT /update/{kodeMatkul}`, `DELETE /delete/{kodeMatkul}`

---

## Cara Menjalankan

### Opsi 1 — H2 in-memory (tanpa perlu MySQL, langsung siap uji di Postman)

```bash
cd pertemuan-13-membuat-backend-transaksi
mvn clean package
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

### Opsi 2 — MySQL lokal

```bash
cd pertemuan-13-membuat-backend-transaksi
export MYSQL_USER=root
export MYSQL_PASSWORD=password_mysql_anda
export MYSQL_DB=pg191_krs
mvn clean package
mvn spring-boot:run
```

Server berjalan di `http://localhost:8090` (sama untuk kedua opsi).

---

## Pengujian dengan Postman

1. Jalankan server (`mvn spring-boot:run -Dspring-boot.run.profiles=h2` atau MySQL).
2. Buka **Postman** → **Import** → pilih [`postman/PG191-Pertemuan-13-KRS.postman_collection.json`](postman/PG191-Pertemuan-13-KRS.postman_collection.json).
3. Variabel koleksi `{{url-local}}` sudah diset ke `http://localhost:8090`.
4. Jalankan request berurutan **1 s.d. 6**:
   1. `POST {{url-local}}/krs/add` → `200 OK` (`Success`)
   2. `GET {{url-local}}/krs/getAll` → `200 OK` (menampilkan KRS beserta objek bersarang `mahasiswa`, `matakuliah`, `dosen`)
   3. `GET {{url-local}}/krs/getById?id=1` → `200 OK`
   4. `PUT {{url-local}}/krs/update/1` → `200 OK` (`tahunAkademik` diubah ke `2025/2026`)
   5. `DELETE {{url-local}}/krs/delete/1` → `200 OK`
   6. `GET {{url-local}}/krs/getById?id=1` → `400 Bad Request` (`"KRS with ID 1 not found"`, `"krs": null`)

---

## Hasil Pengujian

1. **Automated Integration Test (`mvn clean package`)**: `KrsControllerTest` — **4/4 lulus** (siklus CRUD KRS lengkap, validasi NIM/kode matakuliah tidak ditemukan `400`, update/delete ID tidak ada `400`, dan endpoint master).
2. **Pengujian Live Server (profil H2)**: **11/11 lulus** — output lengkap: [`verifikasi/01-hasil-uji.txt`](verifikasi/01-hasil-uji.txt) dan log Hibernate SQL: [`verifikasi/02-h2-berjalan.txt`](verifikasi/02-h2-berjalan.txt).

---

## Referensi

- Aditya, H. (2022). *Membangun Aplikasi Enterprise dengan Java dan Spring Data JPA*. Jakarta: Gramedia.
- Hasan, A. (2022). *Membuat REST API dengan Spring Boot dan MySQL*. Yogyakarta: Deepublish.
- Hartono, Y. (2021). *Membuat CRUD Menggunakan Spring Boot dan JPA*. Jakarta: Elex Media Komputindo.
- Mahendra, R. (2020). *Pemrograman Backend dengan Java Spring Boot*. Jakarta: Elex Media Komputindo.
- Santosa, E. (2020). *Tutorial Praktis Postman untuk Pengujian REST API*. Jakarta: Elex Media Komputindo.
- Wibowo, S. (2021). *Dasar-dasar JSON dan Implementasi dalam REST API*. Yogyakarta: Andi Publisher.
- Ardiansyah, A., Kurniasih, M., & Indra. *Java Enterprise Programming: Membangun Aplikasi Skala Besar dengan Teknologi Java Modern*. Deepublish Digital.
