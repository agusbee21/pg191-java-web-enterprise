# Laporan Praktik — Verifikasi Tools Pengembangan Java Enterprise

**Pertemuan 02 — Konsep Frontend dan Backend**
**Nama:** Agus Budi Hartoyo — **NIM:** 2311510420
**Lingkungan:** macOS 26.5.1 (arm64)

Tujuan praktik: memastikan seluruh tools pendukung pengembangan Java Enterprise terpasang dan berfungsi. Karena slide berorientasi Windows (XAMPP/Eclipse), beberapa tools disesuaikan dengan padanan yang tersedia di macOS.

## Ringkasan Hasil

| No | Tools di Slide | Tools yang Dipakai | Versi | Status | Bukti Log |
|----|----------------|--------------------|-------|--------|-----------|
| 1 | JDK | Temurin JDK 17 (SDKMAN) | 17.0.9 | Terpasang | [`verifikasi/01-jdk.txt`](verifikasi/01-jdk.txt) |
| 2 | Maven | Apache Maven | 3.10.0 | Terpasang | [`verifikasi/02-maven.txt`](verifikasi/02-maven.txt) |
| 3 | XAMPP (Apache + MySQL) | MySQL via Homebrew (server lokal) | 26.10.0 | Berjalan | [`verifikasi/03-mysql.txt`](verifikasi/03-mysql.txt) |
| 4 | DBeaver | DBeaver Community | 26.2.4 | Terpasang | [`verifikasi/04-dbeaver.txt`](verifikasi/04-dbeaver.txt) |
| 5 | Eclipse | IntelliJ IDEA Community Edition | 2025.2.5 | Terpasang | [`verifikasi/05-ide.txt`](verifikasi/05-ide.txt) |
| 6 | Postman | Postman | 12.26.4 | Terpasang | [`verifikasi/06-postman.txt`](verifikasi/06-postman.txt) |
| 7 | Git | Git | 2.55.0 | Terpasang | [`verifikasi/07-git.txt`](verifikasi/07-git.txt) |
| 8 | Database contoh | SQLite (`db/sample.db`) | 3.44.3 | Siap dipakai | [`verifikasi/08-database.txt`](verifikasi/08-database.txt) |

Semua log dapat dibuat ulang dengan menjalankan:

```bash
cd pertemuan-02-konsep-frontend-backend
./verifikasi/verify.sh
```

## Catatan Penyesuaian macOS

- **XAMPP → MySQL Homebrew.** XAMPP tidak dipasang karena MySQL sudah tersedia dan berjalan sebagai service (`brew services list` menunjukkan status `started`). XAMPP hanya bundling Apache+MySQL+PHP; untuk praktik Java kita cukup MySQL.
- **Eclipse → IntelliJ IDEA CE.** IntelliJ IDEA Community sudah terpasang dan berfungsi sebagai IDE Java. Materi Eclipse tetap dipahami konsepnya (workspace, project, run configuration).
- **DBeaver** diinstal melalui Homebrew: `brew install --cask dbeaver-community`.

## Langkah Verifikasi Koneksi Database di DBeaver (SQLite)

1. Buka DBeaver dari Launchpad atau terminal: `open -a DBeaver`.
2. Klik **New Database Connection** (ikon colokan / `Cmd+N`).
3. Pilih **SQLite** → **Next**.
4. Pada **Path**, klik **Browse** dan pilih file:
   `pertemuan-02-konsep-frontend-backend/db/sample.db`
5. Klik **Test Connection** → pastikan muncul **Connected** → **Finish**.
6. Buka koneksi → `sample.db` → `main` → `Tables` → `produk`, lalu jalankan:
   ```sql
   SELECT * FROM produk;
   ```
7. Ambil screenshot hasilnya (lihat langkah screenshot di bawah).

Database contoh dibuat dari [`db/sample.sql`](db/sample.sql) dengan tabel `produk` (id, nama, harga, stok).

## Cara Mengambil Screenshot Bukti

Pengambilan screenshot otomatis dari terminal sesi ini tidak diizinkan macOS (butuh izin *Screen Recording*). Lakukan manual:

1. Buka aplikasi yang akan dibuktikan (mis. `open -a DBeaver`).
2. Tekan `Cmd + Shift + 4`, lalu tekan `Space`, klik jendela aplikasi → file tersimpan di Desktop.
3. Pindahkan ke folder ini dan ganti nama sesuai daftar di bawah:

| Nama File | Isi Screenshot | Cara Memunculkan |
|-----------|----------------|------------------|
| `verifikasi/01-jdk.png` | Terminal hasil `java -version` dan `javac -version` | Jalankan `java -version` di Terminal |
| `verifikasi/02-maven.png` | Terminal hasil `mvn -v` | Jalankan `mvn -v` |
| `verifikasi/03-mysql.png` | Terminal `mysql --version` dan status service | Jalankan `mysql --version` dan `brew services list` |
| `verifikasi/04-dbeaver.png` | DBeaver terhubung ke `sample.db` + hasil query `produk` | Ikuti langkah DBeaver di atas |
| `verifikasi/05-ide.png` | IntelliJ IDEA dengan project terbuka | `open -a "IntelliJ IDEA CE"` |
| `verifikasi/06-postman.png` | Postman mengirim request dan menerima response | `open -a Postman` |
| `verifikasi/07-git.png` | Terminal hasil `git --version` | Jalankan `git --version` |

> Alternatif screenshot jendela tertentu lewat terminal (jika izin Screen Recording sudah diberikan):
> `screencapture -i verifikasi/04-dbeaver.png`

## Kesimpulan Praktik

Seluruh tools inti sudah terpasang dan terverifikasi. JDK, Maven, Git, MySQL, DBeaver, IntelliJ IDEA, dan Postman siap digunakan untuk praktik Java Enterprise pada pertemuan berikutnya (Spring Framework, REST API). Database contoh SQLite disediakan agar latihan koneksi database di DBeaver dapat dilakukan tanpa bergantung pada password MySQL pengguna.
