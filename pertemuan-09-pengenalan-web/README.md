# Pertemuan 09 — Pengenalan Web (HTML, CSS, dan JavaScript)

**Mata Kuliah:** Pemrograman Java Web dan Enterprise (PG191, 3 SKS)
**Nama:** Agus Budi Hartoyo
**NIM:** 2311510420
**Program Studi:** Teknik Informatika — Universitas Budi Luhur
**Semester:** Ganjil 2026/2027

Folder ini berisi implementasi **Tugas Mandiri Pertemuan 09** yang terdiri dari 5 latihan dasar pengembangan web menggunakan **HTML**, **CSS (internal & eksternal)**, dan **JavaScript eksternal**.

---

## Struktur Folder

```
pertemuan-09-pengenalan-web/
├── latihan1.html                      # Latihan 1: Struktur dasar HTML
├── latihan2.html                      # Latihan 2: HTML + CSS internal
├── tampilan.html                      # Latihan 3: HTML dengan CSS eksternal
├── style.css                          # Latihan 3: File CSS eksternal
├── javascript.html                    # Latihan 4: HTML dengan JavaScript eksternal
├── ubah.js                            # Latihan 4: Fungsi ubahTeks()
├── latihan5.html                      # Latihan 5: Integrasi HTML + CSS + JS eksternal
├── latihan5.css                       # Latihan 5: File CSS eksternal
├── latihan5.js                        # Latihan 5: Fungsi tampilkanPesan()
└── verifikasi/
    └── 01-hasil-verifikasi.txt        # Hasil verifikasi otomatis 5 latihan
```

---

## Ringkasan Tugas Mandiri

| Latihan | File | Deskripsi |
|---------|------|-----------|
| **Latihan 1** | `latihan1.html` | Halaman HTML dasar dengan judul tab `"Belajar HTML"`, satu elemen `<h1>`, dan satu paragraf `<p>` tentang HTML. |
| **Latihan 2** | `latihan2.html` | Halaman HTML dengan **CSS internal** (`<style>` di `<head>`) yang mengatur warna latar belakang (`#f0f8ff`), warna judul `<h1>` (`#1b4f72`), dan ukuran font paragraf `18px` (minimal `16px`). |
| **Latihan 3** | `tampilan.html`, `style.css` | Halaman HTML yang dihubungkan ke **CSS eksternal** (`<link rel="stylesheet" href="style.css">`) untuk mengatur warna latar, jenis font, warna teks, dan ukuran teks (`18px`). |
| **Latihan 4** | `javascript.html`, `ubah.js` | Halaman HTML dengan satu paragraf dan tombol `"Ubah Teks"`. Saat diklik, fungsi `ubahTeks()` pada `ubah.js` mengubah teks paragraf menjadi `"JavaScript berhasil dijalankan"` tanpa refresh halaman. |
| **Latihan 5** | `latihan5.html`, `latihan5.css`, `latihan5.js` | Integrasi lengkap **HTML + CSS eksternal + JavaScript eksternal**: menampilkan `<h1>`, satu paragraf, dan tombol `"Tampilkan Pesan"`. `latihan5.css` mengatur warna latar, warna judul berbeda, dan ukuran paragraf `18px`; `latihan5.js` mengubah paragraf menjadi `"Pembelajaran Web Berhasil Dijalankan"` saat tombol diklik. |

---

## Cara Menjalankan

### Opsi 1 — Langsung buka file di browser

Klik dua kali salah satu file `.html` berikut atau buka lewat terminal (macOS):

```bash
open pertemuan-09-pengenalan-web/latihan1.html
open pertemuan-09-pengenalan-web/latihan2.html
open pertemuan-09-pengenalan-web/tampilan.html
open pertemuan-09-pengenalan-web/javascript.html
open pertemuan-09-pengenalan-web/latihan5.html
```

### Opsi 2 — Jalankan lewat static HTTP server lokal

```bash
cd pertemuan-09-pengenalan-web
python3 -m http.server 8000
```

Lalu buka `http://localhost:8000/latihan1.html` (hingga `latihan5.html`) di browser.

---

## Hasil Verifikasi

Output lengkap: [`verifikasi/01-hasil-verifikasi.txt`](verifikasi/01-hasil-verifikasi.txt).

- Seluruh file JavaScript (`ubah.js`, `latihan5.js`) lolos pemeriksaan sintaks (`node --check`).
- Seluruh 5 latihan lolos pemeriksaan struktur HTML, aturan CSS (warna latar, warna judul, ukuran paragraf ≥ 16px), keterhubungan asset eksternal, serta eksekusi fungsi JavaScript (`ubahTeks()` dan `tampilkanPesan()`).

---

## Referensi

- Ariyanto, F. (2020). *Dasar-dasar HTML, CSS, dan JavaScript untuk Web Developer*. Bandung: Informatika.
- Wibowo, S. (2021). *Dasar-dasar JSON dan Implementasi dalam REST API*. Yogyakarta: Andi Publisher.
- Yuliana, S. (2021). *Spring Boot: Panduan Praktis Pengembangan Aplikasi Web*. Bandung: Informatika.
- Lestari, M. (2020). *Dasar-Dasar Pemrograman Web Menggunakan Spring dan Thymeleaf*. Yogyakarta: Deepublish.
- Firmansyah, D. (2022). *Pemrograman Web dengan Java Spring Boot dan Thymeleaf*. Bandung: Pustaka Media.
- Ardiansyah, A., Kurniasih, M., & Indra. *Java Enterprise Programming: Membangun Aplikasi Skala Besar dengan Teknologi Java Modern*. Deepublish Digital.
