# Pertemuan 06 — Membuat Backend Lanjutan (RESTful API Ubah dan Hapus)

**Mata Kuliah:** Pemrograman Java Web dan Enterprise (PG191, 3 SKS)
**Nama:** Agus Budi Hartoyo
**NIM:** 2311510420
**Program Studi:** Teknik Informatika — Universitas Budi Luhur
**Semester:** Ganjil 2026/2027

Folder ini merupakan lanjutan **RESTful API Mahasiswa** dari Pertemuan 05 dengan penambahan fitur **Ubah (`PUT`)** dan **Hapus (`DELETE`)** berdasarkan `nim` sehingga API memiliki fungsi **CRUD lengkap** sebagai jawaban **Tugas Mandiri Pertemuan 06**.

---

## Teknologi

- Java 17
- Spring Boot 3.4.5 (Web + Spring Data JPA)
- MySQL lokal (konfigurasi utama)
- H2 in-memory (profil alternatif untuk pengujian tanpa MySQL)
- JUnit 5 + Spring MockMvc (pengujian otomatis)
- Postman (koleksi siap impor tersedia di `postman/`)

---

## Struktur Project

```
pertemuan-06-membuat-backend-lanjutan/
├── pom.xml
├── postman/
│   └── PG191-Pertemuan-06-Mahasiswa.postman_collection.json
├── src/main/java/com/test/mahasiswa/
│   ├── MahasiswaApplication.java
│   ├── entity/Mahasiswa.java            # nim (PK), nama, jurusan, jenis_kelamin, alamat
│   ├── model/Status.java                # responseCode, responseMessage
│   ├── model/MahasiswaResponse.java     # status, mahasiswaList
│   ├── repository/MahasiswaRepository.java
│   ├── exception/ServiceException.java
│   ├── service/MahasiswaService.java    # getAll, save, getByNim, update, delete
│   └── controller/MahasiswaController.java
├── src/main/resources/
│   ├── application.properties           # MySQL (env var)
│   └── application-h2.properties        # H2 in-memory
├── src/test/java/com/test/mahasiswa/
│   └── MahasiswaControllerTest.java     # uji integrasi CRUD lengkap (H2)
└── verifikasi/
    ├── 01-hasil-uji.txt                 # hasil uji live seluruh endpoint
    └── 02-h2-berjalan.txt               # log aplikasi & SQL Hibernate (INSERT/UPDATE/DELETE)
```

---

## Cara Menjalankan

### Opsi 1 — MySQL lokal (konfigurasi utama)

Siapkan database (opsional karena URL JDBC sudah menyertakan `createDatabaseIfNotExist=true`):

```sql
CREATE DATABASE IF NOT EXISTS pg191_mahasiswa;
```

Set environment variable kredensial lalu jalankan aplikasi:

```bash
export MYSQL_USER=root
export MYSQL_PASSWORD=password_anda
export MYSQL_DB=pg191_mahasiswa

cd pertemuan-06-membuat-backend-lanjutan
mvn clean package
mvn spring-boot:run
```

Tabel `mahasiswa` dibuat/diperbarui otomatis oleh Hibernate (`spring.jpa.hibernate.ddl-auto=update`).

### Opsi 2 — H2 in-memory (tanpa MySQL, untuk pengujian)

```bash
cd pertemuan-06-membuat-backend-lanjutan
mvn clean package
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Aplikasi berjalan di `http://localhost:8090` (sama untuk kedua opsi).

---

## Daftar Endpoint (CRUD Lengkap)

