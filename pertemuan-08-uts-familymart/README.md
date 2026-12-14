# Pertemuan 08 — UTS (RESTful API FamilyMart)

**Mata Kuliah:** Pemrograman Java Web dan Enterprise (PG191, 3 SKS)
**Nama:** Agus Budi Hartoyo
**NIM:** 2311510420
**Program Studi:** Teknik Informatika — Universitas Budi Luhur
**Semester:** Ganjil 2026/2027

Folder ini merupakan hasil **Ujian Tengah Semester (UTS)** berupa aplikasi backend **RESTful API FamilyMart (Minimarket)** dengan 3 entitas master (`Produk`, `Pelanggan`, `Karyawan`), validasi bisnis dan penanganan error terpusat (`ServiceException` + `GlobalExceptionHandler`), unit test JUnit 5 + Mockito, koleksi Postman, bukti pengujian, serta dokumen jawaban teori UTS.

---

## Teknologi

- Java 17
- Spring Boot 4.2.0 (Spring Web, Spring Data JPA)
- MySQL (konfigurasi utama, database `db_familymart`)
- H2 in-memory (otomatis untuk unit test & profil alternatif `h2`)
- JUnit 5 + Mockito (`@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`)
- Postman (koleksi siap impor tersedia di `postman/`)

---

## Arsitektur & Entitas

Alur lapisan aplikasi: **Client (Postman) → Controller → Service → Repository → Database**.

```mermaid
erDiagram
    PRODUK {
        bigint id PK
        string nama
        string kategori
        double harga
        int stok
        string deskripsi
    }
    PELANGGAN {
        bigint id PK
        string nama
        string no_hp
        string alamat
        string email
        date tanggal_daftar
    }
    KARYAWAN {
        bigint id PK
        string nama
        string jabatan
        string no_hp
        double gaji
        date tanggal_masuk
    }
```

| Entitas | Tabel | Atribut (6 atribut/entitas) | Validasi di Service |
|---------|-------|-----------------------------|---------------------|
| `Produk` | `produk` | `id`, `nama`, `kategori`, `harga`, `stok`, `deskripsi` | `nama` tidak kosong, `harga > 0`, `stok >= 0` |
| `Pelanggan` | `pelanggan` | `id`, `nama`, `noHp`, `alamat`, `email`, `tanggalDaftar` | `nama` tidak kosong, `noHp` tidak kosong |
| `Karyawan` | `karyawan` | `id`, `nama`, `jabatan`, `noHp`, `gaji`, `tanggalMasuk` | `nama` tidak kosong, `noHp` tidak kosong, `gaji > 0` |

---

## Struktur Project

```text
pertemuan-08-uts-familymart/
├── pom.xml
├── mvnw / mvnw.cmd
├── README.md
├── dokumen/
│   ├── Dokumen_Teori_UTS.pdf                 # Jawaban teori UTS (PDF)
│   └── Dokumen_Teori_UTS.docx                # Jawaban teori UTS (DOCX)
├── postman/
│   └── familymart.postman_collection.json    # 15 request CRUD + 4 kasus error
├── screenshots/                              # 20 screenshot pengujian (Postman & mvn test)
│   ├── mvn_test.png
│   ├── produk_*.png
│   ├── pelanggan_*.png
│   ├── karyawan_*.png
│   └── error_*.png
└── src/
    ├── main/
    │   ├── java/com/familymart/
    │   │   ├── FamilymartApplication.java
    │   │   ├── entity/                       # Produk, Pelanggan, Karyawan
    │   │   ├── repository/                   # ProdukRepository, PelangganRepository, KaryawanRepository
    │   │   ├── service/                      # ProdukService, PelangganService, KaryawanService
    │   │   ├── controller/                   # ProdukController, PelangganController, KaryawanController
    │   │   ├── model/                        # Status, ResponseWrapper<T>
    │   │   └── exception/                    # ServiceException, GlobalExceptionHandler
    │   └── resources/
    │       ├── application.properties        # MySQL (default db_familymart / env var)
    │       └── application-h2.properties     # H2 in-memory (opsional tanpa MySQL)
    └── test/
        ├── java/com/familymart/
        │   ├── FamilymartApplicationTests.java
        │   ├── controller/                   # ProdukControllerTest, PelangganControllerTest, KaryawanControllerTest
        │   └── exception/                    # GlobalExceptionHandlerTest
        └── resources/
            └── application.properties        # H2 in-memory otomatis saat test
```

