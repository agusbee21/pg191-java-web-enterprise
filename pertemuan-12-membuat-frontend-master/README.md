# Pertemuan 12 — Membuat Frontend Master (Ubah dan Hapus Data)

**Mata Kuliah:** Pemrograman Java Web dan Enterprise (PG191, 3 SKS)
**Nama:** Agus Budi Hartoyo
**NIM:** 2311510420
**Program Studi:** Teknik Informatika — Universitas Budi Luhur
**Semester:** Ganjil 2026/2027

Folder ini merupakan pengembangan aplikasi frontend dari **Pertemuan 11** (`com.srss_frontend`) menggunakan **Spring Boot**, **Thymeleaf**, **RestTemplate**, dan tampilan **Sneat Bootstrap Admin Layout** untuk melengkapi fitur **Detail, Ubah (Update), dan Hapus (Delete)** beserta konfirmasi modal dan notifikasi `RedirectAttributes`:

1. **Tugas Mandiri — Master Mahasiswa (`/mahasiswa/`)**: terhubung penuh ke RESTful API Mahasiswa (`pertemuan-06-membuat-backend-lanjutan`) untuk menampilkan daftar mahasiswa, detail berdasarkan NIM, form edit dengan data otomatis terisi, serta modal konfirmasi hapus dengan notifikasi berhasil/gagal dan redirect otomatis.
2. **Contoh Materi — Master Patient (`/patient/`)**: implementasi lengkap `getPatientById`, `updatePatient`, `deletePatientById` pada `PasienProcess`, endpoint `GET/POST /patient/update`, `POST /patient/delete`, `GET /patient/detail`, form `patient/edit.html`, dan modal konfirmasi hapus sesuai slide 5–16.

---

## Alur Fitur Ubah, Detail, dan Hapus

### Master Mahasiswa (Tugas Mandiri)

| Aksi | Frontend (`MahasiswaController`) | Process ke Backend (`MahasiswaProcess`) |
|------|----------------------------------|-----------------------------------------|
| Daftar mahasiswa | `GET /mahasiswa/` | `getAllMahasiswa()` → `GET /mahasiswa/getAll` |
| Detail mahasiswa berdasarkan NIM | `GET /mahasiswa/detail?nim=...` atau `GET /mahasiswa/detail/{nim}` | `getMahasiswaByNim(nim)` → `GET /mahasiswa/getByNim/{nim}` |
| Buka form edit | `GET /mahasiswa/update?nim=...` atau `GET /mahasiswa/update/{nim}` | `getMahasiswaByNim(nim)` → `GET /mahasiswa/getByNim/{nim}` |
| Simpan perubahan | `POST /mahasiswa/update` | `updateMahasiswa(nim, mahasiswa)` → `PUT /mahasiswa/update/{nim}` |
| Hapus data (dari modal konfirmasi) | `POST /mahasiswa/delete` | `deleteMahasiswa(nim)` → `DELETE /mahasiswa/delete/{nim}` |

### Master Patient (Contoh Materi Slide 5–16)

| Aksi | Frontend (`PatientController`) | Process ke Backend (`PasienProcess`) |
|------|--------------------------------|--------------------------------------|
| Buka form edit | `GET /patient/update?id=...` | `getPatientById(id)` → `GET /patient/getById?patientId=...` |
| Simpan perubahan | `POST /patient/update` | `updatePatient(patient)` → `PUT /patient/update/{id}` |
| Hapus data (dari modal konfirmasi) | `POST /patient/delete` | `deletePatientById(id)` → `DELETE /patient/deleteById/{id}` |

Setelah proses ubah atau hapus selesai, controller mengirim flash attribute `toastMessage` & `toastType` (`success` / `failed`) melalui `RedirectAttributes` dan melakukan redirect otomatis ke halaman daftar.

---

## Struktur Project