| Fitur | Metode | Endpoint | Response | Asal |
|-------|--------|----------|----------|------|
| Tambah mahasiswa | `POST` | `/mahasiswa/add` | `Status` | Pertemuan 5 |
| Tampil semua mahasiswa | `GET` | `/mahasiswa/getAll` | `MahasiswaResponse` | Pertemuan 5 |
| Tampil berdasarkan NIM (query) | `GET` | `/mahasiswa/getByNim?nim={nim}` | `MahasiswaResponse` | Pertemuan 5/6 |
| Tampil berdasarkan NIM (path) | `GET` | `/mahasiswa/getByNim/{nim}` | `MahasiswaResponse` | Pertemuan 5 |
| **Ubah mahasiswa berdasarkan NIM** | **`PUT`** | **`/mahasiswa/update/{nim}`** | **`Status`** | **Pertemuan 6** |
| **Hapus mahasiswa berdasarkan NIM** | **`DELETE`** | **`/mahasiswa/delete/{nim}`** | **`Status`** | **Pertemuan 6** |

> Catatan: endpoint `DELETE /mahasiswa/deleteByNim/{nim}` juga tersedia sebagai alias dari `/mahasiswa/delete/{nim}`.

Kode status: `200 OK` (berhasil), `400 Bad Request` (validasi gagal / NIM duplikat / NIM tidak ditemukan), `500 Internal Server Error`.

---

## Jawaban Tugas Mandiri

### 1. Mengubah Data Mahasiswa Berdasarkan NIM (`PUT /mahasiswa/update/{nim}`)

- **Controller (`MahasiswaController.updateMahasiswa`)** menerima `nim` melalui `@PathVariable` dan data baru dalam format JSON melalui `@RequestBody`.
- **Service (`MahasiswaService.updateMahasiswa`)**:
  1. Mengambil data lama dari database menggunakan `mahasiswaRepository.findById(nim)`. Jika tidak ditemukan, melempar `ServiceException("Mahasiswa dengan NIM " + nim + " tidak ditemukan")` (`400 Bad Request`).
  2. Memvalidasi field wajib yang boleh diubah (`nama`, `jurusan`, `jenisKelamin`, `alamat`).
  3. Mempertahankan `nim` dari data lama (`mahasiswa.setNim(existing.getNim())`) karena `nim` merupakan primary key yang tidak boleh berubah.
  4. Menyimpan perubahan ke database melalui `mahasiswaRepository.save(mahasiswa)`.

Contoh request & response:

```bash
curl -X PUT http://localhost:8090/mahasiswa/update/2311510421 \
  -H 'Content-Type: application/json' \
  -d '{"nama":"Budi Santoso Updated","jurusan":"Teknik Informatika","jenisKelamin":"L","alamat":"Jl. Ciledug Raya No. 99, Jakarta Selatan"}'
```

Response (`200 OK`):

```json
{
  "responseCode": 200,
  "responseMessage": "Success"
}
```

Verifikasi dengan `GET /mahasiswa/getByNim?nim=2311510421`:

```json
{
  "status": {"responseCode": 200, "responseMessage": "Success"},
  "mahasiswaList": [
    {
      "nim": "2311510421",
      "nama": "Budi Santoso Updated",
      "jurusan": "Teknik Informatika",
      "jenisKelamin": "L",
      "alamat": "Jl. Ciledug Raya No. 99, Jakarta Selatan"
    }
  ]
}
```

### 2. Menghapus Data Mahasiswa Berdasarkan NIM (`DELETE /mahasiswa/delete/{nim}`)

- **Controller (`MahasiswaController.deleteMahasiswaByNim`)** menerima `nim` melalui `@PathVariable` tanpa memerlukan request body.
- **Service (`MahasiswaService.deleteMahasiswaByNim`)**:
  1. Memeriksa keberadaan data dengan `mahasiswaRepository.existsById(nim)`. Jika tidak ditemukan, melempar `ServiceException("Mahasiswa dengan NIM " + nim + " tidak ditemukan")` (`400 Bad Request`).
  2. Menghapus data menggunakan `mahasiswaRepository.deleteById(nim)`.

Contoh request & response:

```bash
curl -X DELETE http://localhost:8090/mahasiswa/delete/2311510421
```

Response (`200 OK`):

```json
{
  "responseCode": 200,
  "responseMessage": "Success"
}
```

Verifikasi setelah penghapusan dengan `GET /mahasiswa/getByNim?nim=2311510421` (`400 Bad Request`):

