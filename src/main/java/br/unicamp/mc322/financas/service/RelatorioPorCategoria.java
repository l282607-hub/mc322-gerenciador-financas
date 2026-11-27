package br.unicamp.mc322.financas.service;

import br.unicamp.mc322.financas.model.Categoria;
import br.unicamp.mc322.financas.model.TipoCategoria;
import br.unicamp.mc322.financas.model.Transacao;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RelatorioPorCategoria extends Relatorio {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public RelatorioPorCategoria(LocalDate inicio, LocalDate fim) {
        super(inicio, fim);
    }

    @Override
    public String gerar(List<Transacao> transacoes) {
        List<Transacao> filtradas = filtrarPorPeriodo(transacoes);

        Map<Categoria, BigDecimal> totaisReceitas = new LinkedHashMap<>();
        Map<Categoria, BigDecimal> totaisDespesas = new LinkedHashMap<>();
        BigDecimal somaReceitas = BigDecimal.ZERO;
        BigDecimal somaDespesas = BigDecimal.ZERO;

        for (Transacao t : filtradas) {
            Categoria cat = t.getCategoria();
            if (cat.getTipo() == TipoCategoria.RECEITA) {
                totaisReceitas.put(cat, totaisReceitas.getOrDefault(cat, BigDecimal.ZERO).add(t.getValor()));
                somaReceitas = somaReceitas.add(t.getValor());
            } else {
                totaisDespesas.put(cat, totaisDespesas.getOrDefault(cat, BigDecimal.ZERO).add(t.getValor()));
                somaDespesas = somaDespesas.add(t.getValor());
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== RELATÓRIO POR CATEGORIA ===\n");
        sb.append("Período: ").append(getInicio().format(FORMATTER))
          .append(" a ").append(getFim().format(FORMATTER)).append("\n\n");

        sb.append("--- RECEITAS ---\n");
        if (totaisReceitas.isEmpty()) {
            sb.append("Nenhuma receita no período.\n");
        } else {
            for (Map.Entry<Categoria, BigDecimal> entry : totaisReceitas.entrySet()) {
                sb.append(String.format("%-25s: R$ %.2f%n", entry.getKey().getNome(), entry.getValue()));
            }
        }
        sb.append(String.format("Total Receitas:            R$ %.2f%n\n", somaReceitas));

        sb.append("--- DESPESAS ---\n");
        if (totaisDespesas.isEmpty()) {
            sb.append("Nenhuma despesa no período.\n");
        } else {
            for (Map.Entry<Categoria, BigDecimal> entry : totaisDespesas.entrySet()) {
                sb.append(String.format("%-25s: R$ %.2f%n", entry.getKey().getNome(), entry.getValue()));
            }
        }
        sb.append(String.format("Total Despesas:            R$ %.2f%n", somaDespesas));

        return sb.toString();
    }
}
