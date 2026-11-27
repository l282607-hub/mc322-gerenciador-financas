package br.unicamp.mc322.financas.ui;

import br.unicamp.mc322.financas.exception.LimiteInvalidoException;
import br.unicamp.mc322.financas.exception.TransacaoInvalidaException;
import br.unicamp.mc322.financas.model.Categoria;
import br.unicamp.mc322.financas.model.Despesa;
import br.unicamp.mc322.financas.model.LimiteGasto;
import br.unicamp.mc322.financas.model.Receita;
import br.unicamp.mc322.financas.model.TipoCategoria;
import br.unicamp.mc322.financas.model.Transacao;
import br.unicamp.mc322.financas.service.EstrategiaRelatorio;
import br.unicamp.mc322.financas.service.GerenciadorFinanceiro;
import br.unicamp.mc322.financas.service.RelatorioPorCategoria;
import br.unicamp.mc322.financas.service.RelatorioPorPeriodo;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class TelaPrincipal extends JFrame {
    private final GerenciadorFinanceiro gerenciador;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("MM/yyyy");

    // Componentes do topo
    private JLabel lblSaldo;

    // Componentes de Lançamentos
    private JComboBox<String> cbTipoTransacao;
    private JTextField txtValor;
    private JTextField txtData;
    private JTextField txtDescricao;
    private JComboBox<Categoria> cbCategoriaTransacao;
    private JComboBox<String> cbFiltroTipo;
    private JComboBox<Object> cbFiltroCategoria;
    private JTextField txtFiltroInicio;
    private JTextField txtFiltroFim;
    private DefaultTableModel modeloTabelaTransacoes;
    private JTable tabelaTransacoes;
    private final List<UUID> idsTransacoesExibidas = new ArrayList<>();

    // Componentes de Categorias
    private JTextField txtNomeCategoria;
    private JComboBox<TipoCategoria> cbTipoCategoria;
    private DefaultTableModel modeloTabelaCategorias;
    private JTable tabelaCategorias;
    private final List<UUID> idsCategoriasExibidas = new ArrayList<>();

    // Componentes de Limites
    private JComboBox<Categoria> cbCategoriaLimite;
    private JTextField txtMesLimite;
    private JTextField txtValorLimite;
    private DefaultTableModel modeloTabelaLimites;
    private JTable tabelaLimites;
    private final List<UUID> idsLimitesExibidos = new ArrayList<>();

    // Componentes de Relatórios
    private JTextField txtRelatorioInicio;
    private JTextField txtRelatorioFim;
    private JTextArea areaRelatorio;

    public TelaPrincipal(GerenciadorFinanceiro gerenciador) {
        super("MC322A - Gerenciador de Finanças Pessoais");
        this.gerenciador = gerenciador;
        inicializarComponentes();
        atualizarTudo();
    }

    public void exibir() {
        setVisible(true);
    }

    private void inicializarComponentes() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Painel Superior (Título e Saldo)
        JPanel painelTopo = new JPanel(new BorderLayout());
        painelTopo.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));
        JLabel lblTitulo = new JLabel("Gerenciador de Finanças Pessoais");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        painelTopo.add(lblTitulo, BorderLayout.WEST);

        lblSaldo = new JLabel("Saldo Atual: R$ 0,00", SwingConstants.RIGHT);
        lblSaldo.setFont(new Font("SansSerif", Font.BOLD, 18));
        painelTopo.add(lblSaldo, BorderLayout.EAST);
        add(painelTopo, BorderLayout.NORTH);

        // Abas Principais
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Lançamentos", criarAbaLancamentos());
        abas.addTab("Categorias", criarAbaCategorias());
        abas.addTab("Limites Mensais", criarAbaLimites());
        abas.addTab("Relatórios", criarAbaRelatorios());
        add(abas, BorderLayout.CENTER);
    }

    private JPanel criarAbaLancamentos() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Formulário de Cadastro / Edição
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Novo / Editar Lançamento"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cbTipoTransacao = new JComboBox<>(new String[]{"RECEITA", "DESPESA"});
        cbTipoTransacao.addActionListener(e -> atualizarCombosCategorias());

        txtValor = new JTextField(10);
        txtData = new JTextField(LocalDate.now().format(DATE_FORMATTER), 10);
        txtDescricao = new JTextField(20);
        cbCategoriaTransacao = new JComboBox<>();

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Tipo:"), gbc);
        gbc.gridx = 1; form.add(cbTipoTransacao, gbc);

        gbc.gridx = 2; form.add(new JLabel("Valor (R$):"), gbc);
        gbc.gridx = 3; form.add(txtValor, gbc);

        gbc.gridx = 4; form.add(new JLabel("Data (dd/MM/aaaa):"), gbc);
        gbc.gridx = 5; form.add(txtData, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Categoria:"), gbc);
        gbc.gridx = 1; form.add(cbCategoriaTransacao, gbc);

        gbc.gridx = 2; form.add(new JLabel("Descrição:"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 3; form.add(txtDescricao, gbc);
        gbc.gridwidth = 1;

        JPanel botoesForm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAdicionar = new JButton("Cadastrar");
        JButton btnEditar = new JButton("Salvar Edição no Selecionado");
        JButton btnExcluir = new JButton("Excluir Selecionado");

        btnAdicionar.addActionListener(e -> acaoCadastrarTransacao());
        btnEditar.addActionListener(e -> acaoEditarTransacao());
        btnExcluir.addActionListener(e -> acaoExcluirTransacao());

        botoesForm.add(btnAdicionar);
        botoesForm.add(btnEditar);
        botoesForm.add(btnExcluir);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 6;
        form.add(botoesForm, gbc);

        painel.add(form, BorderLayout.NORTH);

        // Painel Central: Filtros + Tabela
        JPanel centro = new JPanel(new BorderLayout(6, 6));
        JPanel painelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelFiltros.setBorder(BorderFactory.createTitledBorder("Filtros de Consulta"));

        cbFiltroTipo = new JComboBox<>(new String[]{"TODOS", "RECEITA", "DESPESA"});
        cbFiltroCategoria = new JComboBox<>();
        txtFiltroInicio = new JTextField(8);
        txtFiltroFim = new JTextField(8);
        JButton btnFiltrar = new JButton("Filtrar");
        JButton btnLimparFiltro = new JButton("Limpar Filtros");

        btnFiltrar.addActionListener(e -> atualizarTabela());
        btnLimparFiltro.addActionListener(e -> {
            cbFiltroTipo.setSelectedIndex(0);
            cbFiltroCategoria.setSelectedIndex(0);
            txtFiltroInicio.setText("");
            txtFiltroFim.setText("");
            atualizarTabela();
        });

        painelFiltros.add(new JLabel("Tipo:"));
        painelFiltros.add(cbFiltroTipo);
        painelFiltros.add(new JLabel("Categoria:"));
        painelFiltros.add(cbFiltroCategoria);
        painelFiltros.add(new JLabel("De:"));
        painelFiltros.add(txtFiltroInicio);
        painelFiltros.add(new JLabel("Até:"));
        painelFiltros.add(txtFiltroFim);
        painelFiltros.add(btnFiltrar);
        painelFiltros.add(btnLimparFiltro);

        centro.add(painelFiltros, BorderLayout.NORTH);

        modeloTabelaTransacoes = new DefaultTableModel(
                new Object[]{"Tipo", "Data", "Descrição", "Categoria", "Valor (R$)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaTransacoes = new JTable(modeloTabelaTransacoes);
        tabelaTransacoes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaTransacoes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                preencherFormularioComSelecao();
            }
        });

        centro.add(new JScrollPane(tabelaTransacoes), BorderLayout.CENTER);
        painel.add(centro, BorderLayout.CENTER);

        return painel;
    }

    private JPanel criarAbaCategorias() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        form.setBorder(BorderFactory.createTitledBorder("Gerenciar Categorias"));

        txtNomeCategoria = new JTextField(18);
        cbTipoCategoria = new JComboBox<>(TipoCategoria.values());
        JButton btnCadastrarCat = new JButton("Cadastrar");
        JButton btnRenomearCat = new JButton("Renomear Selecionada");
        JButton btnExcluirCat = new JButton("Excluir Selecionada");

        btnCadastrarCat.addActionListener(e -> acaoCadastrarCategoria());
        btnRenomearCat.addActionListener(e -> acaoRenomearCategoria());
        btnExcluirCat.addActionListener(e -> acaoExcluirCategoria());

        form.add(new JLabel("Nome:"));
        form.add(txtNomeCategoria);
        form.add(new JLabel("Tipo:"));
        form.add(cbTipoCategoria);
        form.add(btnCadastrarCat);
        form.add(btnRenomearCat);
        form.add(btnExcluirCat);

        painel.add(form, BorderLayout.NORTH);

        modeloTabelaCategorias = new DefaultTableModel(new Object[]{"Nome", "Tipo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaCategorias = new JTable(modeloTabelaCategorias);
        tabelaCategorias.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        painel.add(new JScrollPane(tabelaCategorias), BorderLayout.CENTER);

        return painel;
    }

    private JPanel criarAbaLimites() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        form.setBorder(BorderFactory.createTitledBorder("Definir ou Atualizar Limite Mensal"));

        cbCategoriaLimite = new JComboBox<>();
        txtMesLimite = new JTextField(YearMonth.now().format(MONTH_FORMATTER), 7);
        txtValorLimite = new JTextField(9);
        JButton btnDefinirLimite = new JButton("Salvar Limite");
        JButton btnRemoverLimite = new JButton("Remover Selecionado");

        btnDefinirLimite.addActionListener(e -> acaoDefinirLimite());
        btnRemoverLimite.addActionListener(e -> acaoRemoverLimite());

        form.add(new JLabel("Categoria (Despesa):"));
        form.add(cbCategoriaLimite);
        form.add(new JLabel("Mês (MM/aaaa):"));
        form.add(txtMesLimite);
        form.add(new JLabel("Valor Máximo (R$):"));
        form.add(txtValorLimite);
        form.add(btnDefinirLimite);
        form.add(btnRemoverLimite);

        painel.add(form, BorderLayout.NORTH);

        modeloTabelaLimites = new DefaultTableModel(
                new Object[]{"Categoria", "Mês/Ano", "Limite (R$)", "Gasto Atual (R$)", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaLimites = new JTable(modeloTabelaLimites);
        tabelaLimites.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        painel.add(new JScrollPane(tabelaLimites), BorderLayout.CENTER);

        return painel;
    }

    private JPanel criarAbaRelatorios() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        controles.setBorder(BorderFactory.createTitledBorder("Parâmetros do Relatório"));

        LocalDate hoje = LocalDate.now();
        txtRelatorioInicio = new JTextField(hoje.withDayOfMonth(1).format(DATE_FORMATTER), 10);
        txtRelatorioFim = new JTextField(hoje.format(DATE_FORMATTER), 10);

        JButton btnPorPeriodo = new JButton("Gerar Relatório por Período");
        JButton btnPorCategoria = new JButton("Gerar Relatório por Categoria");

        btnPorPeriodo.addActionListener(e -> acaoGerarRelatorio(true));
        btnPorCategoria.addActionListener(e -> acaoGerarRelatorio(false));

        controles.add(new JLabel("Data Inicial (dd/MM/aaaa):"));
        controles.add(txtRelatorioInicio);
        controles.add(new JLabel("Data Final (dd/MM/aaaa):"));
        controles.add(txtRelatorioFim);
        controles.add(btnPorPeriodo);
        controles.add(btnPorCategoria);

        painel.add(controles, BorderLayout.NORTH);

        areaRelatorio = new JTextArea();
        areaRelatorio.setEditable(false);
        areaRelatorio.setFont(new Font("Monospaced", Font.PLAIN, 13));
        painel.add(new JScrollPane(areaRelatorio), BorderLayout.CENTER);

        return painel;
    }

    // --- AÇÕES DE TRANSAÇÃO ---

    private void acaoCadastrarTransacao() {
        try {
            String tipo = (String) cbTipoTransacao.getSelectedItem();
            BigDecimal valor = parseValor(txtValor.getText());
            LocalDate data = parseData(txtData.getText());
            String descricao = txtDescricao.getText();
            Categoria categoria = (Categoria) cbCategoriaTransacao.getSelectedItem();

            Transacao nova = "RECEITA".equals(tipo)
                    ? new Receita(valor, data, descricao, categoria)
                    : new Despesa(valor, data, descricao, categoria);

            gerenciador.adicionarTransacao(nova);
            salvarAlteracoes();
            limparCamposTransacao();
            atualizarTudo();

            if (nova instanceof Despesa) {
                YearMonth mes = YearMonth.from(data);
                if (gerenciador.verificarLimite(categoria, mes)) {
                    BigDecimal gasto = gerenciador.calcularGastos(categoria, mes);
                    JOptionPane.showMessageDialog(
                            this,
                            String.format("ALERTA DE ORÇAMENTO!\nA categoria '%s' atingiu ou ultrapassou o limite em %s.\nTotal gasto: R$ %.2f",
                                    categoria.getNome(), mes.format(MONTH_FORMATTER), gasto),
                            "Limite Atingido",
                            JOptionPane.WARNING_MESSAGE
                    );
                }
            }
        } catch (TransacaoInvalidaException | LimiteInvalidoException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void acaoEditarTransacao() {
        int linha = tabelaTransacoes.getSelectedRow();
        if (linha < 0 || linha >= idsTransacoesExibidas.size()) {
            mostrarErro("Selecione um lançamento na tabela para editar.");
            return;
        }
        try {
            UUID id = idsTransacoesExibidas.get(linha);
            BigDecimal valor = parseValor(txtValor.getText());
            LocalDate data = parseData(txtData.getText());
            String descricao = txtDescricao.getText();
            Categoria categoria = (Categoria) cbCategoriaTransacao.getSelectedItem();

            gerenciador.editarTransacao(id, valor, data, descricao, categoria);
            salvarAlteracoes();
            atualizarTudo();
            mostrarAlertas();
        } catch (TransacaoInvalidaException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void acaoExcluirTransacao() {
        int linha = tabelaTransacoes.getSelectedRow();
        if (linha < 0 || linha >= idsTransacoesExibidas.size()) {
            mostrarErro("Selecione um lançamento na tabela para excluir.");
            return;
        }
        int confirmacao = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente excluir o lançamento selecionado?",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION
        );
        if (confirmacao != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            UUID id = idsTransacoesExibidas.get(linha);
            gerenciador.removerTransacao(id);
            salvarAlteracoes();
            limparCamposTransacao();
            atualizarTudo();
        } catch (TransacaoInvalidaException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void preencherFormularioComSelecao() {
        int linha = tabelaTransacoes.getSelectedRow();
        if (linha < 0 || linha >= idsTransacoesExibidas.size()) {
            return;
        }
        UUID id = idsTransacoesExibidas.get(linha);
        gerenciador.listarTransacoes().stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .ifPresent(t -> {
                    cbTipoTransacao.setSelectedItem(t instanceof Receita ? "RECEITA" : "DESPESA");
                    atualizarCombosCategorias();
                    txtValor.setText(t.getValor().toPlainString().replace(".", ","));
                    txtData.setText(t.getData().format(DATE_FORMATTER));
                    txtDescricao.setText(t.getDescricao());
                    cbCategoriaTransacao.setSelectedItem(t.getCategoria());
                });
    }

    private void limparCamposTransacao() {
        txtValor.setText("");
        txtDescricao.setText("");
        tabelaTransacoes.clearSelection();
    }

    // --- AÇÕES DE CATEGORIA ---

    private void acaoCadastrarCategoria() {
        try {
            String nome = txtNomeCategoria.getText();
            TipoCategoria tipo = (TipoCategoria) cbTipoCategoria.getSelectedItem();
            gerenciador.cadastrarCategoria(nome, tipo);
            salvarAlteracoes();
            txtNomeCategoria.setText("");
            atualizarTudo();
        } catch (TransacaoInvalidaException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void acaoRenomearCategoria() {
        int linha = tabelaCategorias.getSelectedRow();
        if (linha < 0 || linha >= idsCategoriasExibidas.size()) {
            mostrarErro("Selecione uma categoria na tabela para renomear.");
            return;
        }
        String novoNome = JOptionPane.showInputDialog(this, "Novo nome para a categoria:");
        if (novoNome == null) {
            return;
        }
        try {
            UUID id = idsCategoriasExibidas.get(linha);
            gerenciador.editarCategoria(id, novoNome);
            salvarAlteracoes();
            atualizarTudo();
        } catch (TransacaoInvalidaException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void acaoExcluirCategoria() {
        int linha = tabelaCategorias.getSelectedRow();
        if (linha < 0 || linha >= idsCategoriasExibidas.size()) {
            mostrarErro("Selecione uma categoria na tabela para excluir.");
            return;
        }
        try {
            UUID id = idsCategoriasExibidas.get(linha);
            gerenciador.excluirCategoria(id);
            salvarAlteracoes();
            atualizarTudo();
        } catch (TransacaoInvalidaException e) {
            mostrarErro(e.getMessage());
        }
    }

    // --- AÇÕES DE LIMITE ---

    private void acaoDefinirLimite() {
        try {
            Categoria categoria = (Categoria) cbCategoriaLimite.getSelectedItem();
            YearMonth mes = parseMes(txtMesLimite.getText());
            BigDecimal valorMaximo = parseValor(txtValorLimite.getText());

            gerenciador.definirLimite(categoria, mes, valorMaximo);
            salvarAlteracoes();
            txtValorLimite.setText("");
            atualizarTudo();
            mostrarAlertas();
        } catch (LimiteInvalidoException | TransacaoInvalidaException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void acaoRemoverLimite() {
        int linha = tabelaLimites.getSelectedRow();
        if (linha < 0 || linha >= idsLimitesExibidos.size()) {
            mostrarErro("Selecione um limite na tabela para remover.");
            return;
        }
        try {
            UUID id = idsLimitesExibidos.get(linha);
            gerenciador.removerLimite(id);
            salvarAlteracoes();
            atualizarTudo();
        } catch (LimiteInvalidoException e) {
            mostrarErro(e.getMessage());
        }
    }

    // --- AÇÕES DE RELATÓRIO ---

    private void acaoGerarRelatorio(boolean porPeriodo) {
        try {
            LocalDate inicio = parseData(txtRelatorioInicio.getText());
            LocalDate fim = parseData(txtRelatorioFim.getText());
            EstrategiaRelatorio estrategia = porPeriodo
                    ? new RelatorioPorPeriodo(inicio, fim)
                    : new RelatorioPorCategoria(inicio, fim);

            String texto = gerenciador.gerarRelatorio(estrategia);
            exibirRelatorio(texto);
        } catch (TransacaoInvalidaException e) {
            mostrarErro(e.getMessage());
        }
    }

    // --- MÉTODOS DO UML DE ATUALIZAÇÃO E FEEDBACK ---

    public void atualizarTabela() {
        modeloTabelaTransacoes.setRowCount(0);
        idsTransacoesExibidas.clear();

        String filtroTipo = (String) cbFiltroTipo.getSelectedItem();
        Object filtroCat = cbFiltroCategoria.getSelectedItem();
        LocalDate filtroInicio = null;
        LocalDate filtroFim = null;

        try {
            if (!txtFiltroInicio.getText().trim().isEmpty()) {
                filtroInicio = parseData(txtFiltroInicio.getText());
            }
            if (!txtFiltroFim.getText().trim().isEmpty()) {
                filtroFim = parseData(txtFiltroFim.getText());
            }
        } catch (TransacaoInvalidaException e) {
            mostrarErro(e.getMessage());
            return;
        }

        for (Transacao t : gerenciador.listarTransacoes()) {
            String tipoAtual = (t instanceof Receita) ? "RECEITA" : "DESPESA";
            if (!"TODOS".equals(filtroTipo) && !tipoAtual.equals(filtroTipo)) {
                continue;
            }
            if (filtroCat instanceof Categoria && !t.getCategoria().equals(filtroCat)) {
                continue;
            }
            if (filtroInicio != null && t.getData().isBefore(filtroInicio)) {
                continue;
            }
            if (filtroFim != null && t.getData().isAfter(filtroFim)) {
                continue;
            }

            idsTransacoesExibidas.add(t.getId());
            modeloTabelaTransacoes.addRow(new Object[]{
                    tipoAtual,
                    t.getData().format(DATE_FORMATTER),
                    t.getDescricao(),
                    t.getCategoria().getNome(),
                    String.format("%.2f", t.getValor())
            });
        }
    }

    public void exibirRelatorio(String texto) {
        areaRelatorio.setText(texto);
        areaRelatorio.setCaretPosition(0);
    }

    public void mostrarAlertas() {
        StringBuilder alertas = new StringBuilder();
        for (LimiteGasto limite : gerenciador.listarLimites()) {
            if (gerenciador.verificarLimite(limite.getCategoria(), limite.getMes())) {
                BigDecimal gasto = gerenciador.calcularGastos(limite.getCategoria(), limite.getMes());
                alertas.append(String.format("- %s (%s): Gasto R$ %.2f / Limite R$ %.2f%n",
                        limite.getCategoria().getNome(),
                        limite.getMes().format(MONTH_FORMATTER),
                        gasto,
                        limite.getValorMaximo()));
            }
        }
        if (alertas.length() > 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Os seguintes limites mensais foram atingidos ou ultrapassados:\n\n" + alertas,
                    "Alertas de Orçamento",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    public void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Aviso", JOptionPane.ERROR_MESSAGE);
    }

    private void atualizarTudo() {
        BigDecimal saldo = gerenciador.calcularSaldo();
        lblSaldo.setText(String.format("Saldo Atual: R$ %.2f", saldo));
        lblSaldo.setForeground(saldo.compareTo(BigDecimal.ZERO) < 0 ? new Color(180, 0, 0) : new Color(0, 120, 0));

        atualizarCombosCategorias();
        atualizarTabela();
        atualizarTabelaCategorias();
        atualizarTabelaLimites();
    }

    private void atualizarCombosCategorias() {
        List<Categoria> todas = gerenciador.listarCategorias();
        String tipoSelecionado = (String) cbTipoTransacao.getSelectedItem();
        TipoCategoria tipoFiltro = "RECEITA".equals(tipoSelecionado) ? TipoCategoria.RECEITA : TipoCategoria.DESPESA;

        List<Categoria> filtradas = todas.stream()
                .filter(c -> c.getTipo() == tipoFiltro)
                .collect(Collectors.toList());
        cbCategoriaTransacao.setModel(new DefaultComboBoxModel<>(filtradas.toArray(new Categoria[0])));

        DefaultComboBoxModel<Object> modeloFiltro = new DefaultComboBoxModel<>();
        modeloFiltro.addElement("TODAS");
        for (Categoria c : todas) {
            modeloFiltro.addElement(c);
        }
        cbFiltroCategoria.setModel(modeloFiltro);

        List<Categoria> despesas = todas.stream()
                .filter(c -> c.getTipo() == TipoCategoria.DESPESA)
                .collect(Collectors.toList());
        cbCategoriaLimite.setModel(new DefaultComboBoxModel<>(despesas.toArray(new Categoria[0])));
    }

    private void atualizarTabelaCategorias() {
        modeloTabelaCategorias.setRowCount(0);
        idsCategoriasExibidas.clear();
        for (Categoria c : gerenciador.listarCategorias()) {
            idsCategoriasExibidas.add(c.getId());
            modeloTabelaCategorias.addRow(new Object[]{c.getNome(), c.getTipo()});
        }
    }

    private void atualizarTabelaLimites() {
        modeloTabelaLimites.setRowCount(0);
        idsLimitesExibidos.clear();
        for (LimiteGasto l : gerenciador.listarLimites()) {
            idsLimitesExibidos.add(l.getId());
            BigDecimal gasto = gerenciador.calcularGastos(l.getCategoria(), l.getMes());
            boolean atingido = gerenciador.verificarLimite(l.getCategoria(), l.getMes());
            modeloTabelaLimites.addRow(new Object[]{
                    l.getCategoria().getNome(),
                    l.getMes().format(MONTH_FORMATTER),
                    String.format("%.2f", l.getValorMaximo()),
                    String.format("%.2f", gasto),
                    atingido ? "LIMITE ATINGIDO" : "Dentro do limite"
            });
        }
    }

    private void salvarAlteracoes() {
        try {
            gerenciador.salvarDados();
        } catch (IOException e) {
            mostrarErro("Falha ao salvar os dados em arquivo local: " + e.getMessage());
        }
    }

    private BigDecimal parseValor(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new TransacaoInvalidaException("Informe um valor numérico.");
        }
        try {
            String normalizado = texto.trim().replace(".", "").replace(",", ".");
            return new BigDecimal(normalizado);
        } catch (NumberFormatException e) {
            throw new TransacaoInvalidaException("Valor monetário inválido: '" + texto + "'.");
        }
    }

    private LocalDate parseData(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new TransacaoInvalidaException("Informe uma data no formato dd/MM/aaaa.");
        }
        try {
            return LocalDate.parse(texto.trim(), DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new TransacaoInvalidaException("Data inválida (use dd/MM/aaaa): '" + texto + "'.");
        }
    }

    private YearMonth parseMes(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new LimiteInvalidoException("Informe o mês no formato MM/aaaa.");
        }
        try {
            return YearMonth.parse(texto.trim(), MONTH_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new LimiteInvalidoException("Mês inválido (use MM/aaaa): '" + texto + "'.");
        }
    }
}
