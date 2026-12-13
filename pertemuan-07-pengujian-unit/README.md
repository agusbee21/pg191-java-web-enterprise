# Pertemuan 07 — Pengujian Unit/Kode (Unit Testing)

**Mata Kuliah:** Pemrograman Java Web dan Enterprise (PG191, 3 SKS)
**Nama:** Agus Budi Hartoyo
**NIM:** 2311510420
**Program Studi:** Teknik Informatika — Universitas Budi Luhur
**Semester:** Ganjil 2026/2027

Folder ini berisi implementasi **Unit Testing** menggunakan **JUnit 5** dan **Mockito** untuk aplikasi backend SRSS (`PatientController` dan `PatientService`) beserta jawaban lengkap **Tugas Mandiri Pertemuan 07** (Slide 18).

---

## Teknologi

- Java 17
- Spring Boot 3.4.5 (Web, Spring Data JPA, Spring Boot Starter Test)
- JUnit 5 (Jupiter)
- Mockito 5 (`@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`, `ArgumentCaptor`)
- H2 Database (opsional untuk pengujian/running lokal tanpa MySQL)

---

## Struktur Project

```
pertemuan-07-pengujian-unit/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/srss/backend/
│   │   │   ├── SrssBackendApplication.java
│   │   │   ├── base/model/
│   │   │   │   ├── Status.java
│   │   │   │   └── PatientResponse.java
│   │   │   ├── entity/Patient.java
│   │   │   ├── exception/ServiceException.java
│   │   │   ├── repository/PatientRepository.java
│   │   │   ├── service/PatientService.java
│   │   │   └── controller/PatientController.java
│   │   └── resources/application.properties
│   └── test/
│       └── java/com/srss/backend/
│           ├── controller/PatientControllerTest.java   # 6 unit test (mock PatientService)
│           └── service/PatientServiceTest.java         # 11 unit test (mock PatientRepository)
└── verifikasi/
    ├── 01-mvn-test.txt                                 # Output lengkap mvn clean test
    └── 02-screenshot-mvn-test.png                      # Screenshot hasil mvn clean test
```

---

## Cara Menjalankan Unit Test

```bash
cd pertemuan-07-pengujian-unit
mvn clean test
```

Atau untuk menjalankan test sekaligus build JAR:

```bash
cd pertemuan-07-pengujian-unit
mvn clean package
```

> Catatan: `pom.xml` menyertakan konfigurasi `-javaagent` ByteBuddy pada `maven-surefire-plugin` agar Mockito 5 berjalan stabil tanpa peringatan *dynamic self-attach* pada JDK 17+.

---

## Jawaban Tugas Mandiri (Slide 18)

### 1. Peran Mocking
**Pertanyaan:** *Mengapa kita memakai mock daripada objek/database asli saat menguji Controller?*

**Jawaban:**
- **Isolasi unit yang diuji:** Unit test pada `PatientController` hanya bertujuan memverifikasi logika di layer Controller (pemetaan HTTP status code, pembentukan objek `Status` / `PatientResponse`, dan penanganan exception), bukan logika di `PatientService` atau query database. Jika memakai objek/database asli, kegagalan di database akan membuat test Controller gagal padahal kode Controller benar.
- **Kecepatan eksekusi:** Tanpa koneksi jaringan, driver JDBC, Hibernate, atau I/O database, seluruh test berjalan dalam hitungan milidetik sehingga umpan balik saat pengembangan sangat cepat.
- **Deterministik & aman:** Hasil test tidak bergantung pada isi database yang bisa berubah-ubah dan tidak meninggalkan data kotor (*side effect*) di database pengembangan maupun produksi.
- **Mudah mensimulasikan skenario kesalahan:** Kondisi seperti `ServiceException` (`not found`) atau kegagalan server (`RuntimeException` / `500 Internal Server Error`) dapat disimulasikan secara terkontrol memakai `doThrow(...)`, yang sulit direproduksi secara konsisten di database asli.

---

### 2. Prinsip AAA (Arrange–Act–Assert)
**Pertanyaan:** *Pada `testGetAllPatient()`, tuliskan bagian kode yang termasuk Arrange, Act, dan Assert.*

**Jawaban:**
```java
@Test
void testGetAllPatient() {
    // ===== ARRANGE =====
    // Menyiapkan data uji dan mengatur perilaku mock (stubbing)
    List<Patient> patients = Arrays.asList(samplePatient);
    when(patientService.getAllPatient()).thenReturn(patients);

    // ===== ACT =====
    // Menjalankan method pada unit yang sedang diuji
    ResponseEntity<?> response = (ResponseEntity<?>) patientController.getAllPatient();
    PatientResponse patientResponse = (PatientResponse) response.getBody();

    // ===== ASSERT =====
    // Memverifikasi hasil keluaran sesuai dengan ekspektasi
    assertNotNull(patientResponse);
    assertEquals(1, patientResponse.getPatient().size());
    assertEquals("John Doe", patientResponse.getPatient().get(0).getPatientName());
}
```

