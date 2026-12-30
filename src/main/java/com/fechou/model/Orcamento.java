package com.fechou.model;

import com.fechou.exception.RegraDeNegocioException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
public class Orcamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusOrcamento status = StatusOrcamento.RASCUNHO;

    @Column(nullable = false)
    private LocalDate validade;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal desconto = BigDecimal.ZERO;

    @Column(columnDefinition = "text")
    private String observacoes;

    @Column(unique = true, length = 64)
    private String token;

    @Column(nullable = false, updatable = false)
    private Instant criadoEm = Instant.now();

    private Instant enviadoEm;

    private Instant respondidoEm;

    @Version
    private Long versao;

    @OneToMany(mappedBy = "orcamento", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("posicao")
    private List<ItemOrcamento> itens = new ArrayList<>();

    protected Orcamento() {
    }

    public Orcamento(Usuario usuario, Cliente cliente, Integer numero, String titulo, LocalDate validade) {
        this.usuario = usuario;
        this.cliente = cliente;
        this.numero = numero;
        this.titulo = titulo;
        this.validade = validade;
    }

    public void adicionarItem(ItemOrcamento item) {
        exigirRascunho();
        item.vincular(this, itens.size() + 1);
        itens.add(item);
    }

    public void removerItem(ItemOrcamento item) {
        exigirRascunho();
        itens.remove(item);
        for (int i = 0; i < itens.size(); i++) {
            itens.get(i).vincular(this, i + 1);
        }
    }

    public void aplicarDesconto(BigDecimal desconto) {
        exigirRascunho();
        if (desconto.signum() < 0) {
            throw new RegraDeNegocioException("O desconto não pode ser negativo");
        }
        this.desconto = desconto;
    }

    public BigDecimal somarItens() {
        BigDecimal soma = BigDecimal.ZERO;
        for (ItemOrcamento item : itens) {
            soma = soma.add(item.subtotal());
        }
        return soma;
    }

    public BigDecimal calcularTotal() {
        return somarItens().subtract(desconto);
    }

    public boolean estaVencido(LocalDate hoje) {
        return status == StatusOrcamento.ENVIADO && hoje.isAfter(validade);
    }

    public void enviar(LocalDate hoje) {
        exigirRascunho();
        if (itens.isEmpty()) {
            throw new RegraDeNegocioException("Adicione pelo menos um item antes de enviar");
        }
        if (validade.isBefore(hoje)) {
            throw new RegraDeNegocioException("A validade não pode estar no passado");
        }
        if (desconto.compareTo(somarItens()) >= 0) {
            throw new RegraDeNegocioException("O desconto precisa ser menor que a soma dos itens");
        }
        this.status = StatusOrcamento.ENVIADO;
        this.token = UUID.randomUUID().toString();
        this.enviadoEm = Instant.now();
    }

    public void aprovar(LocalDate hoje) {
        exigirQuePodeResponder(hoje);
        this.status = StatusOrcamento.APROVADO;
        this.respondidoEm = Instant.now();
    }

    public void recusar(LocalDate hoje) {
        exigirQuePodeResponder(hoje);
        this.status = StatusOrcamento.RECUSADO;
        this.respondidoEm = Instant.now();
    }

    public void reabrir() {
        if (status != StatusOrcamento.ENVIADO && status != StatusOrcamento.RECUSADO) {
            throw new RegraDeNegocioException("Só é possível reabrir um orçamento enviado ou recusado");
        }
        this.status = StatusOrcamento.RASCUNHO;
        this.token = null;
        this.enviadoEm = null;
        this.respondidoEm = null;
    }

    private void exigirRascunho() {
        if (status != StatusOrcamento.RASCUNHO) {
            throw new RegraDeNegocioException("Só um rascunho pode ser alterado ou enviado");
        }
    }

    private void exigirQuePodeResponder(LocalDate hoje) {
        if (status != StatusOrcamento.ENVIADO) {
            throw new RegraDeNegocioException("Este orçamento não está aguardando resposta");
        }
        if (estaVencido(hoje)) {
            throw new RegraDeNegocioException("Este orçamento está vencido");
        }
    }

    public Long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Integer getNumero() {
        return numero;
    }

    public String getTitulo() {
        return titulo;
    }

    public StatusOrcamento getStatus() {
        return status;
    }

    public LocalDate getValidade() {
        return validade;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public String getToken() {
        return token;
    }

    public List<ItemOrcamento> getItens() {
        return Collections.unmodifiableList(itens);
    }
}
