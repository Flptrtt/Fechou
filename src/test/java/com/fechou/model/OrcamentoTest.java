package com.fechou.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fechou.exception.RegraDeNegocioException;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class OrcamentoTest {

    private static final LocalDate HOJE = LocalDate.of(2027, 1, 10);
    private static final LocalDate VALIDADE = LocalDate.of(2027, 1, 20);

    private final Orcamento orcamento = new Orcamento(null, null, 1, "Casamento", VALIDADE);

    private void adicionarItens() {
        orcamento.adicionarItem(new ItemOrcamento("Fotografia", new BigDecimal("8"), "hora", new BigDecimal("250.00")));
        orcamento.adicionarItem(new ItemOrcamento("Álbum", new BigDecimal("1"), "un", new BigDecimal("600.00")));
    }

    @Test
    void subtotalArredondaParaCentavos() {
        ItemOrcamento item = new ItemOrcamento("Tinta", new BigDecimal("1.50"), "litro", new BigDecimal("33.33"));

        // 1,50 x 33,33 = 49,995
        assertThat(item.subtotal()).isEqualTo(new BigDecimal("50.00"));
    }

    @Test
    void totalSomaItensETiraDesconto() {
        adicionarItens();
        orcamento.aplicarDesconto(new BigDecimal("100.00"));

        assertThat(orcamento.calcularTotal()).isEqualByComparingTo("2500.00");
    }

    @Test
    void naoEnviaSemItens() {
        assertThatThrownBy(() -> orcamento.enviar(HOJE)).isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void enviarGeraTokenEBloqueiaEdicao() {
        adicionarItens();
        orcamento.enviar(HOJE);

        assertThat(orcamento.getStatus()).isEqualTo(StatusOrcamento.ENVIADO);
        assertThat(orcamento.getToken()).isNotBlank();
        assertThatThrownBy(this::adicionarItens).isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void aprovaNoUltimoDiaDaValidade() {
        adicionarItens();
        orcamento.enviar(HOJE);
        orcamento.aprovar(VALIDADE);

        assertThat(orcamento.getStatus()).isEqualTo(StatusOrcamento.APROVADO);
    }

    @Test
    void naoAprovaVencido() {
        adicionarItens();
        orcamento.enviar(HOJE);

        assertThatThrownBy(() -> orcamento.aprovar(VALIDADE.plusDays(1))).isInstanceOf(RegraDeNegocioException.class);
        assertThat(orcamento.getStatus()).isEqualTo(StatusOrcamento.ENVIADO);
    }

    @Test
    void recusadoPodeSerReaberto() {
        adicionarItens();
        orcamento.enviar(HOJE);
        orcamento.recusar(HOJE);
        assertThat(orcamento.getStatus()).isEqualTo(StatusOrcamento.RECUSADO);

        orcamento.reabrir();
        assertThat(orcamento.getStatus()).isEqualTo(StatusOrcamento.RASCUNHO);
        assertThat(orcamento.getToken()).isNull();
    }

    @Test
    void naoRecusaRascunho() {
        assertThatThrownBy(() -> orcamento.recusar(HOJE)).isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void aprovadoEFinal() {
        adicionarItens();
        orcamento.enviar(HOJE);
        orcamento.aprovar(HOJE);

        assertThatThrownBy(orcamento::reabrir).isInstanceOf(RegraDeNegocioException.class);
        assertThatThrownBy(() -> orcamento.recusar(HOJE)).isInstanceOf(RegraDeNegocioException.class);
    }
}
