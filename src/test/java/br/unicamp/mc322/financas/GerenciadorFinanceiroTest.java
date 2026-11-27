package br.unicamp.mc322.financas;

import br.unicamp.mc322.financas.exception.LimiteInvalidoException;
import br.unicamp.mc322.financas.exception.TransacaoInvalidaException;
import br.unicamp.mc322.financas.model.Categoria;
import br.unicamp.mc322.financas.model.Despesa;
import br.unicamp.mc322.financas.model.Receita;
import br.unicamp.mc322.financas.model.TipoCategoria;
import br.unicamp.mc322.financas.repository.RepositorioArquivo;
import br.unicamp.mc322.financas.service.GerenciadorFinanceiro;
import br.unicamp.mc322.financas.service.RelatorioPorCategoria;
import br.unicamp.mc322.financas.service.RelatorioPorPeriodo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

class GerenciadorFinanceiroTest {

    @TempDir
    Path tempDir;

    private GerenciadorFinanceiro gerenciador;
    private Categoria catSalario;
    private Categoria catAlimentacao;

    @BeforeEach
    void setUp() {
        gerenciador = new GerenciadorFinanceiro(new RepositorioArquivo(tempDir));
        catSalario = gerenciador.cadastrarCategoria("Salário", TipoCategoria.RECEITA);
        catAlimentacao = gerenciador.cadastrarCategoria("Alimentação", TipoCategoria.DESPESA);
    }

    @Test
    void deveCalcularSaldoPolimorficoCorretamente() {
        Receita r = new Receita(new BigDecimal("3000.00"), LocalDate.of(2026, 11, 5), "Pagamento", catSalario);
        Despesa d = new Despesa(new BigDecimal("450.50"), LocalDate.of(2026, 11, 10), "Supermercado", catAlimentacao);

        gerenciador.adicionarTransacao(r);
        gerenciador.adicionarTransacao(d);

        assertEquals(new BigDecimal("2549.50"), gerenciador.calcularSaldo());
    }

    @Test
    void deveLancarExcecaoParaCategoriaIncompativelOuValorInvalido() {
        assertThrows(TransacaoInvalidaException.class, () ->
                new Receita(new BigDecimal("100.00"), LocalDate.now(), "Erro", catAlimentacao)
        );

        assertThrows(TransacaoInvalidaException.class, () ->
                new Despesa(BigDecimal.ZERO, LocalDate.now(), "Zero", catAlimentacao)
        );
    }

    @Test
    void deveEditarEExcluirTransacao() {
        Despesa d = new Despesa(new BigDecimal("100.00"), LocalDate.of(2026, 11, 12), "Almoço", catAlimentacao);
        gerenciador.adicionarTransacao(d);

        gerenciador.editarTransacao(d.getId(), new BigDecimal("150.00"), LocalDate.of(2026, 11, 13), "Jantar", catAlimentacao);
        assertEquals(new BigDecimal("-150.00"), gerenciador.calcularSaldo());

        gerenciador.removerTransacao(d.getId());
        assertEquals(BigDecimal.ZERO, gerenciador.calcularSaldo());
    }

    @Test
    void deveBloquearExclusaoDeCategoriaEmUso() {
        Despesa d = new Despesa(new BigDecimal("50.00"), LocalDate.now(), "Lanche", catAlimentacao);
        gerenciador.adicionarTransacao(d);

        assertThrows(TransacaoInvalidaException.class, () ->
                gerenciador.excluirCategoria(catAlimentacao.getId())
        );
    }

    @Test
    void deveVerificarLimiteMensalEDispararAlertaSemBloquear() {
        YearMonth nov2026 = YearMonth.of(2026, 11);
        gerenciador.definirLimite(catAlimentacao, nov2026, new BigDecimal("500.00"));

        gerenciador.adicionarTransacao(new Despesa(new BigDecimal("300.00"), LocalDate.of(2026, 11, 5), "Mercado 1", catAlimentacao));
        assertFalse(gerenciador.verificarLimite(catAlimentacao, nov2026));

        gerenciador.adicionarTransacao(new Despesa(new BigDecimal("250.00"), LocalDate.of(2026, 11, 20), "Mercado 2", catAlimentacao));
        assertTrue(gerenciador.verificarLimite(catAlimentacao, nov2026));
        assertEquals(new BigDecimal("550.00"), gerenciador.calcularGastos(catAlimentacao, nov2026));
    }

    @Test
    void deveLancarExcecaoParaLimiteInvalido() {
        assertThrows(LimiteInvalidoException.class, () ->
                gerenciador.definirLimite(catSalario, YearMonth.of(2026, 11), new BigDecimal("1000.00"))
        );
        assertThrows(LimiteInvalidoException.class, () ->
                gerenciador.definirLimite(catAlimentacao, YearMonth.of(2026, 11), new BigDecimal("-10.00"))
        );
    }

    @Test
    void deveGerarRelatoriosPorPeriodoECategoria() {
        LocalDate d1 = LocalDate.of(2026, 11, 1);
        LocalDate d2 = LocalDate.of(2026, 11, 30);

        gerenciador.adicionarTransacao(new Receita(new BigDecimal("2000.00"), LocalDate.of(2026, 11, 5), "Salário", catSalario));
        gerenciador.adicionarTransacao(new Despesa(new BigDecimal("300.00"), LocalDate.of(2026, 11, 15), "Feira", catAlimentacao));

        String relPeriodo = gerenciador.gerarRelatorio(new RelatorioPorPeriodo(d1, d2));
        assertTrue(relPeriodo.contains("RELATÓRIO POR PERÍODO"));
        assertTrue(relPeriodo.contains("1700"));

        String relCategoria = gerenciador.gerarRelatorio(new RelatorioPorCategoria(d1, d2));
        assertTrue(relCategoria.contains("RELATÓRIO POR CATEGORIA"));
        assertTrue(relCategoria.contains("Alimentação"));
    }
}