- **Arrange:** Menyiapkan `List<Patient> patients` dan men-stub `when(patientService.getAllPatient()).thenReturn(patients)`.
- **Act:** Memanggil `patientController.getAllPatient()` dan mengekstrak `response.getBody()` menjadi `PatientResponse`.
- **Assert:** Memastikan `patientResponse` tidak `null`, ukuran list adalah `1`, dan nama pasien pertama adalah `"John Doe"`.

---

### 3. Fungsi Anotasi (`@Mock`, `@InjectMocks`, `@Test`)
**Pertanyaan:** *Jelaskan fungsi `@Mock`, `@InjectMocks`, dan `@Test` dalam kode yang dipelajari.*

**Jawaban:**
| Anotasi | Asal Library | Fungsi |
|---------|--------------|--------|
| `@Mock` | Mockito (`org.mockito.Mock`) | Membuat objek tiruan (*mock object*) untuk dependensi eksternal (misalnya `PatientService` pada `PatientControllerTest`, atau `PatientRepository` pada `PatientServiceTest`). Perilakunya dapat diatur lewat stubbing (`when(...).thenReturn(...)`, `doNothing()`, `doThrow(...)`) tanpa menjalankan implementasi asli. |
| `@InjectMocks` | Mockito (`org.mockito.InjectMocks`) | Membuat instance nyata dari kelas yang diuji (*System Under Test*, misalnya `PatientController` atau `PatientService`) sekaligus menyuntikkan secara otomatis seluruh field bertanda `@Mock` ke dalamnya (melalui constructor, setter, atau field injection). |
| `@Test` | JUnit 5 (`org.junit.jupiter.api.Test`) | Menandai sebuah method sebagai kasus uji (*test case*) yang akan ditemukan dan dieksekusi oleh JUnit 5 test runner (baik melalui IDE maupun Maven Surefire saat `mvn test`). |

---

### 4. Skenario Ekstrem untuk `updatePatient(Long patientId, Patient patient)`
**Pertanyaan:** *Berikan 2 skenario uji baru untuk `updatePatient(Long patientId, Patient patient)` selain skenario normal dan "not found".*

**Jawaban:**
1. **Payload `patient` bernilai `null` atau field wajib kosong (`patientName` kosong/blank):**
   - **Tujuan:** Memastikan service menolak data tidak valid sebelum mengakses repository (`findById` / `save` tidak boleh dipanggil) dan melempar `ServiceException` sehingga controller mengembalikan `400 Bad Request`.
   - **Implementasi:** `PatientServiceTest.testUpdatePatientNullPayloadThrowsServiceException()` dan `testUpdatePatientBlankNameThrowsServiceException()`.
2. **Parameter `patientId` tidak valid (`null` atau bernilai negatif / `<= 0`, misalnya `-5L`):**
   - **Tujuan:** Menguji batas ekstrem input ID (*boundary/invalid input*) agar tidak memicu query database sia-sia dan langsung melempar `ServiceException("Invalid patient id")`.
   - **Implementasi:** `PatientServiceTest.testUpdatePatientInvalidIdThrowsServiceException()`.
3. *(Tambahan pada Controller)* **Kegagalan tak terduga di layer bawah (`RuntimeException`, misalnya koneksi database terputus):**
   - **Tujuan:** Memastikan `PatientController.updatePatient` menangkap `Exception` umum dan mengembalikan `500 Internal Server Error` beserta pesan ramah pengguna.
   - **Implementasi:** `PatientControllerTest.testUpdatePatientUnexpectedErrorReturns500()`.

---

### 5. Evaluasi dan Perbaikan (Subbab 7.5)
**Pertanyaan:** *Jika test gagal karena logic error, langkah apa saja yang harus dilakukan berdasarkan 7.5?*

**Jawaban:**
Berdasarkan subbab **7.5 Evaluasi dan Perbaikan**, langkah sistematis yang harus dilakukan adalah:
1. **Identifikasi Bug dan Anomali:** Baca laporan error dari JUnit/Maven (expected vs actual, stack trace), gunakan log atau debugger untuk melacak akar penyebab *logic error* pada kode produksi, lalu tentukan langkah perbaikannya.
2. **Peningkatan Kualitas Pengujian:** Periksa apakah ada cabang logika, kasus batas (*edge case*), atau kondisi error terkait yang belum tercakup; tambahkan kasus uji baru untuk memastikan bug serupa tidak terlewat di masa depan.
3. **Refactoring Kode:** Jika *logic error* muncul karena method terlalu panjang, bercabang rumit, atau sulit diuji (*tightly coupled*), sederhanakan struktur kode agar lebih modular, bersih, dan mudah dipelihara tanpa mengubah perilaku yang diharapkan.
4. **Pengujian Ulang (*Regression Testing*):** Jalankan kembali seluruh rangkaian unit test (`mvn test`) setelah perbaikan dan refactoring untuk memverifikasi bahwa test yang gagal kini lulus (`Failures: 0, Errors: 0`) dan tidak menimbulkan bug baru pada fungsionalitas lain.

