package br.unicamp.mc322.financas.service;

import br.unicamp.mc322.financas.exception.TransacaoInvalidaException;
import br.unicamp.mc322.financas.model.Transacao;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public abstract class Relatorio implements EstrategiaRelatorio {
    private final LocalDate inicio;
    private final LocalDate fim;

    protected Relatorio(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null) {
            throw new TransacaoInvalidaException("As datas inicial e final do relatório são obrigatórias.");
        }
        if (inicio.isAfter(fim)) {
            throw new TransacaoInvalidaException("A data inicial não pode ser posterior à data final.");
        }
        this.inicio = inicio;
        this.fim = fim;
    }

    public LocalDate getInicio() {
        return inicio;
    }

    public LocalDate getFim() {
        return fim;
    }

    protected List<Transacao> filtrarPorPeriodo(List<Transacao> transacoes) {
        return transacoes.stream()
                .filter(t -> !t.getData().isBefore(inicio) && !t.getData().isAfter(fim))
                .collect(Collectors.toList());
    }

    @Override
    public abstract String gerar(List<Transacao> transacoes);
}
