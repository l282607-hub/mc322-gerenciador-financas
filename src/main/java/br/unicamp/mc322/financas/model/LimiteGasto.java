package br.unicamp.mc322.financas.model;

import br.unicamp.mc322.financas.exception.LimiteInvalidoException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Objects;
import java.util.UUID;

public class LimiteGasto implements Validavel {
    private final UUID id;
    private final Categoria categoria;
    private final YearMonth mes;
    private BigDecimal valorMaximo;

    public LimiteGasto(Categoria categoria, YearMonth mes, BigDecimal valorMaximo) {
        this(UUID.randomUUID(), categoria, mes, valorMaximo);
    }

    public LimiteGasto(UUID id, Categoria categoria, YearMonth mes, BigDecimal valorMaximo) {
        if (id == null) {
            throw new LimiteInvalidoException("O identificador do limite não pode ser nulo.");
        }
        this.id = id;
        this.categoria = categoria;
        this.mes = mes;
        this.valorMaximo = valorMaximo;
        validar();
    }

    public UUID getId() {
        return id;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public YearMonth getMes() {
        return mes;
    }

    public BigDecimal getValorMaximo() {
        return valorMaximo;
    }

    public void alterarValorMaximo(BigDecimal valorMaximo) {
        BigDecimal valorAntigo = this.valorMaximo;
        try {
            this.valorMaximo = valorMaximo;
            validar();
        } catch (RuntimeException e) {
            this.valorMaximo = valorAntigo;
            throw e;
        }
    }

    public boolean foiAtingido(BigDecimal gasto) {
        if (gasto == null) {
            return false;
        }
        return gasto.compareTo(valorMaximo) >= 0;
    }

    @Override
    public void validar() {
        if (categoria == null) {
            throw new LimiteInvalidoException("A categoria do limite é obrigatória.");
        }
        if (categoria.getTipo() != TipoCategoria.DESPESA) {
            throw new LimiteInvalidoException("Limites de gastos só podem ser definidos para categorias de DESPESA.");
        }
        if (mes == null) {
            throw new LimiteInvalidoException("O mês de referência do limite é obrigatório.");
        }
        if (valorMaximo == null || valorMaximo.compareTo(BigDecimal.ZERO) <= 0) {
            throw new LimiteInvalidoException("O valor máximo do limite deve ser maior que zero.");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LimiteGasto)) return false;
        LimiteGasto that = (LimiteGasto) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
