# Pertemuan 05 — Membuat Backend (RESTful API Ambil dan Simpan)

**Mata Kuliah:** Pemrograman Java Web dan Enterprise (PG191, 3 SKS)
**Nama:** Agus Budi Hartoyo
**NIM:** 2311510420
**Program Studi:** Teknik Informatika — Universitas Budi Luhur
**Semester:** Ganjil 2026/2027

Folder ini berisi implementasi **RESTful API Mahasiswa** dengan **Layered Architecture** (Entity → Repository → Service → Controller) sebagai jawaban **Tugas Mandiri Pertemuan 05**.

---

## Teknologi

- Java 17
- Spring Boot 3.4.5 (Web + Spring Data JPA)
- MySQL lokal (konfigurasi utama)
- H2 in-memory (profil alternatif untuk pengujian tanpa MySQL)

---

## Struktur Project

```
pertemuan-05-membuat-backend/
├── pom.xml
├── src/main/java/com/test/mahasiswa/
│   ├── MahasiswaApplication.java
│   ├── entity/Mahasiswa.java            # nim (PK), nama, jurusan, jenisKelamin, alamat
│   ├── model/Status.java                # responseCode, responseMessage
│   ├── model/MahasiswaResponse.java     # status, mahasiswaList
│   ├── repository/MahasiswaRepository.java
│   ├── exception/ServiceException.java
│   ├── service/MahasiswaService.java
│   └── controller/MahasiswaController.java
├── src/main/resources/
│   ├── application.properties           # MySQL (env var)
│   └── application-h2.properties        # H2 in-memory
└── verifikasi/
    ├── 01-hasil-uji.txt                 # hasil uji semua endpoint
    └── 02-h2-berjalan.txt               # log aplikasi berjalan
```

### Alur request (sesuai slide 7)

```
Client (Postman/curl) → Controller → Service → Repository → Database
```

- **Entity/Model**: representasi tabel `mahasiswa` dalam class Java.
- **Controller**: menerima HTTP request dan mengembalikan JSON.
- **Service**: logika bisnis (validasi, cek duplikat NIM, pencarian).
- **Repository**: CRUD database via Spring Data JPA.

---

## Cara Menjalankan

### Opsi 1 — MySQL lokal (konfigurasi utama)

Siapkan database:

```sql
CREATE DATABASE IF NOT EXISTS pg191_mahasiswa;
```

Set environment variable kredensial (agar password tidak tersimpan di repository):

```bash
export MYSQL_USER=root
export MYSQL_PASSWORD=password_anda
export MYSQL_DB=pg191_mahasiswa

cd pertemuan-05-membuat-backend
mvn clean package
mvn spring-boot:run
```

Tabel `mahasiswa` dibuat otomatis oleh Hibernate (`spring.jpa.hibernate.ddl-auto=update`).

### Opsi 2 — H2 in-memory (tanpa MySQL, untuk pengujian)

```bash
cd pertemuan-05-membuat-backend
mvn clean package
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Aplikasi berjalan di `http://localhost:8090` (sama untuk kedua opsi).

---

## Daftar Endpoint

| Fitur | Metode | Endpoint | Response |
|-------|--------|----------|----------|
| Tambah mahasiswa | POST | `/mahasiswa/add` | `Status` |
| Tampil semua mahasiswa | GET | `/mahasiswa/getAll` | `MahasiswaResponse` |
| Tampil berdasarkan NIM | GET | `/mahasiswa/getByNim/{nim}` | `MahasiswaResponse` |

Kode status: `200 OK` (berhasil), `400 Bad Request` (validasi gagal / NIM duplikat / NIM tidak ditemukan), `500 Internal Server Error`.

### Contoh pengujian

```bash
# Tambah mahasiswa
curl -X POST http://localhost:8090/mahasiswa/add \
  -H 'Content-Type: application/json' \
  -d '{"nim":"2311510420","nama":"Agus Budi Hartoyo","jurusan":"Teknik Informatika","jenisKelamin":"Laki-laki","alamat":"Jl. Budi Luhur No. 1, Jakarta"}'

# Tampil semua
curl http://localhost:8090/mahasiswa/getAll

# Tampil berdasarkan NIM
curl http://localhost:8090/mahasiswa/getByNim/2311510420
```

