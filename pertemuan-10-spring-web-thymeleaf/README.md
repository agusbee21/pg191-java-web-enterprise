# Pertemuan 10 — Pengenalan Spring Web dan Thymeleaf

**Mata Kuliah:** Pemrograman Java Web dan Enterprise (PG191, 3 SKS)
**Nama:** Agus Budi Hartoyo
**NIM:** 2311510420
**Program Studi:** Teknik Informatika — Universitas Budi Luhur
**Semester:** Ganjil 2026/2027

Folder ini berisi implementasi aplikasi **Spring Boot + Spring Web + Thymeleaf** untuk materi contoh (`/hello`) dan seluruh **5 Tugas Mandiri Pertemuan 10**.

---

## Struktur Folder

```
pertemuan-10-spring-web-thymeleaf/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/contohspringwebdanthymeleaf/
    │   │   ├── SpringWebThymeleafApplication.java
    │   │   └── controller/
    │   │       ├── ContohController.java          # Endpoint / dan /hello (materi)
    │   │       └── TugasMandiriController.java    # Endpoint Tugas 1 s.d. Tugas 5
    │   └── resources/
    │       ├── application.properties
    │       ├── static/
    │       │   ├── css/style.css                  # Tugas 5: CSS eksternal
    │       │   └── js/script.js                   # Tugas 5: JS eksternal
    │       └── templates/
    │           ├── index.html                     # Halaman daftar tautan endpoint
    │           ├── greeting.html                  # Contoh materi (/hello)
    │           ├── profile.html                   # Tugas 1: Profil Mahasiswa
    │           ├── welcome.html                   # Tugas 2: Pesan Selamat Datang
    │           ├── matakuliah.html                # Tugas 3: Daftar Mata Kuliah
    │           ├── dashboard.html                 # Tugas 4: Dashboard (CSS & JS internal)
    │           └── info.html                      # Tugas 5: Halaman Informasi (CSS & JS eksternal)
    └── test/
        └── java/com/contohspringwebdanthymeleaf/controller/
            └── TugasMandiriControllerTest.java    # Pengujian otomatis MockMvc semua endpoint
```

---

## Ringkasan Endpoint & Tugas Mandiri

| Bagian | Endpoint | Template / Asset | Deskripsi |
|--------|----------|------------------|-----------|
| **Halaman Utama** | `GET /` | `templates/index.html` | Daftar tautan menuju contoh materi dan semua Tugas Mandiri. |
| **Contoh Materi** | `GET /hello` | `templates/greeting.html` | Controller mengirim atribut `name` (`Ajie`), dirender dengan `th:text="${name}"` dan tombol JavaScript `ubahTeks()`. |
| **Tugas 1 — Profil Mahasiswa** | `GET /profile` | `templates/profile.html` | Controller mengirim atribut `nama`, `nim`, dan `jurusan` lalu menampilkannya di `profile.html` menggunakan `th:text`. |
| **Tugas 2 — Pesan Selamat Datang** | `GET /welcome/{nama}` | `templates/welcome.html` | Mengambil parameter URL `{nama}` melalui `@PathVariable` dan menampilkan `"Selamat datang, [nama]!"` (contoh: `/welcome/Andi`). |
| **Tugas 3 — Daftar Mata Kuliah** | `GET /matakuliah` (alias `/mata-kuliah`) | `templates/matakuliah.html` | Controller mengirim `List<String>` mata kuliah dan menampilkannya dalam tabel HTML menggunakan `th:each`. |
| **Tugas 4 — Dashboard (CSS & JS Internal)** | `GET /dashboard` | `templates/dashboard.html` | Controller mengirim `namaUser`; CSS diletakkan pada `<style>` dan JavaScript pada `<script>` dalam satu file. Tombol **"Ubah Pesan"** mengubah teks menjadi `"Selamat datang di halaman dashboard!"` tanpa reload. |
| **Tugas 5 — Halaman Informasi (CSS & JS Eksternal)** | `GET /info` | `templates/info.html`, `static/css/style.css`, `static/js/script.js` | Controller mengirim `judul` dan `deskripsi`, dihubungkan ke `/css/style.css` dan `/js/script.js`. Tombol **"Tampilkan Info"** menampilkan teks tambahan tanpa reload. |

---

## Cara Menjalankan

```bash
cd pertemuan-10-spring-web-thymeleaf
mvn clean test
mvn spring-boot:run
```

Setelah server berjalan pada port `8080`, buka di browser:
- `http://localhost:8080/` (daftar semua halaman)
- `http://localhost:8080/hello`
- `http://localhost:8080/profile`
- `http://localhost:8080/welcome/Andi`
- `http://localhost:8080/matakuliah`
- `http://localhost:8080/dashboard`
- `http://localhost:8080/info`

---

## Referensi

- Firmansyah, D. (2022). *Pemrograman Web dengan Java Spring Boot dan Thymeleaf*. Bandung: Pustaka Media.
- Lestari, M. (2020). *Dasar-Dasar Pemrograman Web Menggunakan Spring dan Thymeleaf*. Yogyakarta: Deepublish.
- Maulana, I. (2020). *Implementasi CRUD di Java Spring Boot dan Thymeleaf*. Bandung: Informatika.
- Ardiansyah, A., Kurniasih, M., & Indra. *Java Enterprise Programming: Membangun Aplikasi Skala Besar dengan Teknologi Java Modern*. Deepublish Digital.
