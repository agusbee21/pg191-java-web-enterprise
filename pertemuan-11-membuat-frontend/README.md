# Pertemuan 11 — Membuat Frontend (Simpan dan Ambil Data)

**Mata Kuliah:** Pemrograman Java Web dan Enterprise (PG191, 3 SKS)
**Nama:** Agus Budi Hartoyo
**NIM:** 2311510420
**Program Studi:** Teknik Informatika — Universitas Budi Luhur
**Semester:** Ganjil 2026/2027

Folder ini berisi implementasi lengkap **Pertemuan 11** (`com.srss_frontend`) menggunakan **Spring Boot**, **Thymeleaf**, **RestTemplate**, dan tampilan **Sneat Bootstrap Admin Layout**, mencakup:
1. **Tugas Mandiri — Master Mahasiswa (`/mahasiswa/`)**: terhubung langsung ke RESTful API Mahasiswa (Pertemuan 05 & 06) dengan validasi input NIM (tidak boleh huruf) dan Nama (tidak boleh angka), simpan data, daftar mahasiswa, detail, edit, dan hapus.
2. **Contoh Materi — Master Patient (`/patient/`)**: implementasi model, process (`PasienProcess`), controller (`PatientController`), dan view Thymeleaf sesuai slide 5–16.

---

## Arsitektur Aplikasi

| Lapisan | Komponen | Tugas |
|---------|----------|-------|
| **View** | `fragments/layout.html`, `mahasiswa/{showAll,add,detail,edit}.html`, `patient/{showAll,add}.html` | Sidebar Sneat (`Menu → MASTER → Mahasiswa / Patient`), form input, tabel data, toast notification, modal hapus |
| **Controller** | `MahasiswaController`, `PatientController`, `HomeController` | Menangani `GET`/`POST`, validasi input, redirect, dan flash message |
| **Process** | `MahasiswaProcess`, `PasienProcess` (`RestTemplate`) | Memanggil API backend HTTP JSON dan memetakan response / `ServiceException` |
| **Model** | `Status`, `Mahasiswa`, `MahasiswaResponse`, `Patient`, `PatientResponse` | POJO penampung data tanpa anotasi JPA sesuai kontrak JSON backend |
| **Backend API** | `pertemuan-05-membuat-backend` / `pertemuan-06-membuat-backend-lanjutan` | REST API Mahasiswa di `http://localhost:8090` |

---

## Struktur Project

```
pertemuan-11-membuat-frontend/
├── pom.xml                                        # com.srss_frontend:srss-frontend (Spring Boot 3.4.5, Java 17)
├── src/main/java/com/srss_frontend/
│   ├── SrssFrontendApplication.java
│   ├── config/RestTemplateConfig.java
│   ├── exception/ServiceException.java
│   ├── base/model/Status.java                     # responseCode, responseMessage
│   ├── mahasiswa/model/
│   │   ├── Mahasiswa.java                         # nim, nama, jenisKelamin, jurusan, alamat
│   │   └── MahasiswaResponse.java                 # status, mahasiswaList
│   ├── patient/model/
│   │   ├── Patient.java                           # contoh materi (slide 7)
│   │   └── PatientResponse.java                   # contoh materi (slide 8)
│   ├── process/
│   │   ├── MahasiswaProcess.java                  # RestTemplate ke /mahasiswa/*
│   │   └── PasienProcess.java                     # RestTemplate ke /patient/* (slide 13)
│   └── controller/
│       ├── HomeController.java                    # redirect / -> /mahasiswa/
│       ├── MahasiswaController.java               # Tugas Mandiri (/mahasiswa/*)
│       └── PatientController.java                 # Contoh Materi (/patient/*)
├── src/main/resources/
│   ├── application.properties                     # port 8080, backend URL 8090, session cookie mode
│   ├── static/assets/
│   │   ├── css/sneat.css                          # Sneat Admin layout (sidebar, navbar, card, form, table, toast, modal)
│   │   └── js/app.js                              # validasi real-time NIM/Nama, modal hapus, sidebar toggle
│   └── templates/
│       ├── fragments/layout.html                  # Fragment sidebar, navbar, toast
│       ├── mahasiswa/
│       │   ├── showAll.html                       # Halaman Daftar Mahasiswa
│       │   ├── add.html                           # Halaman Input Mahasiswa
│       │   ├── detail.html                        # Halaman Detail Mahasiswa
│       │   └── edit.html                          # Halaman Edit Mahasiswa
│       └── patient/
│           ├── showAll.html                       # Contoh Materi Daftar Patient
│           └── add.html                           # Contoh Materi Tambah Patient
├── src/test/java/com/srss_frontend/
│   ├── controller/
│   │   ├── MahasiswaControllerTest.java           # 8 unit test MockMvc
│   │   └── PatientControllerTest.java             # 2 unit test MockMvc
│   └── process/
│       ├── MahasiswaProcessTest.java              # 5 unit test MockRestServiceServer
│       └── PasienProcessTest.java                 # 2 unit test MockRestServiceServer
└── verifikasi/
    ├── 01-hasil-uji.txt                           # Hasil uji live end-to-end (12/12 lulus)
    ├── 02-halaman-input-mahasiswa.png             # Screenshot Halaman Input Mahasiswa
    └── 03-halaman-daftar-mahasiswa.png            # Screenshot Halaman Daftar Mahasiswa
```

