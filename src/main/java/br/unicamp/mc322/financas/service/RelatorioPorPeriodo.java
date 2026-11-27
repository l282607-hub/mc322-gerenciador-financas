package br.unicamp.mc322.financas.service;

import br.unicamp.mc322.financas.model.Receita;
import br.unicamp.mc322.financas.model.Despesa;
import br.unicamp.mc322.financas.model.Transacao;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

public class RelatorioPorPeriodo extends Relatorio {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public RelatorioPorPeriodo(LocalDate inicio, LocalDate fim) {
        super(inicio, fim);
    }

    @Override
    public String gerar(List<Transacao> transacoes) {
        List<Transacao> filtradas = filtrarPorPeriodo(transacoes);
        filtradas.sort(Comparator.comparing(Transacao::getData));

        BigDecimal totalReceitas = BigDecimal.ZERO;
        BigDecimal totalDespesas = BigDecimal.ZERO;
        BigDecimal saldoPeriodo = BigDecimal.ZERO;

        StringBuilder sb = new StringBuilder();
        sb.append("=== RELATÓRIO POR PERÍODO ===\n");
        sb.append("Período: ").append(getInicio().format(FORMATTER))
          .append(" a ").append(getFim().format(FORMATTER)).append("\n\n");

        if (filtradas.isEmpty()) {
            sb.append("Nenhuma transação encontrada no período.\n");
        } else {
            for (Transacao t : filtradas) {
                String tipo = (t instanceof Receita) ? "[RECEITA]" : "[DESPESA]";
                sb.append(String.format("%s %s | %-20s | %-15s | R$ %.2f%n",
                        t.getData().format(FORMATTER),
                        tipo,
                        t.getDescricao(),
                        t.getCategoria().getNome(),
                        t.getValor()));

                if (t instanceof Receita) {
                    totalReceitas = totalReceitas.add(t.getValor());
                } else if (t instanceof Despesa) {
                    totalDespesas = totalDespesas.add(t.getValor());
                }
                saldoPeriodo = saldoPeriodo.add(t.getImpactoNoSaldo());
            }
        }

        sb.append("\n--------------------------------------------------\n");
        sb.append(String.format("Total de Receitas: R$ %.2f%n", totalReceitas));
        sb.append(String.format("Total de Despesas: R$ %.2f%n", totalDespesas));
        sb.append(String.format("Saldo do Período:  R$ %.2f%n", saldoPeriodo));

        return sb.toString();
    }
}
