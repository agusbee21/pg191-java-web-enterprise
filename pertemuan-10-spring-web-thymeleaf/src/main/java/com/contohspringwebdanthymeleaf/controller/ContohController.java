package com.contohspringwebdanthymeleaf.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ContohController {

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("namaMahasiswa", "Agus Budi Hartoyo");
        model.addAttribute("nim", "2311510420");
        return "index";
    }

    @GetMapping("/hello")
    public String hello(Model model) {
        model.addAttribute("name", "Ajie");
        return "greeting";
    }
}