---

## Kelengkapan Tugas Mandiri (Slide 18 & 19)

- **Model Mahasiswa**: `nim`, `nama`, `jenisKelamin`, `jurusan`, `alamat` (POJO tanpa anotasi JPA).
- **Controller Mahasiswa**:
  - `GET /mahasiswa/add` — menampilkan halaman input mahasiswa.
  - `POST /mahasiswa/add` — memvalidasi input, menyimpan data ke backend API melalui `RestTemplate`, lalu redirect ke `/mahasiswa/` dengan notifikasi toast.
  - `GET /mahasiswa/` — mengambil dan menampilkan seluruh data mahasiswa dari backend.
  - Dilengkapi juga `GET /mahasiswa/detail`, `GET/POST /mahasiswa/update`, dan `POST /mahasiswa/delete` agar tombol `Detail`, `Edit`, dan `Hapus` berfungsi penuh bersama backend Pertemuan 06.
- **Form Input Thymeleaf (`mahasiswa/add.html`)** — validasi ganda (client-side HTML5 + JavaScript real-time & server-side Controller):
  - **NIM**: `<input type="text">` — **tidak boleh huruf** (hanya angka `0-9`).
  - **Nama Mahasiswa**: `<input type="text">` — **tidak boleh angka** (tidak boleh memuat digit `0-9`).
  - **Jenis Kelamin**: radio button (`Laki-Laki`, `Perempuan`).
  - **Jurusan**: combo box (`<select>`) berisi daftar program studi.
  - **Alamat**: `<textarea>`.

---

## Cara Menjalankan

### 1. Jalankan Backend API Mahasiswa (Terminal 1)

```bash
cd pertemuan-06-membuat-backend-lanjutan
# Opsi H2 in-memory (tanpa MySQL):
mvn spring-boot:run -Dspring-boot.run.profiles=h2
# Atau opsi MySQL lokal:
# export MYSQL_USER=root MYSQL_PASSWORD=password_anda MYSQL_DB=pg191_mahasiswa
# mvn spring-boot:run
```

Pastikan backend berjalan di `http://localhost:8090`.

### 2. Jalankan Frontend (Terminal 2)

```bash
cd pertemuan-11-membuat-frontend
mvn clean package
mvn spring-boot:run
```

Buka di browser:
- **Daftar Mahasiswa:** `http://localhost:8080/mahasiswa/` (atau `http://localhost:8080/`)
- **Input Mahasiswa:** `http://localhost:8080/mahasiswa/add`
- **Contoh Materi Patient:** `http://localhost:8080/patient/` & `http://localhost:8080/patient/add`

---

## Hasil Pengujian & Bukti Tampilan

1. **Automated Unit Test (`mvn clean package`)**: **17/17 lulus** (`MahasiswaControllerTest` 8/8, `PatientControllerTest` 2/2, `MahasiswaProcessTest` 5/5, `PasienProcessTest` 2/2).
2. **Pengujian Live End-to-End** bersama backend Pertemuan 06 (profil H2): **12/12 skenario lulus** — detail di [`verifikasi/01-hasil-uji.txt`](verifikasi/01-hasil-uji.txt).

### Halaman Input Mahasiswa (`/mahasiswa/add`)

![Halaman Input Mahasiswa](verifikasi/02-halaman-input-mahasiswa.png)

### Halaman Daftar Mahasiswa (`/mahasiswa/`)

![Halaman Daftar Mahasiswa](verifikasi/03-halaman-daftar-mahasiswa.png)

---

## Referensi

- Firmansyah, D. (2022). *Pemrograman Web dengan Java Spring Boot dan Thymeleaf*. Bandung: Pustaka Media.
- Lestari, M. (2020). *Dasar-Dasar Pemrograman Web Menggunakan Spring dan Thymeleaf*. Yogyakarta: Deepublish.
- Maulana, I. (2020). *Implementasi CRUD di Java Spring Boot dan Thymeleaf*. Bandung: Informatika.
- Yuliana, S. (2021). *Spring Boot: Panduan Praktis Pengembangan Aplikasi Web*. Bandung: Informatika.
- Ardiansyah, A., Kurniasih, M., & Indra. *Java Enterprise Programming: Membangun Aplikasi Skala Besar dengan Teknologi Java Modern*. Deepublish Digital.