```
pertemuan-12-membuat-frontend-master/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/srss_frontend/
    │   │   ├── SrssFrontendApplication.java
    │   │   ├── config/RestTemplateConfig.java
    │   │   ├── exception/ServiceException.java
    │   │   ├── base/model/Status.java
    │   │   ├── mahasiswa/model/{Mahasiswa,MahasiswaResponse}.java
    │   │   ├── patient/model/{Patient,PatientResponse}.java
    │   │   ├── process/
    │   │   │   ├── MahasiswaProcess.java          # GET all, GET by NIM, POST, PUT, DELETE
    │   │   │   └── PasienProcess.java             # GET all, GET by ID, POST, PUT, DELETE
    │   │   └── controller/
    │   │       ├── HomeController.java            # redirect / -> /mahasiswa/
    │   │       ├── MahasiswaController.java       # Tugas Mandiri (/mahasiswa/*)
    │   │       └── PatientController.java         # Contoh Materi (/patient/*)
    │   └── resources/
    │       ├── application.properties
    │       ├── static/assets/
    │       │   ├── css/sneat.css                  # Sneat layout, form disabled/readonly, modal
    │       │   └── js/app.js                      # Validasi form & pengisian data modal hapus
    │       └── templates/
    │           ├── fragments/layout.html          # Sidebar, navbar, toast notification
    │           ├── mahasiswa/
    │           │   ├── showAll.html               # Daftar Mahasiswa + tombol Detail/Edit/Hapus + Modal Hapus
    │           │   ├── add.html                   # Form Tambah Mahasiswa
    │           │   ├── detail.html                # Halaman Mahasiswa Detail (read-only berdasarkan NIM)
    │           │   └── edit.html                  # Halaman Edit Mahasiswa (data otomatis terisi)
    │           └── patient/
    │               ├── showAll.html               # Daftar Patient + Modal Konfirmasi Delete
    │               ├── add.html                   # Form Add Patient
    │               ├── detail.html                # Halaman Patient Detail
    │               └── edit.html                  # Halaman Patient Edit
    └── test/java/com/srss_frontend/
        ├── controller/
        │   ├── MahasiswaControllerTest.java       # 14 unit test MockMvc
        │   └── PatientControllerTest.java         # 5 unit test MockMvc
        └── process/
            ├── MahasiswaProcessTest.java          # 5 unit test MockRestServiceServer
            └── PasienProcessTest.java             # 5 unit test MockRestServiceServer
└── verifikasi/
    ├── 01-hasil-uji.txt                           # Hasil uji live end-to-end (14/14 lulus)
    ├── 02-halaman-daftar-mahasiswa.png            # Screenshot Daftar Mahasiswa
    ├── 03-halaman-detail-mahasiswa.png            # Screenshot Mahasiswa Detail (by NIM)
    ├── 04-halaman-edit-mahasiswa.png              # Screenshot Edit Mahasiswa
    └── 05-modal-hapus-mahasiswa.png               # Screenshot Modal Konfirmasi Hapus Mahasiswa
```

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

Pastikan backend berjalan pada `http://localhost:8090`.

### 2. Jalankan Frontend Master (Terminal 2)

```bash
cd pertemuan-12-membuat-frontend-master
mvn clean package
mvn spring-boot:run
```

Akses melalui browser:
- **Daftar Mahasiswa:** `http://localhost:8080/mahasiswa/`
- **Tambah Mahasiswa:** `http://localhost:8080/mahasiswa/add`
- **Detail Mahasiswa:** `http://localhost:8080/mahasiswa/detail?nim=<NIM>`
- **Edit Mahasiswa:** `http://localhost:8080/mahasiswa/update?nim=<NIM>`
- **Contoh Materi Patient:** `http://localhost:8080/patient/`

---

## Hasil Pengujian & Bukti Tampilan

1. **Automated Unit Tests (`mvn clean package`):** **29/29 lulus** (`MahasiswaControllerTest` 14/14, `PatientControllerTest` 5/5, `MahasiswaProcessTest` 5/5, `PasienProcessTest` 5/5).
2. **Pengujian Live End-to-End** bersama backend Pertemuan 06 (profil H2): **14/14 skenario lulus** — detail lengkap di [`verifikasi/01-hasil-uji.txt`](verifikasi/01-hasil-uji.txt).
3. **Validasi JavaScript (`node --check`):** `static/assets/js/app.js` bebas syntax error.

### 1. Daftar Mahasiswa (`/mahasiswa/`)

![Daftar Mahasiswa](verifikasi/02-halaman-daftar-mahasiswa.png)

### 2. Mahasiswa Detail berdasarkan NIM (`/mahasiswa/detail?nim=1911501111`)

![Mahasiswa Detail](verifikasi/03-halaman-detail-mahasiswa.png)

### 3. Edit Mahasiswa (`/mahasiswa/update?nim=1911501111`)

![Edit Mahasiswa](verifikasi/04-halaman-edit-mahasiswa.png)

### 4. Modal Konfirmasi Hapus Mahasiswa

![Modal Hapus Mahasiswa](verifikasi/05-modal-hapus-mahasiswa.png)

---

## Referensi

- Firmansyah, D. (2022). *Pemrograman Web dengan Java Spring Boot dan Thymeleaf*. Bandung: Pustaka Media.
- Lestari, M. (2020). *Dasar-Dasar Pemrograman Web Menggunakan Spring dan Thymeleaf*. Yogyakarta: Deepublish.
- Maulana, I. (2020). *Implementasi CRUD di Java Spring Boot dan Thymeleaf*. Bandung: Informatika.
- Yuliana, S. (2021). *Spring Boot: Panduan Praktis Pengembangan Aplikasi Web*. Bandung: Informatika.
- Ardiansyah, A., Kurniasih, M., & Indra. *Java Enterprise Programming: Membangun Aplikasi Skala Besar dengan Teknologi Java Modern*. Deepublish Digital.
