package com.fechou.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 20)
    private String telefone;

    @Column(length = 160)
    private String email;

    @Column(nullable = false, updatable = false)
    private Instant criadoEm = Instant.now();

    protected Cliente() {
    }

    public Cliente(Usuario usuario, String nome, String telefone, String email) {
        this.usuario = usuario;
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEmail() {
        return email;
    }

    public void atualizar (String nome,String telefone,String email){
        this.nome =nome;
        this.telefone=telefone;
        this.email=email;
    }
}
