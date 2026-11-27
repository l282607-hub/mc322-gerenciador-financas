package br.unicamp.mc322.financas.service;

import br.unicamp.mc322.financas.exception.LimiteInvalidoException;
import br.unicamp.mc322.financas.exception.TransacaoInvalidaException;
import br.unicamp.mc322.financas.model.Categoria;
import br.unicamp.mc322.financas.model.Despesa;
import br.unicamp.mc322.financas.model.LimiteGasto;
import br.unicamp.mc322.financas.model.TipoCategoria;
import br.unicamp.mc322.financas.model.Transacao;
import br.unicamp.mc322.financas.repository.RepositorioDados;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class GerenciadorFinanceiro {
    private final List<Transacao> transacoes;
    private final List<Categoria> categorias;
    private final List<LimiteGasto> limites;
    private final RepositorioDados repositorio;

    public GerenciadorFinanceiro(RepositorioDados repositorio) {
        if (repositorio == null) {
            throw new IllegalArgumentException("O repositório de dados é obrigatório.");
        }
        this.transacoes = new ArrayList<>();
        this.categorias = new ArrayList<>();
        this.limites = new ArrayList<>();
        this.repositorio = repositorio;
    }

    // --- TRANSAÇÕES ---

    public void adicionarTransacao(Transacao transacao) {
        if (transacao == null) {
            throw new TransacaoInvalidaException("A transação não pode ser nula.");
        }
        transacao.validar();
        boolean categoriaExiste = categorias.stream()
                .anyMatch(c -> c.getId().equals(transacao.getCategoria().getId()));
        if (!categoriaExiste) {
            throw new TransacaoInvalidaException("A categoria selecionada não está cadastrada no sistema.");
        }
        transacoes.add(transacao);
    }

    public void editarTransacao(UUID id, BigDecimal valor, LocalDate data, String descricao, Categoria categoria) {
        Transacao transacao = buscarTransacaoPorId(id);
        boolean categoriaExiste = categorias.stream()
                .anyMatch(c -> categoria != null && c.getId().equals(categoria.getId()));
        if (!categoriaExiste) {
            throw new TransacaoInvalidaException("A categoria selecionada não está cadastrada no sistema.");
        }
        transacao.atualizarDados(valor, data, descricao, categoria);
    }

    public void removerTransacao(UUID id) {
        Transacao transacao = buscarTransacaoPorId(id);
        transacoes.remove(transacao);
    }

    public List<Transacao> listarTransacoes() {
        return Collections.unmodifiableList(transacoes);
    }

    private Transacao buscarTransacaoPorId(UUID id) {
        if (id == null) {
            throw new TransacaoInvalidaException("Identificador de transação inválido.");
        }
        return transacoes.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new TransacaoInvalidaException("Transação não encontrada."));
    }

    // --- CATEGORIAS ---

    public Categoria cadastrarCategoria(String nome, TipoCategoria tipo) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new TransacaoInvalidaException("O nome da categoria não pode ser vazio.");
        }
        if (tipo == null) {
            throw new TransacaoInvalidaException("O tipo da categoria é obrigatório.");
        }
        String nomeNormalizado = nome.trim();
        boolean duplicada = categorias.stream()
                .anyMatch(c -> c.getTipo() == tipo && c.getNome().equalsIgnoreCase(nomeNormalizado));
        if (duplicada) {
            throw new TransacaoInvalidaException(
                    "Já existe uma categoria de " + tipo + " com o nome '" + nomeNormalizado + "'."
            );
        }
        Categoria nova = new Categoria(nomeNormalizado, tipo);
        categorias.add(nova);
        return nova;
    }

    public void editarCategoria(UUID id, String nome) {
        Categoria categoria = buscarCategoriaPorId(id);
        if (nome == null || nome.trim().isEmpty()) {
            throw new TransacaoInvalidaException("O nome da categoria não pode ser vazio.");
        }
        String nomeNormalizado = nome.trim();
        boolean duplicada = categorias.stream()
                .anyMatch(c -> !c.getId().equals(id)
                        && c.getTipo() == categoria.getTipo()
                        && c.getNome().equalsIgnoreCase(nomeNormalizado));
        if (duplicada) {
            throw new TransacaoInvalidaException(
                    "Já existe outra categoria de " + categoria.getTipo() + " com o nome '" + nomeNormalizado + "'."
            );
        }
        categoria.renomear(nomeNormalizado);
    }

    public void excluirCategoria(UUID id) {
        Categoria categoria = buscarCategoriaPorId(id);
        boolean emUsoTransacao = transacoes.stream()
                .anyMatch(t -> t.getCategoria().getId().equals(id));
        if (emUsoTransacao) {
            throw new TransacaoInvalidaException(
                    "Não é possível excluir a categoria '" + categoria.getNome() + "' pois existem transações vinculadas a ela."
            );
        }
        boolean emUsoLimite = limites.stream()
                .anyMatch(l -> l.getCategoria().getId().equals(id));
        if (emUsoLimite) {
            throw new TransacaoInvalidaException(
                    "Não é possível excluir a categoria '" + categoria.getNome() + "' pois existem limites vinculados a ela."
            );
        }
        categorias.remove(categoria);
    }

    public List<Categoria> listarCategorias() {
        return Collections.unmodifiableList(categorias);
    }

    private Categoria buscarCategoriaPorId(UUID id) {
        if (id == null) {
            throw new TransacaoInvalidaException("Identificador de categoria inválido.");
        }
        return categorias.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new TransacaoInvalidaException("Categoria não encontrada."));
    }

    // --- LIMITES DE GASTO ---

    public void definirLimite(Categoria categoria, YearMonth mes, BigDecimal valorMaximo) {
        if (categoria == null || categorias.stream().noneMatch(c -> c.getId().equals(categoria.getId()))) {
            throw new LimiteInvalidoException("A categoria informada não está cadastrada.");
        }
        Optional<LimiteGasto> existente = limites.stream()
                .filter(l -> l.getCategoria().getId().equals(categoria.getId()) && l.getMes().equals(mes))
                .findFirst();

        if (existente.isPresent()) {
            existente.get().alterarValorMaximo(valorMaximo);
        } else {
            LimiteGasto novo = new LimiteGasto(categoria, mes, valorMaximo);
            limites.add(novo);
        }
    }

    public void removerLimite(UUID id) {
        if (id == null) {
            throw new LimiteInvalidoException("Identificador de limite inválido.");
        }
        LimiteGasto limite = limites.stream()
                .filter(l -> l.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new LimiteInvalidoException("Limite não encontrado."));
        limites.remove(limite);
    }

    public List<LimiteGasto> listarLimites() {
        return Collections.unmodifiableList(limites);
    }

    // --- CÁLCULOS, ALERTAS E RELATÓRIOS ---

    public BigDecimal calcularSaldo() {
        return transacoes.stream()
                .map(Transacao::getImpactoNoSaldo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calcularGastos(Categoria categoria, YearMonth mes) {
        if (categoria == null || mes == null) {
            return BigDecimal.ZERO;
        }
        return transacoes.stream()
                .filter(t -> t instanceof Despesa)
                .filter(t -> t.getCategoria().getId().equals(categoria.getId()))
                .filter(t -> YearMonth.from(t.getData()).equals(mes))
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean verificarLimite(Categoria categoria, YearMonth mes) {
        if (categoria == null || mes == null) {
            return false;
        }
        return limites.stream()
                .filter(l -> l.getCategoria().getId().equals(categoria.getId()) && l.getMes().equals(mes))
                .findFirst()
                .map(limite -> limite.foiAtingido(calcularGastos(categoria, mes)))
                .orElse(false);
    }

    public String gerarRelatorio(EstrategiaRelatorio estrategia) {
        if (estrategia == null) {
            throw new TransacaoInvalidaException("A estratégia de relatório não pode ser nula.");
        }
        return estrategia.gerar(new ArrayList<>(transacoes));
    }

    // --- PERSISTÊNCIA ---

    public void salvarDados() throws IOException {
        repositorio.salvar(
                new ArrayList<>(transacoes),
                new ArrayList<>(categorias),
                new ArrayList<>(limites)
        );
    }

    public void carregarDados() throws IOException {
        List<Categoria> categoriasCarregadas = repositorio.carregarCategorias();
        List<Transacao> transacoesCarregadas = repositorio.carregarTransacoes(categoriasCarregadas);
        List<LimiteGasto> limitesCarregados = repositorio.carregarLimites(categoriasCarregadas);

        this.categorias.clear();
        this.categorias.addAll(categoriasCarregadas);

        this.transacoes.clear();
        this.transacoes.addAll(transacoesCarregadas);

        this.limites.clear();
        this.limites.addAll(limitesCarregados);
    }
}
