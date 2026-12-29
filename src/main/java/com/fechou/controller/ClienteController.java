package com.fechou.controller;

import com.fechou.service.ClienteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("clientes", clienteService.listar());
        return "clientes/lista";
    }

    @GetMapping("/novo")
    public String novo() {
        return "clientes/formulario";
    }

    @PostMapping
    public String cadastrar(@RequestParam String nome,
                            @RequestParam String telefone,
                            @RequestParam String email) {
        clienteService.cadastrar(nome, telefone, email);
        return "redirect:/clientes";
    }
}