package com.fechou.controller;

import com.fechou.dto.ClienteForm;
import com.fechou.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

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
    public String novo(Model model) {
        model.addAttribute("form", new ClienteForm());
        return "clientes/formulario";
    }

    @PostMapping
    public String cadastrar(@Valid @ModelAttribute("form") ClienteForm form, BindingResult resultado) {
        if (resultado.hasErrors()) {
            return "clientes/formulario";
        }
        clienteService.cadastrar(form);
        return "redirect:/clientes";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("form", new ClienteForm(clienteService.buscar(id)));
        model.addAttribute("clienteId", id);
        return "clientes/formulario";
    }

    @PostMapping("/{id}")
    public String salvarEdicao(@PathVariable Long id,
                               @Valid @ModelAttribute("form") ClienteForm form,
                               BindingResult resultado,
                               Model model) {
        if (resultado.hasErrors()) {
            model.addAttribute("clienteId", id);
            return "clientes/formulario";
        }
        clienteService.editar(id, form);
        return "redirect:/clientes";
    }
}