# Pertemuan 02 — Konsep Frontend dan Backend

**Mata Kuliah:** Pemrograman Java Web dan Enterprise (PG191, 3 SKS)
**Nama:** Agus Budi Hartoyo
**NIM:** 2311510420
**Program Studi:** Teknik Informatika — Universitas Budi Luhur
**Semester:** Ganjil 2026/2027

Folder ini berisi jawaban **Tugas Mandiri** Pertemuan 02 beserta checklist verifikasi instalasi tools pengembangan Java Enterprise.

---

## Tugas Mandiri

### 1. Definisi Peran: Frontend Developer vs Backend Developer

| Aspek | Frontend Developer | Backend Developer |
|-------|--------------------|-------------------|
| Fokus utama | Tampilan (UI) dan pengalaman pengguna (UX) | Logika bisnis, pemrosesan data, dan keamanan |
| Lingkungan kerja | Sisi klien (browser, aplikasi mobile) | Sisi server dan database |
| Teknologi | HTML, CSS, JavaScript (React, Vue, dll.) | Java (Spring), PHP, Python, Node.js, SQL |
| Output | Halaman yang responsif, mudah dipakai, dan aksesibel | API, validasi, autentikasi, dan pengelolaan data |
| Contoh tugas e-commerce | Menampilkan katalog produk, keranjang, tombol "Beli", dan halaman checkout | Memverifikasi stok, menghitung total, memproses pembayaran, dan menyimpan pesanan |

**Kesimpulan:** Pada aplikasi e-commerce, frontend developer bertanggung jawab membuat antarmuka yang menarik dan nyaman digunakan, sedangkan backend developer memastikan data, aturan bisnis, dan keamanan transaksi berjalan benar di server. Keduanya berkomunikasi melalui API.

### 2. Logika Bisnis: Mengapa Pengecekan Stok dan Validasi Pembayaran Harus di Backend?

Karena backend adalah satu-satunya pihak yang **tepercaya (trusted)** dan memiliki akses langsung ke sumber data:

- **Keamanan:** Kode frontend dapat dibaca, dimodifikasi, atau dilewati pengguna (misalnya lewat browser DevTools atau Postman). Jika pengecekan stok hanya di frontend, penyerang bisa memaksa pembelian melebihi stok.
- **Konsistensi data:** Stok dan status pembayaran tersimpan di database. Hanya backend yang dapat mengunci dan memperbarui data secara atomik (mis. mengurangi stok setelah pembayaran berhasil).
- **Integritas transaksi:** Perhitungan harga, diskon, pajak, dan verifikasi pembayaran harus berasal dari sumber resmi di server, bukan dari nilai yang dikirim browser (yang dapat dipalsukan).
- **Audit dan pencatatan:** Backend mencatat riwayat transaksi untuk keperluan audit, refund, dan pelaporan.

Frontend hanya boleh melakukan pengecekan awal untuk **pengalaman pengguna** (mis. memberi tahu "stok habis" lebih cepat), tetapi keputusan final tetap di backend.

### 3. Komunikasi Data: Apa Itu API dan Format Data yang Digunakan?

**API (Application Programming Interface)** adalah kontrak/protokol yang menghubungkan frontend dengan backend. Frontend mengirim permintaan (request) ke endpoint API, lalu backend memproses dan mengembalikan respons (response). Pada aplikasi web, API umumnya berupa **RESTful API** yang berjalan di atas protokol **HTTP/HTTPS**.

Format data yang umum digunakan:

- **JSON (JavaScript Object Notation)** — paling populer karena ringan, mudah dibaca manusia, dan mudah diproses JavaScript.
- **XML (eXtensible Markup Language)** — lebih verbose, masih digunakan pada sistem lama/enterprise tertentu.

Contoh alur: frontend mengirim `POST /login` berisi JSON `{"username": "...", "password": "..."}`, backend memvalidasi ke database, lalu membalas JSON `{"status": "success", "message": "Login berhasil", ...}`.

### 4. Framework Java Populer untuk Backend dan Keuntungannya

Salah satu framework Java paling populer adalah **Spring Framework**, khususnya **Spring Boot** untuk membangun backend/REST API.

Keuntungan dibanding menulis kode server dari nol:

- **Dependency Injection & IoC:** pengelolaan objek dan dependensi otomatis, kode lebih modular dan mudah diuji.
- **Konfigurasi otomatis (auto-configuration):** Spring Boot menyiapkan konfigurasi umum sehingga developer cukup fokus pada logika bisnis.
- **Ekosistem lengkap:** Spring Web (REST), Spring Data JPA (database), Spring Security (autentikasi/otorisasi).
- **Embedded server:** Tomcat tertanam, aplikasi dapat dijalankan sebagai JAR tanpa konfigurasi server manual.
- **Standar industri:** banyak digunakan perusahaan, dokumentasi dan komunitas besar, serta mudah diintegrasikan dengan Maven.
- **Produktivitas dan konsistensi:** mengurangi boilerplate (routing, parsing JSON, koneksi database) yang harus ditulis sendiri jika memakai servlet murni.

