# Pertemuan 04 — Framework ORM (Object-Relational Mapping)

**Mata Kuliah:** Pemrograman Java Web dan Enterprise (PG191, 3 SKS)
**Nama:** Agus Budi Hartoyo
**NIM:** 2311510420
**Program Studi:** Teknik Informatika — Universitas Budi Luhur
**Semester:** Ganjil 2026/2027

Folder ini berisi implementasi materi **Framework ORM** sekaligus jawaban **Tugas Mandiri Pertemuan 04**. Satu project memuat empat pendekatan akses data: **JDBC Manual, JDBC Template, MyBatis, dan JPA/Hibernate**.

---

## Teknologi

- Java 17
- Spring Boot 3.4.5 (Web, JDBC, Data JPA)
- MyBatis Spring Boot Starter 3.0.5
- H2 in-memory (konfigurasi final, Tugas 5)
- MySQL Connector/J (konfigurasi alternatif)

> **Catatan:** slide memakai `javax.persistence`, sedangkan Spring Boot 3 memakai **`jakarta.persistence`**. Tabel diberi nama `users` (bukan `user`) agar tidak bentrok dengan keyword `USER` di H2.

---

## Struktur Project

```
pertemuan-04-framework-orm/
├── pom.xml
├── src/main/java/com/test/orm/
│   ├── OrmApplication.java
│   ├── entity/
│   │   ├── User.java                 # @Entity + @OneToOne Profile
│   │   └── Profile.java              # alamat, nomorTelepon
│   ├── jdbc/JdbcUserDao.java         # JDBC manual (get + save)
│   ├── jdbcTemplate/JdbcTemplateUserDao.java
│   ├── mybatis/UserMapper.java       # getUserById + findByEmail
│   ├── jpa/UserRepository.java       # JpaRepository<User, Long>
│   └── controller/UserController.java
├── src/main/resources/
│   ├── application.properties        # H2 in-memory
│   ├── application-mysql.properties  # MySQL (sengaja salah untuk Tugas 5)
│   ├── schema.sql
│   ├── data.sql
│   └── mapper/UserMapper.xml
└── verifikasi/
    ├── 01-error-koneksi.txt          # log error MySQL (Tugas 5)
    ├── 02-h2-berjalan.txt            # log sukses H2
    └── 03-hasil-uji.txt              # hasil uji semua endpoint
```

---

## Cara Menjalankan

```bash
cd pertemuan-04-framework-orm
mvn clean package
mvn spring-boot:run
```

Aplikasi berjalan di `http://localhost:9091`. Database H2 in-memory otomatis dibuat dari `schema.sql` + `data.sql`, sehingga tidak perlu instalasi MySQL.

### Menjalankan dengan MySQL (opsional)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

Sesuaikan `src/main/resources/application-mysql.properties` dengan kredensial MySQL yang valid. Konfigurasi bawaan profil ini **sengaja salah** untuk keperluan Tugas 5.

---

## Daftar Endpoint

| Metode | Endpoint | Pendekatan | Keterangan |
|--------|----------|------------|------------|
| GET | `/users/jdbc/{id}` | JDBC Manual | Ambil user berdasarkan id |
| GET | `/users/jdbc-template/{id}` | JDBC Template | Fallback `"User Tidak Ditemukan"` (Tugas 3) |
| GET | `/users/mybatis/{id}` | MyBatis | Ambil user berdasarkan id |
| GET | `/users/mybatis/email/{email}` | MyBatis | Cari user berdasarkan email (Tugas 2) |
| GET | `/users/jpa/{id}` | JPA/Hibernate | User + Profile via `@OneToOne` (Tugas 4) |
| POST | `/users/jdbc` | JDBC Manual | Simpan user baru (Tugas 1) |
| POST | `/users/jpa` | JPA/Hibernate | Simpan user baru (Tugas 1 & 4) |

Contoh pengujian:

```bash
curl http://localhost:9091/users/jdbc/1
curl http://localhost:9091/users/jdbc-template/999
curl http://localhost:9091/users/mybatis/1
curl "http://localhost:9091/users/mybatis/email/agus@budiluhur.ac.id"
curl http://localhost:9091/users/jpa/1

curl -X POST http://localhost:9091/users/jdbc \
  -H 'Content-Type: application/json' \
  -d '{"username":"citra","email":"citra@budiluhur.ac.id"}'

curl -X POST http://localhost:9091/users/jpa \
  -H 'Content-Type: application/json' \
  -d '{"username":"dewi","email":"dewi@budiluhur.ac.id","profile":{"alamat":"Jl. Ciledug Raya No. 3, Jakarta","nomorTelepon":"081377788899"}}'
```

---

## Jawaban Tugas Mandiri

### Tugas 1 — Perbandingan Kode "Simpan User Baru"

Fitur insert ditambahkan pada `JdbcUserDao.save()` (JDBC manual) dan pada JPA cukup memakai `userRepository.save()` yang sudah diwarisi dari `JpaRepository`.

| Aspek | JDBC Manual (`JdbcUserDao.save`) | JPA (`UserRepository`) |
|-------|----------------------------------|------------------------|
| Kode yang ditulis | **22 baris** (buka koneksi, `PreparedStatement`, bind parameter, `executeUpdate`, ambil generated key, `try/catch`) | **0 baris** implementasi tambahan |
| Pemanggilan di controller | `jdbcDao.save(user)` | `userRepository.save(user)` (1 baris) |
| SQL | Ditulis manual | Dihasilkan Hibernate |
| Mapping hasil | Manual (`ResultSet` → objek) | Otomatis |
| Penanganan koneksi | Manual (`DriverManager`) | Dikelola Spring/JPA |

