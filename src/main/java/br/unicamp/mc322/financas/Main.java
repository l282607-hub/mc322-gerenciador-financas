package br.unicamp.mc322.financas;

import br.unicamp.mc322.financas.model.TipoCategoria;
import br.unicamp.mc322.financas.repository.RepositorioArquivo;
import br.unicamp.mc322.financas.service.GerenciadorFinanceiro;
import br.unicamp.mc322.financas.ui.TelaPrincipal;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RepositorioArquivo repositorio = new RepositorioArquivo(Paths.get("dados"));
            GerenciadorFinanceiro gerenciador = new GerenciadorFinanceiro(repositorio);

            try {
                gerenciador.carregarDados();
                if (gerenciador.listarCategorias().isEmpty()) {
                    gerenciador.cadastrarCategoria("Salário", TipoCategoria.RECEITA);
                    gerenciador.cadastrarCategoria("Alimentação", TipoCategoria.DESPESA);
                    gerenciador.cadastrarCategoria("Transporte", TipoCategoria.DESPESA);
                    gerenciador.cadastrarCategoria("Lazer", TipoCategoria.DESPESA);
                    gerenciador.salvarDados();
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Não foi possível carregar os dados salvos anteriormente: " + e.getMessage(),
                        "Aviso de Carregamento",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            TelaPrincipal tela = new TelaPrincipal(gerenciador);
            tela.exibir();
            tela.mostrarAlertas();
        });
    }
}
