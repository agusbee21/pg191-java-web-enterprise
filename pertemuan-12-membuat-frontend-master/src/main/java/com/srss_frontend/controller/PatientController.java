package com.srss_frontend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.srss_frontend.base.model.Status;
import com.srss_frontend.exception.ServiceException;
import com.srss_frontend.patient.model.Patient;
import com.srss_frontend.patient.model.PatientResponse;
import com.srss_frontend.process.PasienProcess;

@Controller
@RequestMapping("/patient")
public class PatientController {

    private final PasienProcess pasienProcess;

    public PatientController(PasienProcess pasienProcess) {
        this.pasienProcess = pasienProcess;
    }

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "patient";
    }

    @GetMapping({"", "/"})
    public String getAllPatient(Model model) {
        try {
            PatientResponse patientResponse = pasienProcess.getAllPatient();
            model.addAttribute("patients", patientResponse.getPatient());
        } catch (ServiceException se) {
            model.addAttribute("patients", null);
            model.addAttribute("errorMessage", se.getMessage());
        } catch (Exception e) {
            model.addAttribute("patients", null);
            model.addAttribute("errorMessage", "Tidak dapat terhubung ke server backend API Patient (srss-backend).");
        }
        return "patient/showAll";
    }

    @GetMapping("/add")
    public String addPatientForm(Model model) {
        if (!model.containsAttribute("patient")) {
            model.addAttribute("patient", new Patient());
        }
        return "patient/add";
    }

    @PostMapping("/add")
    public String addPatient(
            @ModelAttribute("patient") Patient patient,
            RedirectAttributes redirectAttributes) {
        try {
            Status status = pasienProcess.savePatient(patient);
            redirectAttributes.addFlashAttribute("toastMessage", status.getResponseMessage());
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage",
                    "We are having server's problem. Sorry for this inconvenience");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/patient/";
    }

    @GetMapping("/detail")
    public String detailPatient(
            @RequestParam("id") Long id,
            Model model,
            RedirectAttributes redirectAttributes) {
        return loadPatientView(id, "patient/detail", model, redirectAttributes);
    }

    @GetMapping("/update")
    public String updatePatientForm(
            @RequestParam("id") Long id,
            Model model,
            RedirectAttributes redirectAttributes) {
        return loadPatientView(id, "patient/edit", model, redirectAttributes);
    }

    @PostMapping("/update")
    public String updatePatient(
            @ModelAttribute("patient") Patient patient,
            RedirectAttributes redirectAttributes) {
        try {
            Status status = pasienProcess.updatePatient(patient);
            redirectAttributes.addFlashAttribute("toastMessage", status.getResponseMessage());
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage",
                    "We are having server's problem. Sorry for this inconvenience");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/patient/";
    }

    @PostMapping("/delete")
    public String deletePatientById(
            @ModelAttribute("patient") Patient patient,
            RedirectAttributes redirectAttributes) {
        try {
            Status status = pasienProcess.deletePatientById(patient.getPatientId());
            redirectAttributes.addFlashAttribute("toastMessage", status.getResponseMessage());
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage",
                    "We are having server's problem. Sorry for this inconvenience");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/patient/";
    }

    private String loadPatientView(
            Long id,
            String viewName,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            PatientResponse response = pasienProcess.getPatientById(id);
            if (response == null || response.getPatient() == null || response.getPatient().isEmpty()
                    || response.getPatient().get(0) == null) {
                redirectAttributes.addFlashAttribute("toastMessage", "Patient not found");
                redirectAttributes.addFlashAttribute("toastType", "failed");
                return "redirect:/patient/";
            }
            model.addAttribute("patient", response.getPatient().get(0));
            return viewName;
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage",
                    "We are having server's problem. Sorry for this inconvenience");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/patient/";
    }
}