---

## Cara Menjalankan

### Opsi 1 — MySQL lokal (konfigurasi utama)

Pastikan MySQL berjalan (database `db_familymart` dibuat otomatis oleh `createDatabaseIfNotExist=true` atau manual via `CREATE DATABASE db_familymart;`):

```bash
cd pertemuan-08-uts-familymart

# Opsional: sesuaikan kredensial via environment variable (default: root / kosong / db_familymart)
export MYSQL_USER=root
export MYSQL_PASSWORD=
export MYSQL_DB=db_familymart

./mvnw spring-boot:run
```

### Opsi 2 — H2 in-memory (tanpa MySQL, untuk pengujian cepat)

```bash
cd pertemuan-08-uts-familymart
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

Aplikasi berjalan di `http://localhost:8080`.

### Menjalankan Unit Test

Unit test memakai **H2 in-memory** (`src/test/resources/application.properties`) sehingga tidak membutuhkan MySQL:

```bash
cd pertemuan-08-uts-familymart
./mvnw test
# atau: mvn clean test
```

---

## Daftar Endpoint CRUD

Pola endpoint seragam untuk `/produk`, `/pelanggan`, dan `/karyawan`:

| Operasi | Metode | Endpoint | Sukses | Gagal |
|---------|--------|----------|--------|-------|
| Tambah data | `POST` | `/{entitas}/add` | `200 OK` | `400 Bad Request` |
| Ambil semua data | `GET` | `/{entitas}/getAll` | `200 OK` | — |
| Ambil satu data | `GET` | `/{entitas}/getById/{id}` | `200 OK` | `400 Bad Request` |
| Ubah data | `PUT` | `/{entitas}/update/{id}` | `200 OK` | `400 Bad Request` |
| Hapus data | `DELETE` | `/{entitas}/deleteById/{id}` | `200 OK` | `400 Bad Request` |

### Format Respons (`ResponseWrapper<T>`)

Contoh respons sukses (`200 OK` — `POST /produk/add`):

```json
{
  "status": {
    "responseCode": "200",
    "responseMessage": "Success"
  },
  "data": {
    "id": 1,
    "nama": "Teh Botol",
    "kategori": "Minuman",
    "harga": 5000.0,
    "stok": 100,
    "deskripsi": "Teh botol kemasan 350ml"
  }
}
```

Contoh respons gagal (`400 Bad Request` — `GET /produk/getById/999` melalui `ServiceException` → `GlobalExceptionHandler`):

```json
{
  "status": {
    "responseCode": "400",
    "responseMessage": "Produk dengan id 999 tidak ditemukan"
  },
  "data": null
}
```

---

## Ringkasan Jawaban Teori UTS

Dokumen lengkap tersedia di [`dokumen/Dokumen_Teori_UTS.pdf`](dokumen/Dokumen_Teori_UTS.pdf) dan [`dokumen/Dokumen_Teori_UTS.docx`](dokumen/Dokumen_Teori_UTS.docx).

1. **Frontend vs Backend & Request-Response Cycle (10 poin):**
   - Menjelaskan perbedaan lokasi eksekusi, tanggung jawab, teknologi, dan pertukaran data JSON antara frontend dan backend.
   - Memetakan alur lengkap `GET /produk/getAll`: Client (Postman) → Tomcat → `DispatcherServlet` → `ProdukController.getAll()` → `ProdukService.getAll()` → `ProdukRepository` (SQL `SELECT * FROM produk`) → `ResponseWrapper` → serialisasi JSON oleh Jackson → HTTP `200 OK` (atau `ServiceException` → `GlobalExceptionHandler` → HTTP `400`).
