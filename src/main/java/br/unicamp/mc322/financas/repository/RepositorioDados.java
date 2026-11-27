package br.unicamp.mc322.financas.repository;

import br.unicamp.mc322.financas.model.Categoria;
import br.unicamp.mc322.financas.model.LimiteGasto;
import br.unicamp.mc322.financas.model.Transacao;
import java.io.IOException;
import java.util.List;

public interface RepositorioDados {
    void salvar(List<Transacao> transacoes, List<Categoria> categorias, List<LimiteGasto> limites) throws IOException;
    List<Categoria> carregarCategorias() throws IOException;
    List<Transacao> carregarTransacoes(List<Categoria> categorias) throws IOException;
    List<LimiteGasto> carregarLimites(List<Categoria> categorias) throws IOException;
}
