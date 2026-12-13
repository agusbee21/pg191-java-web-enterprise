package com.srss_frontend.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.srss_frontend.base.model.Status;
import com.srss_frontend.exception.ServiceException;
import com.srss_frontend.mahasiswa.model.Mahasiswa;
import com.srss_frontend.mahasiswa.model.MahasiswaResponse;
import com.srss_frontend.process.MahasiswaProcess;

@Controller
@RequestMapping("/mahasiswa")
public class MahasiswaController {

    private static final List<String> DAFTAR_JURUSAN = List.of(
            "Teknik Informatika",
            "Informatika",
            "Sistem Informasi",
            "Sistem Komputer",
            "Desain Komunikasi Visual",
            "Ilmu Komunikasi",
            "Manajemen",
            "Akuntansi",
            "Hubungan Internasional");

    private final MahasiswaProcess mahasiswaProcess;

    public MahasiswaController(MahasiswaProcess mahasiswaProcess) {
        this.mahasiswaProcess = mahasiswaProcess;
    }

    @ModelAttribute("daftarJurusan")
    public List<String> daftarJurusan() {
        return DAFTAR_JURUSAN;
    }

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "mahasiswa";
    }

    @GetMapping({"", "/"})
    public String getAllMahasiswa(Model model) {
        try {
            MahasiswaResponse mahasiswaResponse = mahasiswaProcess.getAllMahasiswa();
            model.addAttribute("mahasiswaList", mahasiswaResponse.getMahasiswaList());
        } catch (ServiceException se) {
            model.addAttribute("mahasiswaList", null);
            model.addAttribute("errorMessage", se.getMessage());
        } catch (Exception e) {
            model.addAttribute("mahasiswaList", null);
            model.addAttribute("errorMessage", "Tidak dapat terhubung ke server backend API Mahasiswa.");
        }
        return "mahasiswa/showAll";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        if (!model.containsAttribute("mahasiswa")) {
            model.addAttribute("mahasiswa", new Mahasiswa());
        }
        return "mahasiswa/add";
    }

    @PostMapping("/add")
    public String addMahasiswa(
            @ModelAttribute("mahasiswa") Mahasiswa mahasiswa,
            Model model,
            RedirectAttributes redirectAttributes) {
        normalizeInput(mahasiswa);
        Map<String, String> validationErrors = validateMahasiswa(mahasiswa, true);
        if (!validationErrors.isEmpty()) {
            model.addAttribute("validationErrors", validationErrors);
            model.addAttribute("toastMessage", "Periksa kembali data input mahasiswa.");
            model.addAttribute("toastType", "failed");
            return "mahasiswa/add";
        }

        try {
            Status status = mahasiswaProcess.saveMahasiswa(mahasiswa);
            String msg = resolveMessage(status);
            redirectAttributes.addFlashAttribute("toastMessage", "Data mahasiswa berhasil disimpan (" + msg + ")");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage",
                    "We are having server's problem. Sorry for this inconvenience");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/mahasiswa/";
    }

    @GetMapping("/detail")
    public String detailMahasiswa(
            @RequestParam("nim") String nim,
            Model model,
            RedirectAttributes redirectAttributes) {
        return loadMahasiswaView(nim, "mahasiswa/detail", model, redirectAttributes);
    }

    @GetMapping("/detail/{nim}")
    public String detailMahasiswaByPath(
            @PathVariable("nim") String nim,
            Model model,
            RedirectAttributes redirectAttributes) {
        return loadMahasiswaView(nim, "mahasiswa/detail", model, redirectAttributes);
    }

    @GetMapping("/update")
    public String showUpdateForm(
            @RequestParam("nim") String nim,
            Model model,
            RedirectAttributes redirectAttributes) {
        return loadMahasiswaView(nim, "mahasiswa/edit", model, redirectAttributes);
    }

    @GetMapping("/update/{nim}")
    public String showUpdateFormByPath(
            @PathVariable("nim") String nim,
            Model model,
            RedirectAttributes redirectAttributes) {
        return loadMahasiswaView(nim, "mahasiswa/edit", model, redirectAttributes);
    }

    @PostMapping("/update")
    public String updateMahasiswa(
            @ModelAttribute("mahasiswa") Mahasiswa mahasiswa,
            Model model,
            RedirectAttributes redirectAttributes) {
        normalizeInput(mahasiswa);
        Map<String, String> validationErrors = validateMahasiswa(mahasiswa, false);
        if (!validationErrors.isEmpty()) {
            ensureJurusanOption(mahasiswa.getJurusan(), model);
            model.addAttribute("validationErrors", validationErrors);
            model.addAttribute("toastMessage", "Periksa kembali data input mahasiswa.");
            model.addAttribute("toastType", "failed");
            return "mahasiswa/edit";
        }

        try {
            Status status = mahasiswaProcess.updateMahasiswa(mahasiswa.getNim(), mahasiswa);
            String msg = resolveMessage(status);
            redirectAttributes.addFlashAttribute("toastMessage", "Data mahasiswa berhasil diubah (" + msg + ")");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage",
                    "We are having server's problem. Sorry for this inconvenience");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/mahasiswa/";
    }

    @PostMapping("/delete")
    public String deleteMahasiswa(
            @ModelAttribute("mahasiswa") Mahasiswa mahasiswa,
            RedirectAttributes redirectAttributes) {
        String nim = mahasiswa != null && mahasiswa.getNim() != null ? mahasiswa.getNim().trim() : "";
        if (nim.isBlank()) {
            redirectAttributes.addFlashAttribute("toastMessage", "NIM mahasiswa tidak valid untuk dihapus.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/mahasiswa/";
        }

        try {
            Status status = mahasiswaProcess.deleteMahasiswa(nim);
            String msg = resolveMessage(status);
            redirectAttributes.addFlashAttribute("toastMessage",
                    "Data mahasiswa NIM " + nim + " berhasil dihapus (" + msg + ")");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage",
                    "We are having server's problem. Sorry for this inconvenience");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/mahasiswa/";
    }

    private String loadMahasiswaView(
            String nim,
            String viewName,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            Mahasiswa mahasiswa = mahasiswaProcess.getMahasiswaByNim(nim);
            if (mahasiswa == null) {
                redirectAttributes.addFlashAttribute("toastMessage",
                        "Mahasiswa dengan NIM " + nim + " tidak ditemukan");
                redirectAttributes.addFlashAttribute("toastType", "failed");
                return "redirect:/mahasiswa/";
            }
            normalizeGenderLabel(mahasiswa);
            ensureJurusanOption(mahasiswa.getJurusan(), model);
            model.addAttribute("mahasiswa", mahasiswa);
            return viewName;
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage",
                    "We are having server's problem. Sorry for this inconvenience");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/mahasiswa/";
    }

    private void normalizeGenderLabel(Mahasiswa mahasiswa) {
        if ("L".equalsIgnoreCase(mahasiswa.getJenisKelamin())) {
            mahasiswa.setJenisKelamin("Laki-Laki");
        } else if ("P".equalsIgnoreCase(mahasiswa.getJenisKelamin())) {
            mahasiswa.setJenisKelamin("Perempuan");
        }
    }

    private void ensureJurusanOption(String jurusan, Model model) {
        if (jurusan != null && !jurusan.isBlank() && !DAFTAR_JURUSAN.contains(jurusan)) {
            List<String> options = new ArrayList<>(DAFTAR_JURUSAN);
            options.add(jurusan);
            model.addAttribute("daftarJurusan", options);
        }
    }

    private String resolveMessage(Status status) {
        return (status != null && status.getResponseMessage() != null && !status.getResponseMessage().isBlank())
                ? status.getResponseMessage()
                : "Success";
    }

    private void normalizeInput(Mahasiswa mahasiswa) {
        if (mahasiswa.getNim() != null) {
            mahasiswa.setNim(mahasiswa.getNim().trim());
        }
        if (mahasiswa.getNama() != null) {
            mahasiswa.setNama(mahasiswa.getNama().trim());
        }
        if (mahasiswa.getJenisKelamin() != null) {
            mahasiswa.setJenisKelamin(mahasiswa.getJenisKelamin().trim());
        }
        if (mahasiswa.getJurusan() != null) {
            mahasiswa.setJurusan(mahasiswa.getJurusan().trim());
        }
        if (mahasiswa.getAlamat() != null) {
            mahasiswa.setAlamat(mahasiswa.getAlamat().trim());
        }
    }

    private Map<String, String> validateMahasiswa(Mahasiswa mahasiswa, boolean validateNimFormat) {
        Map<String, String> errors = new LinkedHashMap<>();

        if (mahasiswa.getNim() == null || mahasiswa.getNim().isBlank()) {
            errors.put("nim", "NIM wajib diisi.");
        } else if (validateNimFormat && !mahasiswa.getNim().matches("^[0-9]+$")) {
            errors.put("nim", "NIM hanya boleh berisi angka (tidak boleh huruf).");
        }

        if (mahasiswa.getNama() == null || mahasiswa.getNama().isBlank()) {
            errors.put("nama", "Nama Mahasiswa wajib diisi.");
        } else if (mahasiswa.getNama().matches(".*\\d.*")) {
            errors.put("nama", "Nama Mahasiswa tidak boleh mengandung angka.");
        }

        if (mahasiswa.getJenisKelamin() == null || mahasiswa.getJenisKelamin().isBlank()) {
            errors.put("jenisKelamin", "Jenis Kelamin wajib dipilih.");
        }

        if (mahasiswa.getJurusan() == null || mahasiswa.getJurusan().isBlank()) {
            errors.put("jurusan", "Jurusan wajib dipilih.");
        }

        if (mahasiswa.getAlamat() == null || mahasiswa.getAlamat().isBlank()) {
            errors.put("alamat", "Alamat wajib diisi.");
        }

        return errors;
    }
}