### 5. Validasi: Mengapa Harus di Frontend dan Backend?

Validasi sebaiknya dilakukan di **kedua sisi** karena tujuannya berbeda:

- **Frontend (UX):** memberi umpan balik cepat, misalnya format email salah atau password terlalu pendek langsung ditandai sebelum dikirim. Mengurangi request yang tidak perlu.
- **Backend (keamanan & integritas):** menjadi pertahanan utama karena request dapat dikirim langsung tanpa melewati UI (mis. via Postman/cURL), dan kode frontend mudah dimodifikasi.

**Risiko jika validasi hanya di frontend:**

- Data tidak valid/kotor tetap masuk ke database (mis. email tanpa `@`, password terlalu pendek).
- Celah keamanan seperti **SQL injection**, **XSS**, atau **mass assignment**.
- Pelanggaran aturan bisnis (mis. harga negatif, jumlah pesanan melebihi stok).
- Data menjadi tidak konsisten dan sulit diperbaiki karena sudah tersimpan.

Prinsipnya: **validasi frontend untuk kenyamanan, validasi backend untuk keamanan.** Backend tidak boleh mempercayai input dari klien.

---

## Praktik: Verifikasi Instalasi Tools

Laporan lengkap ada di **[`PRAKTIK.md`](PRAKTIK.md)**.

Jalankan seluruh verifikasi sekaligus:

```bash
cd pertemuan-02-konsep-frontend-backend
./verifikasi/verify.sh
```

| No | Tools | Perintah Verifikasi | Status | Log / Screenshot |
|----|-------|---------------------|--------|------------------|
| 1 | JDK 17 | `java -version` dan `javac -version` | Terpasang | `verifikasi/01-jdk.txt` |
| 2 | Maven 3.10 | `mvn -v` | Terpasang | `verifikasi/02-maven.txt` |
| 3 | MySQL (pengganti XAMPP) | `mysql --version` | Berjalan | `verifikasi/03-mysql.txt` |
| 4 | DBeaver 26.2 | Buka aplikasi, koneksi ke `db/sample.db` | Terpasang | `verifikasi/04-dbeaver.txt` |
| 5 | IntelliJ IDEA (pengganti Eclipse) | `open -a "IntelliJ IDEA CE"` | Terpasang | `verifikasi/05-ide.txt` |
| 6 | Postman 12.26 | Kirim sebuah request API | Terpasang | `verifikasi/06-postman.txt` |
| 7 | Git 2.55 | `git --version` | Terpasang | `verifikasi/07-git.txt` |
| 8 | Database contoh | `sqlite3 db/sample.db "SELECT * FROM produk;"` | Siap | `verifikasi/08-database.txt` |

Screenshot bukti (`.png`) diambil manual dan disimpan di `verifikasi/` — lihat panduan di `PRAKTIK.md`.

> Catatan: karena pengembangan dilakukan di macOS, penyesuaian path environment variable mengikuti sistem operasi (mis. `JAVA_HOME` di `~/.zshrc`), bukan `C:\Program Files\...` seperti pada slide yang berorientasi Windows.

---

## Ringkasan Materi

- **Frontend** = sisi klien, fokus UI/UX, dibangun dengan HTML, CSS, dan JavaScript.
- **Backend** = sisi server, fokus logika bisnis, keamanan, dan database (mis. Java Spring, MySQL/PostgreSQL).
- **Alur Request-Response:** pengguna berinteraksi dengan frontend → frontend mengirim request via API (JSON/XML) → backend memproses dan mengakses database → backend mengirim response → frontend menampilkan hasil.
- **Tools** yang disiapkan: JDK, Maven, XAMPP, DBeaver, Eclipse, Postman, dan Git.

## Referensi

- Mahendra, R. (2020) *Pemrograman Backend dengan Java Spring Boot*. Jakarta: Elex Media Komputindo.
- Hasan, A. (2022) *Membuat REST API dengan Spring Boot dan MySQL*. Yogyakarta: Deepublish.
- Cahyono, R. (2020) *Membuat REST API dengan Java dan Postman*. Jakarta: Elex Media Komputindo.
- Ariyanto, F. (2020) *Dasar-dasar HTML, CSS, dan JavaScript untuk Web Developer*. Bandung: Informatika.
- Anggraeni, T. (2021) *Membangun Aplikasi Web Java dengan Spring MVC dan Thymeleaf*. Bandung: Informatika.
- Lestari, M. (2020) *Dasar-Dasar Pemrograman Web Menggunakan Spring dan Thymeleaf*. Yogyakarta: Deepublish.
- Ardiansyah, A., Kurniasih, M. dan Indra (n.d.) *Java Enterprise Programming: Membangun Aplikasi Skala Besar dengan Teknologi Java Modern*. Deepublish Digital.
