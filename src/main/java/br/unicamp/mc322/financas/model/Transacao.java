package br.unicamp.mc322.financas.model;

import br.unicamp.mc322.financas.exception.TransacaoInvalidaException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public abstract class Transacao implements Validavel {
    private final UUID id;
    private BigDecimal valor;
    private LocalDate data;
    private String descricao;
    private Categoria categoria;

    protected Transacao(BigDecimal valor, LocalDate data, String descricao, Categoria categoria) {
        this(UUID.randomUUID(), valor, data, descricao, categoria);
    }

    protected Transacao(UUID id, BigDecimal valor, LocalDate data, String descricao, Categoria categoria) {
        if (id == null) {
            throw new TransacaoInvalidaException("O identificador da transação não pode ser nulo.");
        }
        this.id = id;
        this.valor = valor;
        this.data = data;
        this.descricao = descricao != null ? descricao.trim() : null;
        this.categoria = categoria;
        validar();
    }

    public UUID getId() {
        return id;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getData() {
        return data;
    }

    public String getDescricao() {
        return descricao;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void atualizarDados(BigDecimal valor, LocalDate data, String descricao, Categoria categoria) {
        BigDecimal valorAntigo = this.valor;
        LocalDate dataAntiga = this.data;
        String descricaoAntiga = this.descricao;
        Categoria categoriaAntiga = this.categoria;

        try {
            this.valor = valor;
            this.data = data;
            this.descricao = descricao != null ? descricao.trim() : null;
            this.categoria = categoria;
            validar();
        } catch (RuntimeException e) {
            this.valor = valorAntigo;
            this.data = dataAntiga;
            this.descricao = descricaoAntiga;
            this.categoria = categoriaAntiga;
            throw e;
        }
    }

    @Override
    public void validar() {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new TransacaoInvalidaException("O valor da transação deve ser maior que zero.");
        }
        if (data == null) {
            throw new TransacaoInvalidaException("A data da transação é obrigatória.");
        }
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new TransacaoInvalidaException("A descrição da transação não pode ser vazia.");
        }
        if (categoria == null) {
            throw new TransacaoInvalidaException("A categoria da transação é obrigatória.");
        }
        if (categoria.getTipo() != tipoEsperado()) {
            throw new TransacaoInvalidaException(
                "A categoria '" + categoria.getNome() + "' não é compatível com o tipo " + tipoEsperado() + "."
            );
        }
    }

    public abstract BigDecimal getImpactoNoSaldo();

    protected abstract TipoCategoria tipoEsperado();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Transacao)) return false;
        Transacao transacao = (Transacao) o;
        return Objects.equals(id, transacao.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