**Kesimpulan:** untuk operasi insert sederhana, JPA jauh lebih ringkas karena `save()` sudah tersedia. JDBC manual memberi kontrol penuh tetapi menuntut lebih banyak boilerplate.

### Tugas 2 — Kustomisasi Query MyBatis (`findByEmail`)

- `UserMapper.xml` menambahkan `<select id="findByEmail">` dengan parameter `email`.
- `UserMapper.java` menambahkan method `User findByEmail(String email)`.
- Endpoint baru: `GET /users/mybatis/email/{email}`.

```xml
<select id="findByEmail" parameterType="string" resultType="com.test.orm.entity.User">
    SELECT id, username, email FROM users WHERE email = #{email}
</select>
```

Hasil uji:

```json
{"id":1,"username":"agus","email":"agus@budiluhur.ac.id","profile":null}
```

### Tugas 3 — Dynamic Mapping JDBC Template

`JdbcTemplateUserDao.getUserById()` menangkap `EmptyResultDataAccessException` dan mengembalikan `User` kosong dengan username `"User Tidak Ditemukan"`, sehingga aplikasi tidak error saat id tidak ditemukan.

Hasil uji `GET /users/jdbc-template/999`:

```json
{"id":null,"username":"User Tidak Ditemukan","email":null,"profile":null}
```

### Tugas 4 — Relasi Entitas dengan JPA (`@OneToOne`)

- `Profile.java`: `id`, `alamat`, `nomorTelepon`.
- `User.java`: `@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)` + `@JoinColumn(name = "profile_id")`.
- Karena relasi `@OneToOne` bersifat EAGER, data Profile ikut terbawa saat User diambil.

Hasil uji `GET /users/jpa/1`:

```json
{"id":1,"username":"agus","email":"agus@budiluhur.ac.id","profile":{"id":1,"alamat":"Jl. Budi Luhur No. 1, Jakarta","nomorTelepon":"081234567890"}}
```

Hasil `POST /users/jpa` juga otomatis menyimpan Profile (cascade):

```json
{"id":4,"username":"dewi","email":"dewi@budiluhur.ac.id","profile":{"id":3,"alamat":"Jl. Ciledug Raya No. 3, Jakarta","nomorTelepon":"081377788899"}}
```

### Tugas 5 — Troubleshooting Koneksi Database

**Langkah 1 — sengaja membuat konfigurasi salah.** `application-mysql.properties` diisi database `db_tidak_ada` dan password `password_salah`, lalu dijalankan:

```bash
java -jar target/orm-1.0-SNAPSHOT.jar --spring.profiles.active=mysql
```

**Error yang muncul pada log console:**

```text
SQL Error: 1045, SQLState: 28000
Access denied for user 'root'@'localhost' (using password: YES)
...
Application run failed
Caused by: java.sql.SQLException: Access denied for user 'root'@'localhost' (using password: YES)
```

Log lengkap: [`verifikasi/01-error-koneksi.txt`](verifikasi/01-error-koneksi.txt).

**Langkah 2 — perbaikan dengan H2 in-memory.** Konfigurasi default `application.properties` memakai:

```properties
spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
```

Aplikasi berhasil berjalan tanpa MySQL. Log: [`verifikasi/02-h2-berjalan.txt`](verifikasi/02-h2-berjalan.txt).

---

## Hasil Pengujian

Seluruh endpoint diuji dengan `curl` dan berjalan sesuai harapan. Output lengkap ada di [`verifikasi/03-hasil-uji.txt`](verifikasi/03-hasil-uji.txt).

| No | Uji | Hasil |
|----|-----|-------|
| 1 | `GET /users/jdbc/1` | `{"id":1,"username":"agus",...}` |
| 2 | `GET /users/jdbc-template/1` | `{"id":1,"username":"agus",...}` |
| 3 | `GET /users/jdbc-template/999` | `{"username":"User Tidak Ditemukan",...}` |
| 4 | `GET /users/mybatis/1` | `{"id":1,"username":"agus",...}` |
| 5 | `GET /users/mybatis/email/agus@budiluhur.ac.id` | `{"id":1,"username":"agus",...}` |
| 6 | `GET /users/jpa/1` | User + `profile` ikut terbawa |
| 7 | `POST /users/jdbc` | User baru tersimpan (`id=3`) |
| 8 | `POST /users/jpa` | User + Profile baru tersimpan (`id=4`, profile `id=3`) |
| 9 | `GET /users/jpa/4` | User + Profile hasil insert JPA |

---

## Referensi

- Kurniawan, R. (2021). *Belajar Java Enterprise Edition dengan NetBeans dan GlassFish*. Surabaya: Gava Media.
- Janssen, T. (2020). *Hibernate Tips: More than 70 solutions to common Hibernate problems*. CreateSpace.
- Bauch, A., & Geisler, M. (2021). *Spring Boot 2.5: Modern Java Development*. Munich: Hanser Publishers.
- Winand, M. (2017). *SQL Performance Explained*. Vienna: Markus Winand.
- Santosa, E. (2020). *Tutorial Praktis Postman untuk Pengujian REST API*. Jakarta: Elex Media Komputindo.
- Ardiansyah, A., Kurniasih, M., & Indra. *Java Enterprise Programming: Membangun Aplikasi Skala Besar dengan Teknologi Java Modern*. Deepublish Digital.