---

## Jawaban Tugas Mandiri

### Model Mahasiswa

`nim` dijadikan **primary key** (`@Id`) karena bersifat unik alami dan menjadi acuan pencarian data. Atribut lain: `nama`, `jurusan`, `jenis_kelamin`, `alamat`.

### Model MahasiswaResponse

```java
public class MahasiswaResponse {
    private Status status;
    private List<Mahasiswa> mahasiswaList;
    // getter & setter
}
```

### 1. Menambahkan Data Mahasiswa

`POST /mahasiswa/add` menerima JSON body, divalidasi di `MahasiswaService` (field wajib + NIM belum terdaftar), lalu disimpan melalui `mahasiswaRepository.save()`.

```json
{"responseCode":200,"responseMessage":"Success"}
```

### 2. Menampilkan Semua Data Mahasiswa

`GET /mahasiswa/getAll` memanggil `mahasiswaRepository.findAll()` dan membungkus hasilnya dalam `MahasiswaResponse`.

```json
{
  "status": {"responseCode": 200, "responseMessage": "Success"},
  "mahasiswaList": [
    {"nim":"2311510420","nama":"Agus Budi Hartoyo","jurusan":"Teknik Informatika","jenisKelamin":"Laki-laki","alamat":"Jl. Budi Luhur No. 1, Jakarta"},
    {"nim":"2311510421","nama":"Budi Santoso","jurusan":"Sistem Informasi","jenisKelamin":"Laki-laki","alamat":"Jl. Sudirman No. 2, Jakarta"}
  ]
}
```

### 3. Menampilkan Data Mahasiswa Berdasarkan NIM

`GET /mahasiswa/getByNim/{nim}` memanggil `mahasiswaRepository.findByNim(nim)`. Jika tidak ditemukan, `ServiceException` dilempar dan controller mengembalikan `400` beserta pesan yang jelas.

```json
{
  "status": {"responseCode": 200, "responseMessage": "Success"},
  "mahasiswaList": [
    {"nim":"2311510420","nama":"Agus Budi Hartoyo","jurusan":"Teknik Informatika","jenisKelamin":"Laki-laki","alamat":"Jl. Budi Luhur No. 1, Jakarta"}
  ]
}
```

---

## Hasil Pengujian

Output lengkap: [`verifikasi/01-hasil-uji.txt`](verifikasi/01-hasil-uji.txt).

| No | Uji | Hasil |
|----|-----|-------|
| 1 | `POST /mahasiswa/add` data ke-1 | `200 Success` |
| 2 | `POST /mahasiswa/add` data ke-2 | `200 Success` |
| 3 | `GET /mahasiswa/getAll` | `200`, 2 mahasiswa |
| 4 | `GET /mahasiswa/getByNim/2311510420` | `200`, 1 mahasiswa |
| 5 | `GET /mahasiswa/getByNim/9999999999` | `400`, "tidak ditemukan" |
| 6 | `POST /mahasiswa/add` NIM duplikat | `400`, "sudah terdaftar" |
| 7 | `POST /mahasiswa/add` nama kosong | `400`, "Nama wajib diisi" |

> Catatan: pengujian pada `verifikasi/` dijalankan dengan profil **H2** karena kredensial MySQL belum tersedia saat pengerjaan. Konfigurasi MySQL sudah siap; jalankan Opsi 1 dengan environment variable untuk menguji langsung ke MySQL.

---

## Referensi

- Maulana, I. (2020). *Implementasi CRUD di Java Spring Boot dan Thymeleaf*. Bandung: Informatika.
- Junaidi, A. (2022). *Rekayasa Perangkat Lunak Berbasis Java EE*. Jakarta: Salemba Empat.
- Freeman, A. (2021). *Pro Spring MVC with WebFlux*. New York: Apress.
- Spilca, L. (2020). *Spring Security in Action*. Shelter Island: Manning Publications.
- Firmansyah, D. (2022). *Pemrograman Web dengan Java Spring Boot dan Thymeleaf*. Bandung: Pustaka Media.
- Ardiansyah, A., Kurniasih, M., & Indra. *Java Enterprise Programming: Membangun Aplikasi Skala Besar dengan Teknologi Java Modern*. Deepublish Digital.
