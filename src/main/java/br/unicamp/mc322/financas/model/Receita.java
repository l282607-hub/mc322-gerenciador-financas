package br.unicamp.mc322.financas.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class Receita extends Transacao {

    public Receita(BigDecimal valor, LocalDate data, String descricao, Categoria categoria) {
        super(valor, data, descricao, categoria);
    }

    public Receita(UUID id, BigDecimal valor, LocalDate data, String descricao, Categoria categoria) {
        super(id, valor, data, descricao, categoria);
    }

    @Override
    public BigDecimal getImpactoNoSaldo() {
        return getValor();
    }

    @Override
    protected TipoCategoria tipoEsperado() {
        return TipoCategoria.RECEITA;
    }
}