---

### 6. Praktik — Unit Test `PatientService` (Mock `PatientRepository`)

Unit test dibuat pada [`src/test/java/com/srss/backend/service/PatientServiceTest.java`](src/test/java/com/srss/backend/service/PatientServiceTest.java) dengan mem-mock `PatientRepository`, dilengkapi dengan [`PatientControllerTest.java`](src/test/java/com/srss/backend/controller/PatientControllerTest.java).

#### Daftar Kasus Uji (`mvn clean test`)

| Kelas Test | Kasus Uji | Skenario | Hasil |
|------------|-----------|----------|-------|
| `PatientControllerTest` | `testGetAllPatient` | Normal ambil semua pasien (`200 OK`) | PASS |
| `PatientControllerTest` | `testAddPatient` | Normal tambah pasien (`200 OK`) | PASS |
| `PatientControllerTest` | `testUpdatePatient` | Normal ubah pasien (`200 OK`) | PASS |
| `PatientControllerTest` | `testDeletePatientById` | Normal hapus pasien (`200 OK`) | PASS |
| `PatientControllerTest` | `testUpdatePatientNotFound` | Error `ServiceException` (`400 Bad Request`) | PASS |
| `PatientControllerTest` | `testUpdatePatientUnexpectedErrorReturns500` | Ekstrem `RuntimeException` (`500 Internal Server Error`) | PASS |
| `PatientServiceTest` | `testGetAllPatient` | Normal `findAll()` mengembalikan 1 pasien | PASS |
| `PatientServiceTest` | `testGetAllPatientEmpty` | Batas `findAll()` mengembalikan list kosong | PASS |
| `PatientServiceTest` | `testSavePatientSuccess` | Normal `save()` dipanggil 1 kali | PASS |
| `PatientServiceTest` | `testSavePatientBlankNameThrowsServiceException` | Error nama pasien kosong → `ServiceException`, `save()` tidak dipanggil | PASS |
| `PatientServiceTest` | `testUpdatePatientSuccessPreservesIdAndPatientNumber` | Normal update mempertahankan `patientId` & `patientNumber` lama | PASS |
| `PatientServiceTest` | `testUpdatePatientNotFoundThrowsServiceException` | Error ID tidak ditemukan → `ServiceException`, `save()` tidak dipanggil | PASS |
| `PatientServiceTest` | `testUpdatePatientNullPayloadThrowsServiceException` | Ekstrem payload `null` → `ServiceException` | PASS |
| `PatientServiceTest` | `testUpdatePatientInvalidIdThrowsServiceException` | Ekstrem ID negatif (`-5L`) → `ServiceException` | PASS |
| `PatientServiceTest` | `testUpdatePatientBlankNameThrowsServiceException` | Ekstrem nama pasien kosong → `ServiceException` | PASS |
| `PatientServiceTest` | `testDeletePatientByIdSuccess` | Normal hapus pasien (`existsById` + `deleteById`) | PASS |
| `PatientServiceTest` | `testDeletePatientByIdNotFoundThrowsServiceException` | Error hapus ID tidak ditemukan → `ServiceException`, `deleteById` tidak dipanggil | PASS |

**Ringkasan eksekusi:** `Tests run: 17, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS`.

Log lengkap: [`verifikasi/01-mvn-test.txt`](verifikasi/01-mvn-test.txt)

#### Screenshot Hasil `mvn clean test`

![Screenshot hasil mvn clean test](verifikasi/02-screenshot-mvn-test.png)

---

## Referensi

- Arifin, M. (2022). *Panduan Pengujian Perangkat Lunak bagi Pengembang*. Jakarta: TechPress.
- Gulati, S., & Sharma, A. (2017). *Java Unit Testing with JUnit 5, Mockito, and AssertJ*. New York: Apress.
- Meszaros, G. (2007). *xUnit Test Patterns: Refactoring Test Code*. Boston: Addison-Wesley.
- Schildt, H. (2018). *Java: The Complete Reference, Eleventh Edition*. McGraw-Hill Education.
- Andriansyah, T. (2022). *Tutorial Spring Boot: Studi Kasus Aplikasi Inventaris*. Jakarta: Elex Media Komputindo.
- Pivotal Software. *Spring Boot Testing Documentation*. https://spring.io.
- Kurniawan, R. (2021). *Belajar Java Enterprise Edition dengan NetBeans dan GlassFish*. Surabaya: Gava Media.
- Ardiansyah, A., Kurniasih, M., & Indra. *Java Enterprise Programming: Membangun Aplikasi Skala Besar dengan Teknologi Java Modern*. Deepublish Digital.
