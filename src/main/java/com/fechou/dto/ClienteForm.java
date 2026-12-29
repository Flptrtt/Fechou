package com.fechou.dto;

import com.fechou.model.Cliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ClienteForm {

    @NotBlank(message = "Informe o nome")
    @Size(max = 120, message = "Use no máximo 120 caracteres")
    private String nome;

    @NotBlank(message = "Informe o telefone")
    @Size(max = 20, message = "Use no máximo 20 caracteres")
    private String telefone;

    @Email(message = "Informe um e-mail válido")
    @Size(max = 160, message = "Use no máximo 160 caracteres")
    private String email;

    public ClienteForm() {
    }

    public ClienteForm(Cliente cliente) {
        this.nome = cliente.getNome();
        this.telefone = cliente.getTelefone();
        this.email = cliente.getEmail();
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = limpar(nome);
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = limpar(telefone);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = limpar(email);
    }

    private static String limpar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}