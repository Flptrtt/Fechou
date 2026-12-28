package com.fechou.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SobreController {

    @GetMapping("/sobre")
    public String sobre(Model model) {
        model.addAttribute("sobre", "Pagina sobre funcionando!");
        return "sobre";
    }
}