package br.unicamp.mc322.financas;

import br.unicamp.mc322.financas.model.Categoria;
import br.unicamp.mc322.financas.model.Despesa;
import br.unicamp.mc322.financas.model.Receita;
import br.unicamp.mc322.financas.model.TipoCategoria;
import br.unicamp.mc322.financas.repository.RepositorioArquivo;
import br.unicamp.mc322.financas.service.GerenciadorFinanceiro;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

class RepositorioArquivoTest {

    @TempDir
    Path tempDir;

    @Test
    void deveSalvarECarregarDadosPreservandoVinculosEEscapeCsv() throws IOException {
        RepositorioArquivo repo = new RepositorioArquivo(tempDir);
        GerenciadorFinanceiro original = new GerenciadorFinanceiro(repo);

        Categoria salario = original.cadastrarCategoria("Salário;Extra", TipoCategoria.RECEITA);
        Categoria lazer = original.cadastrarCategoria("Lazer \"Cinema\"", TipoCategoria.DESPESA);

        original.adicionarTransacao(new Receita(new BigDecimal("4000.00"), LocalDate.of(2026, 11, 1), "Salário mensal", salario));
        original.adicionarTransacao(new Despesa(new BigDecimal("120.00"), LocalDate.of(2026, 11, 10), "Ingresso; pipoca", lazer));
        original.definirLimite(lazer, YearMonth.of(2026, 11), new BigDecimal("200.00"));

        original.salvarDados();

        GerenciadorFinanceiro restaurado = new GerenciadorFinanceiro(repo);
        restaurado.carregarDados();

        assertEquals(2, restaurado.listarCategorias().size());
        assertEquals(2, restaurado.listarTransacoes().size());
        assertEquals(1, restaurado.listarLimites().size());
        assertEquals(new BigDecimal("3880.00"), restaurado.calcularSaldo());
        assertFalse(restaurado.verificarLimite(lazer, YearMonth.of(2026, 11)));
    }
}
