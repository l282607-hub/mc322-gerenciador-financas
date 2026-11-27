package br.unicamp.mc322.financas.model;

import br.unicamp.mc322.financas.exception.TransacaoInvalidaException;
import java.util.Objects;
import java.util.UUID;

public class Categoria {
    private final UUID id;
    private String nome;
    private final TipoCategoria tipo;

    public Categoria(String nome, TipoCategoria tipo) {
        this(UUID.randomUUID(), nome, tipo);
    }

    public Categoria(UUID id, String nome, TipoCategoria tipo) {
        if (id == null) {
            throw new TransacaoInvalidaException("O identificador da categoria não pode ser nulo.");
        }
        if (tipo == null) {
            throw new TransacaoInvalidaException("O tipo da categoria é obrigatório.");
        }
        validarNome(nome);
        this.id = id;
        this.nome = nome.trim();
        this.tipo = tipo;
    }

    public UUID getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public TipoCategoria getTipo() {
        return tipo;
    }

    public void renomear(String nome) {
        validarNome(nome);
        this.nome = nome.trim();
    }

    private void validarNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new TransacaoInvalidaException("O nome da categoria não pode ser vazio.");
        }
    }

    @Override
    public String toString() {
        return nome;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Categoria)) return false;
        Categoria categoria = (Categoria) o;
        return Objects.equals(id, categoria.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
