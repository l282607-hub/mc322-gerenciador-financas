package br.unicamp.mc322.financas.service;

import br.unicamp.mc322.financas.model.Transacao;
import java.util.List;

public interface EstrategiaRelatorio {
    String gerar(List<Transacao> transacoes);
}
