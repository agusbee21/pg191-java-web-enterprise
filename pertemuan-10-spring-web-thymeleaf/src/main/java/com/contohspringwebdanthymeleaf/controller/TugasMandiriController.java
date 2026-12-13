package com.contohspringwebdanthymeleaf.controller;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class TugasMandiriController {

    // Tugas 1: Profil Mahasiswa
    @GetMapping("/profile")
    public String profile(Model model) {
        model.addAttribute("nama", "Agus Budi Hartoyo");
        model.addAttribute("nim", "2311510420");
        model.addAttribute("jurusan", "Teknik Informatika");
        return "profile";
    }

    // Tugas 2: Pesan Selamat Datang
    @GetMapping("/welcome/{nama}")
    public String welcome(@PathVariable String nama, Model model) {
        model.addAttribute("nama", nama);
        return "welcome";
    }

    // Tugas 3: Daftar Mata Kuliah
    @GetMapping({"/matakuliah", "/mata-kuliah"})
    public String daftarMataKuliah(Model model) {
        List<String> mataKuliah = List.of(
                "Pemrograman Java",
                "Basis Data",
                "Kecerdasan Tiruan",
                "Web Programming"
        );
        model.addAttribute("mataKuliah", mataKuliah);
        return "matakuliah";
    }

    // Tugas 4: Dashboard (CSS & JS dalam satu file)
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("namaUser", "Agus Budi Hartoyo");
        return "dashboard";
    }

    // Tugas 5: Halaman Informasi (CSS & JS terpisah)
    @GetMapping("/info")
    public String info(Model model) {
        model.addAttribute("judul", "Pengenalan Spring Boot");
        model.addAttribute("deskripsi", "Framework Java untuk pengembangan aplikasi web");
        return "info";
    }
}