2. **Spring: IoC, DI, dan Bean (10 poin):**
   - **IoC (Inversion of Control):** pembuatan dan siklus hidup objek diserahkan ke Spring Container (`ApplicationContext`).
   - **DI (Dependency Injection):** dependensi disuntikkan dari luar (mis. `@Autowired ProdukService` di `ProdukController`) untuk *loose coupling* dan kemudahan mocking saat unit test.
   - **Bean & `@Autowired`:** class beranotasi `@RestController`, `@Service`, `@Repository` dikelola container sebagai bean dan dihubungkan otomatis oleh `@Autowired`.
3. **Controller, Service, Repository & CRUD (10 poin):**
   - Peran tiap lapisan (`@RestController`, `@Service`, `@Repository`/`JpaRepository`, `@Entity`) beserta contoh validasi bisnis dan tabel CRUD lengkap `POST`, `GET`, `PUT`, `DELETE`.
   - Pemetaan kesalahan data tidak ditemukan/tidak valid melalui `ServiceException` → `GlobalExceptionHandler` agar respons HTTP `400 Bad Request` seragam.

---

## Pengujian dengan Postman

Import [`postman/familymart.postman_collection.json`](postman/familymart.postman_collection.json) ke Postman:

- Variabel koleksi default: `baseUrl = http://localhost:8080`.
- Total **19 request**: 15 request CRUD (5 endpoint × 3 entitas) + 4 request kasus error (`400 Bad Request`).
- Request **Add** memiliki test script otomatis yang menyimpan `id` hasil pembuatan ke variabel koleksi (`produkId`, `pelangganId`, `karyawanId`), sehingga **GetById**, **Update**, dan **DeleteById** dapat langsung dijalankan berurutan.

---

## Hasil Unit Test & Bukti Screenshot

### Ringkasan Unit Test (`11 Tests — 0 Failures, 0 Errors`)

| Kelas Test | Kasus Uji | Skenario |
|------------|-----------|----------|
| `FamilymartApplicationTests` | `contextLoads` | Verifikasi Spring Context & H2 schema load |
| `ProdukControllerTest` | `testGetAll`, `testAdd`, `testGetByIdTidakDitemukan` | CRUD & `ServiceException` produk (Mockito) |
| `PelangganControllerTest` | `testGetAll`, `testAdd`, `testGetByIdTidakDitemukan` | CRUD & `ServiceException` pelanggan (Mockito) |
| `KaryawanControllerTest` | `testGetAll`, `testAdd`, `testGetByIdTidakDitemukan` | CRUD & `ServiceException` karyawan (Mockito) |
| `GlobalExceptionHandlerTest` | `testServiceExceptionDipetakanMenjadiBadRequest` | Pemetaan `ServiceException` → HTTP `400` + `ResponseWrapper` |

![Hasil mvn test](screenshots/mvn_test.png)

### Bukti Screenshot Pengujian Postman

| Kategori | Bukti Screenshot |
|----------|------------------|
| **Produk (CRUD)** | [Add](screenshots/produk_add.png) · [GetAll](screenshots/produk_getAll.png) · [GetById](screenshots/produk_getById.png) · [Update](screenshots/produk_update.png) · [DeleteById](screenshots/produk_deleteById.png) |
| **Pelanggan (CRUD)** | [Add](screenshots/pelanggan_add.png) · [GetAll](screenshots/pelanggan_getAll.png) · [GetById](screenshots/pelanggan_getById.png) · [Update](screenshots/pelanggan_update.png) · [DeleteById](screenshots/pelanggan_deleteById.png) |
| **Karyawan (CRUD)** | [Add](screenshots/karyawan_add.png) · [GetAll](screenshots/karyawan_getAll.png) · [GetById](screenshots/karyawan_getById.png) · [Update](screenshots/karyawan_update.png) · [DeleteById](screenshots/karyawan_deleteById.png) |
| **Kasus Error (`400`)** | [Produk ID 999](screenshots/error_produk_getById_999.png) · [Harga Produk 0](screenshots/error_produk_add_harga0.png) · [Nama Pelanggan Kosong](screenshots/error_pelanggan_add_nama_kosong.png) · [Gaji Karyawan 0](screenshots/error_karyawan_add_gaji0.png) |
