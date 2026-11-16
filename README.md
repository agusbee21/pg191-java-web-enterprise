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

## Catatan

- Folder `target/` dan artefak build lain tidak di-commit (lihat `.gitignore`).
- Setiap pertemuan baru ditambahkan sebagai folder `pertemuan-XX-<topik>/`.