```json
{
  "status": {
    "responseCode": 400,
    "responseMessage": "Mahasiswa dengan NIM 2311510421 tidak ditemukan"
  },
  "mahasiswaList": []
}
```

---

## Pengujian dengan Postman

Koleksi Postman siap pakai tersedia di [`postman/PG191-Pertemuan-06-Mahasiswa.postman_collection.json`](postman/PG191-Pertemuan-06-Mahasiswa.postman_collection.json):

1. Jalankan aplikasi (`mvn spring-boot:run` atau profil `h2`).
2. Buka **Postman** → **Import** → pilih file `PG191-Pertemuan-06-Mahasiswa.postman_collection.json`.
3. Variabel koleksi `{{url-local}}` sudah diset ke `http://localhost:8090`.
4. Jalankan request berurutan dari nomor **1** sampai **7** untuk mengambil screenshot pengujian setiap endpoint (termasuk `PUT /mahasiswa/update/{nim}`, `DELETE /mahasiswa/delete/{nim}`, serta verifikasi `GET /mahasiswa/getByNim?nim=...`).

---

## Hasil Pengujian

1. **Automated Integration Test (`mvn clean package`)**: `MahasiswaControllerTest` — **3/3 lulus** (CRUD lengkap, NIM tidak ditemukan `400`, dan validasi field kosong `400`).
2. **Pengujian Live Server (profil H2)** — output lengkap: [`verifikasi/01-hasil-uji.txt`](verifikasi/01-hasil-uji.txt) dan log Hibernate SQL: [`verifikasi/02-h2-berjalan.txt`](verifikasi/02-h2-berjalan.txt).

| No | Uji | Hasil |
|----|-----|-------|
| 1 | `POST /mahasiswa/add` data ke-1 (`2311510420`) | `200 Success` |
| 2 | `POST /mahasiswa/add` data ke-2 (`2311510421`) | `200 Success` |
| 3 | `GET /mahasiswa/getAll` sebelum ubah | `200`, 2 mahasiswa |
| 4 | `PUT /mahasiswa/update/2311510421` | `200 Success` |
| 5 | `GET /mahasiswa/getByNim?nim=2311510421` setelah ubah | `200`, data terbarui (`Budi Santoso Updated`) |
| 6 | `PUT /mahasiswa/update/9999999999` (NIM tidak ditemukan) | `400`, "tidak ditemukan" |
| 7 | `PUT /mahasiswa/update/2311510421` (nama kosong) | `400`, "Nama wajib diisi" |
| 8 | `DELETE /mahasiswa/delete/2311510421` | `200 Success` |
| 9 | `GET /mahasiswa/getByNim?nim=2311510421` setelah hapus | `400`, "tidak ditemukan" |
| 10 | `DELETE /mahasiswa/delete/9999999999` (NIM tidak ditemukan) | `400`, "tidak ditemukan" |
| 11 | `GET /mahasiswa/getAll` setelah hapus | `200`, 1 mahasiswa tersisa |

---

## Referensi

- Maulana, I. (2020). *Implementasi CRUD di Java Spring Boot dan Thymeleaf*. Bandung: Informatika.
- Santosa, E. (2020). *Tutorial Praktis Postman untuk Pengujian REST API*. Jakarta: Elex Media Komputindo.
- Wibowo, S. (2021). *Dasar-dasar JSON dan Implementasi dalam REST API*. Yogyakarta: Andi Publisher.
- Walls, C. (2022). *Spring in Action, Sixth Edition*. Shelter Island: Manning Publications.
- Freeman, A. (2021). *Pro Spring MVC with WebFlux*. New York: Apress.
- Spilca, L. (2020). *Spring Security in Action*. Shelter Island: Manning Publications.
- Junaidi, A. (2022). *Rekayasa Perangkat Lunak Berbasis Java EE*. Jakarta: Salemba Empat.
- Ardiansyah, A., Kurniasih, M., & Indra. *Java Enterprise Programming: Membangun Aplikasi Skala Besar dengan Teknologi Java Modern*. Deepublish Digital.
