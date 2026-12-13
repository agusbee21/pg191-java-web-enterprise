# PG191 — Pemrograman Java Web dan Enterprise

Repository tugas mata kuliah **Pemrograman Java Web dan Enterprise (PG191, 3 SKS)**.

- **Nama:** Agus Budi Hartoyo
- **NIM:** 2311510420
- **Program Studi:** Teknik Informatika
- **Fakultas:** Teknologi Informasi, Universitas Budi Luhur
- **Semester:** Ganjil 2026/2027

## Daftar Tugas

| Pertemuan | Topik | Folder |
|-----------|-------|--------|
| 01 | Pengenalan Java Web Programming dan Enterprise | `pertemuan-01-catalog-produk/` |
| 02 | Konsep Frontend dan Backend | `pertemuan-02-konsep-frontend-backend/` |
| 03 | Pengenalan Spring Framework | `pertemuan-03-spring-framework/` |
| 04 | Framework ORM (JDBC, JDBC Template, MyBatis, JPA/Hibernate) | `pertemuan-04-framework-orm/` |
| 05 | Membuat Backend (RESTful API Ambil dan Simpan) | `pertemuan-05-membuat-backend/` |
| 06 | Membuat Backend Lanjutan (RESTful API Ubah dan Hapus) | `pertemuan-06-membuat-backend-lanjutan/` |
| 07 | Pengujian Unit/Kode (Unit Testing dengan JUnit 5 & Mockito) | `pertemuan-07-pengujian-unit/` |
| 09 | Pengenalan Web (HTML, CSS, dan JavaScript) | `pertemuan-09-pengenalan-web/` |
| 10 | Pengenalan Spring Web dan Thymeleaf | `pertemuan-10-spring-web-thymeleaf/` |
| 11 | Membuat Frontend (Simpan dan Ambil Data Mahasiswa) | `pertemuan-11-membuat-frontend/` |
| 12 | Membuat Frontend Master (Ubah dan Hapus Data Mahasiswa) | `pertemuan-12-membuat-frontend-master/` |
| 13 | Membuat Backend Transaksi (RESTful API KRS) | `pertemuan-13-membuat-backend-transaksi/` |

## Menjalankan Project

### Pertemuan 01 — Catalog Produk (JDK 26)

```bash
cd pertemuan-01-catalog-produk
JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-26.jdk/Contents/Home mvn -q clean package
/Library/Java/JavaVirtualMachines/temurin-26.jdk/Contents/Home/bin/java -cp target/classes com.budiluhur.Application
```

### Pertemuan 03 — Spring Framework (JDK 17)

```bash
cd pertemuan-03-spring-framework
mvn clean install
mvn spring-boot:run
```

Akses `http://localhost:9090/hello`.

### Pertemuan 04 — Framework ORM (JDK 17)

```bash
cd pertemuan-04-framework-orm
mvn clean package
mvn spring-boot:run
```

Akses `http://localhost:9091/users/jpa/1`. Database memakai H2 in-memory, tanpa perlu MySQL. Detail tugas dan hasil uji ada di `pertemuan-04-framework-orm/README.md`.

### Pertemuan 05 — RESTful API Mahasiswa (JDK 17)

```bash
cd pertemuan-05-membuat-backend

# Opsi MySQL (set kredensial lewat environment variable)
export MYSQL_USER=root
export MYSQL_PASSWORD=password_anda
export MYSQL_DB=pg191_mahasiswa
mvn clean package
mvn spring-boot:run

# Opsi H2 in-memory (tanpa MySQL)
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Akses `http://localhost:8090/mahasiswa/getAll`. Detail endpoint dan hasil uji ada di `pertemuan-05-membuat-backend/README.md`.

### Pertemuan 06 — RESTful API Mahasiswa Lanjutan / CRUD Lengkap (JDK 17)

