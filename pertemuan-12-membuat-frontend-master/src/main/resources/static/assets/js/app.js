(function () {
    "use strict";

    function showError(inputEl, errorEl, message) {
        if (inputEl) {
            inputEl.classList.add("is-invalid");
        }
        if (errorEl) {
            errorEl.textContent = message;
            errorEl.classList.add("visible");
        }
    }

    function clearError(inputEl, errorEl) {
        if (inputEl) {
            inputEl.classList.remove("is-invalid");
        }
        if (errorEl) {
            errorEl.textContent = "";
            errorEl.classList.remove("visible");
        }
    }

    // Toggle sidebar pada layar kecil
    const sidebar = document.getElementById("layout-menu");
    const sidebarOverlay = document.getElementById("sidebarOverlay");
    document.querySelectorAll("[data-sidebar-toggle]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            if (sidebar) {
                sidebar.classList.toggle("open");
            }
            if (sidebarOverlay) {
                sidebarOverlay.classList.toggle("open");
            }
        });
    });

    if (sidebarOverlay) {
        sidebarOverlay.addEventListener("click", function () {
            if (sidebar) {
                sidebar.classList.remove("open");
            }
            sidebarOverlay.classList.remove("open");
        });
    }

    // Validasi real-time NIM (tidak boleh huruf, hanya angka 0-9)
    const nimInput = document.getElementById("nim");
    const nimError = document.getElementById("nimError");
    if (nimInput && !nimInput.readOnly) {
        nimInput.addEventListener("input", function () {
            const raw = nimInput.value;
            const cleaned = raw.replace(/[^0-9]/g, "");
            if (raw !== cleaned) {
                nimInput.value = cleaned;
                showError(nimInput, nimError, "NIM hanya boleh berisi angka (tidak boleh huruf).");
            } else {
                clearError(nimInput, nimError);
            }
        });
    }

    // Validasi real-time Nama Mahasiswa (tidak boleh mengandung angka 0-9)
    const namaInput = document.getElementById("nama");
    const namaError = document.getElementById("namaError");
    if (namaInput) {
        namaInput.addEventListener("input", function () {
            const raw = namaInput.value;
            const cleaned = raw.replace(/[0-9]/g, "");
            if (raw !== cleaned) {
                namaInput.value = cleaned;
                showError(namaInput, namaError, "Nama Mahasiswa tidak boleh mengandung angka.");
            } else {
                clearError(namaInput, namaError);
            }
        });
    }

    // Validasi saat submit form tambah / edit mahasiswa
    const mahasiswaForm = document.getElementById("mahasiswaForm");
    if (mahasiswaForm) {
        mahasiswaForm.addEventListener("submit", function (event) {
            let valid = true;

            if (nimInput && !nimInput.readOnly) {
                const nimVal = nimInput.value.trim();
                if (!nimVal) {
                    showError(nimInput, nimError, "NIM wajib diisi.");
                    valid = false;
                } else if (!/^[0-9]+$/.test(nimVal)) {
                    showError(nimInput, nimError, "NIM hanya boleh berisi angka (tidak boleh huruf).");
                    valid = false;
                } else {
                    clearError(nimInput, nimError);
                }
            }

            if (namaInput) {
                const namaVal = namaInput.value.trim();
                if (!namaVal) {
                    showError(namaInput, namaError, "Nama Mahasiswa wajib diisi.");
                    valid = false;
                } else if (/[0-9]/.test(namaVal)) {
                    showError(namaInput, namaError, "Nama Mahasiswa tidak boleh mengandung angka.");
                    valid = false;
                } else {
                    clearError(namaInput, namaError);
                }
            }

            if (!valid) {
                event.preventDefault();
            }
        });
    }

    // Modal konfirmasi hapus pada halaman daftar mahasiswa & patient
    const deleteModal = document.getElementById("modalDelete");
    const deleteNimInput = document.getElementById("deleteNimInput");
    const deleteNamaInput = document.getElementById("deleteNamaInput");
    const deletePatientIdInput = document.getElementById("patientId");
    const deletePatientNameInput = document.getElementById("patientName");

    document.querySelectorAll("[data-delete-trigger]").forEach(function (button) {
        button.addEventListener("click", function () {
            const nim = button.getAttribute("data-mahasiswa-nim");
            const nama = button.getAttribute("data-mahasiswa-nama");
            if (deleteNimInput) {
                deleteNimInput.value = nim || "";
            }
            if (deleteNamaInput) {
                deleteNamaInput.value = nama || "";
            }
            if (deleteModal) {
                deleteModal.classList.add("open");
            }
        });
    });

    document.querySelectorAll("[data-patient-delete-trigger]").forEach(function (button) {
        button.addEventListener("click", function () {
            const patientId = button.getAttribute("data-patient-id");
            const patientName = button.getAttribute("data-patient-name");
            if (deletePatientIdInput) {
                deletePatientIdInput.value = patientId || "";
            }
            if (deletePatientNameInput) {
                deletePatientNameInput.value = patientName || "";
            }
            if (deleteModal) {
                deleteModal.classList.add("open");
            }
        });
    });

    document.querySelectorAll("[data-modal-close]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            if (deleteModal) {
                deleteModal.classList.remove("open");
            }
        });
    });

    if (deleteModal) {
        deleteModal.addEventListener("click", function (event) {
            if (event.target === deleteModal) {
                deleteModal.classList.remove("open");
            }
        });

        document.addEventListener("keydown", function (event) {
            if (event.key === "Escape" && deleteModal.classList.contains("open")) {
                deleteModal.classList.remove("open");
            }
        });
    }

    // Tombol tutup toast notification
    document.querySelectorAll("[data-toast-close]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            const banner = btn.closest(".toast-banner");
            if (banner) {
                banner.remove();
            }
        });
    });
})();