```bash
cd pertemuan-06-membuat-backend-lanjutan

# Opsi MySQL (set kredensial lewat environment variable)
export MYSQL_USER=root
export MYSQL_PASSWORD=password_anda
export MYSQL_DB=pg191_mahasiswa
mvn clean package
mvn spring-boot:run

# Opsi H2 in-memory (tanpa MySQL)
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Akses endpoint CRUD (`GET`, `POST`, `PUT`, `DELETE`) di `http://localhost:8090/mahasiswa/...`. Detail endpoint, koleksi Postman, dan hasil uji ada di `pertemuan-06-membuat-backend-lanjutan/README.md`.

### Pertemuan 07 — Pengujian Unit / Unit Testing (JDK 17)

```bash
cd pertemuan-07-pengujian-unit
mvn clean test
```

Menjalankan seluruh unit test JUnit 5 + Mockito (`PatientControllerTest` dan `PatientServiceTest`). Jawaban lengkap Tugas Mandiri dan hasil uji ada di `pertemuan-07-pengujian-unit/README.md`.

### Pertemuan 09 — Pengenalan Web (HTML, CSS, JavaScript)

```bash
cd pertemuan-09-pengenalan-web
python3 -m http.server 8000
```

Buka `http://localhost:8000/latihan1.html`, `latihan2.html`, `tampilan.html`, `javascript.html`, dan `latihan5.html` di browser (atau buka file `.html` langsung). Detail latihan ada di `pertemuan-09-pengenalan-web/README.md`.

### Pertemuan 10 — Spring Web dan Thymeleaf (JDK 17)

```bash
cd pertemuan-10-spring-web-thymeleaf
mvn clean test
mvn spring-boot:run
```

Akses `http://localhost:8080/` untuk melihat daftar endpoint (`/hello`, `/profile`, `/welcome/{nama}`, `/matakuliah`, `/dashboard`, `/info`). Detail tugas ada di `pertemuan-10-spring-web-thymeleaf/README.md`.

### Pertemuan 11 — Membuat Frontend Mahasiswa (JDK 17)

Jalankan terlebih dahulu backend API Mahasiswa (Pertemuan 05 atau 06) di `http://localhost:8090`, lalu jalankan frontend:

```bash
cd pertemuan-11-membuat-frontend
mvn clean package
mvn spring-boot:run
```

Buka `http://localhost:8080/mahasiswa/` (Daftar Mahasiswa) dan `http://localhost:8080/mahasiswa/add` (Input Mahasiswa). Detail tugas dan hasil uji end-to-end ada di `pertemuan-11-membuat-frontend/README.md`.

### Pertemuan 12 — Membuat Frontend Master / Ubah dan Hapus Data (JDK 17)

Jalankan terlebih dahulu backend API Mahasiswa (Pertemuan 06) di `http://localhost:8090`, lalu jalankan frontend master:

```bash
cd pertemuan-12-membuat-frontend-master
mvn clean package
mvn spring-boot:run
```

Buka `http://localhost:8080/mahasiswa/` untuk melihat Daftar Mahasiswa lengkap dengan Detail berdasarkan NIM (`/mahasiswa/detail`), Edit (`/mahasiswa/update`), dan Hapus dengan modal konfirmasi (`/mahasiswa/delete`), serta contoh materi Master Patient di `/patient/`. Detail tugas ada di `pertemuan-12-membuat-frontend-master/README.md`.

### Pertemuan 13 — Membuat Backend Transaksi / RESTful API KRS (JDK 17)

```bash
cd pertemuan-13-membuat-backend-transaksi

# Opsi H2 in-memory (tanpa MySQL, data master otomatis terisi)
mvn clean package
mvn spring-boot:run -Dspring-boot.run.profiles=h2

# Opsi MySQL lokal
# export MYSQL_USER=root MYSQL_PASSWORD=password_anda MYSQL_DB=pg191_krs
# mvn spring-boot:run
```

Akses endpoint CRUD transaksi KRS (`GET`, `POST`, `PUT`, `DELETE`) di `http://localhost:8090/krs/...`. Koleksi Postman siap impor dan hasil uji lengkap ada di `pertemuan-13-membuat-backend-transaksi/README.md`.

## Catatan

- Folder `target/` dan artefak build lain tidak di-commit (lihat `.gitignore`).
- Setiap pertemuan baru ditambahkan sebagai folder `pertemuan-XX-<topik>/`.
