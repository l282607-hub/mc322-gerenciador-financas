package br.unicamp.mc322.financas.repository;

import br.unicamp.mc322.financas.model.Categoria;
import br.unicamp.mc322.financas.model.Despesa;
import br.unicamp.mc322.financas.model.LimiteGasto;
import br.unicamp.mc322.financas.model.Receita;
import br.unicamp.mc322.financas.model.TipoCategoria;
import br.unicamp.mc322.financas.model.Transacao;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class RepositorioArquivo implements RepositorioDados {
    private final Path diretorio;

    public RepositorioArquivo(Path diretorio) {
        this.diretorio = diretorio;
    }

    @Override
    public void salvar(List<Transacao> transacoes, List<Categoria> categorias, List<LimiteGasto> limites) throws IOException {
        if (!Files.exists(diretorio)) {
            Files.createDirectories(diretorio);
        }

        salvarCategorias(categorias);
        salvarTransacoes(transacoes);
        salvarLimites(limites);
    }

    private void salvarCategorias(List<Categoria> categorias) throws IOException {
        Path arquivo = diretorio.resolve("categorias.csv");
        try (BufferedWriter writer = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
            writer.write("id;nome;tipo");
            writer.newLine();
            for (Categoria c : categorias) {
                writer.write(String.join(";",
                        c.getId().toString(),
                        escaparCsv(c.getNome()),
                        c.getTipo().name()
                ));
                writer.newLine();
            }
        }
    }

    private void salvarTransacoes(List<Transacao> transacoes) throws IOException {
        Path arquivo = diretorio.resolve("transacoes.csv");
        try (BufferedWriter writer = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
            writer.write("id;tipo;valor;data;descricao;categoriaId");
            writer.newLine();
            for (Transacao t : transacoes) {
                String tipo = (t instanceof Receita) ? "RECEITA" : "DESPESA";
                writer.write(String.join(";",
                        t.getId().toString(),
                        tipo,
                        t.getValor().toPlainString(),
                        t.getData().toString(),
                        escaparCsv(t.getDescricao()),
                        t.getCategoria().getId().toString()
                ));
                writer.newLine();
            }
        }
    }

    private void salvarLimites(List<LimiteGasto> limites) throws IOException {
        Path arquivo = diretorio.resolve("limites.csv");
        try (BufferedWriter writer = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
            writer.write("id;categoriaId;mes;valorMaximo");
            writer.newLine();
            for (LimiteGasto l : limites) {
                writer.write(String.join(";",
                        l.getId().toString(),
                        l.getCategoria().getId().toString(),
                        l.getMes().toString(),
                        l.getValorMaximo().toPlainString()
                ));
                writer.newLine();
            }
        }
    }

    @Override
    public List<Categoria> carregarCategorias() throws IOException {
        Path arquivo = diretorio.resolve("categorias.csv");
        List<Categoria> categorias = new ArrayList<>();
        if (!Files.exists(arquivo)) {
            return categorias;
        }

        try (BufferedReader reader = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha = reader.readLine(); // cabeçalho
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) continue;
                List<String> colunas = parseLinhaCsv(linha);
                if (colunas.size() < 3) {
                    throw new IOException("Linha malformada em categorias.csv: " + linha);
                }
                UUID id = UUID.fromString(colunas.get(0));
                String nome = colunas.get(1);
                TipoCategoria tipo = TipoCategoria.valueOf(colunas.get(2));
                categorias.add(new Categoria(id, nome, tipo));
            }
        } catch (IllegalArgumentException e) {
            throw new IOException("Erro ao interpretar dados em categorias.csv.", e);
        }
        return categorias;
    }

    @Override
    public List<Transacao> carregarTransacoes(List<Categoria> categorias) throws IOException {
        Path arquivo = diretorio.resolve("transacoes.csv");
        List<Transacao> transacoes = new ArrayList<>();
        if (!Files.exists(arquivo)) {
            return transacoes;
        }

        Map<UUID, Categoria> mapaCategorias = mapearCategorias(categorias);

        try (BufferedReader reader = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha = reader.readLine(); // cabeçalho
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) continue;
                List<String> colunas = parseLinhaCsv(linha);
                if (colunas.size() < 6) {
                    throw new IOException("Linha malformada em transacoes.csv: " + linha);
                }
                UUID id = UUID.fromString(colunas.get(0));
                String tipo = colunas.get(1);
                BigDecimal valor = new BigDecimal(colunas.get(2));
                LocalDate data = LocalDate.parse(colunas.get(3));
                String descricao = colunas.get(4);
                UUID categoriaId = UUID.fromString(colunas.get(5));

                Categoria categoria = mapaCategorias.get(categoriaId);
                if (categoria == null) {
                    throw new IOException("Categoria não encontrada para transação: " + categoriaId);
                }

                if ("RECEITA".equals(tipo)) {
                    transacoes.add(new Receita(id, valor, data, descricao, categoria));
                } else if ("DESPESA".equals(tipo)) {
                    transacoes.add(new Despesa(id, valor, data, descricao, categoria));
                } else {
                    throw new IOException("Tipo de transação inválido no CSV: " + tipo);
                }
            }
        } catch (IllegalArgumentException e) {
            throw new IOException("Erro ao interpretar dados em transacoes.csv.", e);
        }
        return transacoes;
    }

    @Override
    public List<LimiteGasto> carregarLimites(List<Categoria> categorias) throws IOException {
        Path arquivo = diretorio.resolve("limites.csv");
        List<LimiteGasto> limites = new ArrayList<>();
        if (!Files.exists(arquivo)) {
            return limites;
        }

        Map<UUID, Categoria> mapaCategorias = mapearCategorias(categorias);

        try (BufferedReader reader = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha = reader.readLine(); // cabeçalho
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) continue;
                List<String> colunas = parseLinhaCsv(linha);
                if (colunas.size() < 4) {
                    throw new IOException("Linha malformada em limites.csv: " + linha);
                }
                UUID id = UUID.fromString(colunas.get(0));
                UUID categoriaId = UUID.fromString(colunas.get(1));
                YearMonth mes = YearMonth.parse(colunas.get(2));
                BigDecimal valorMaximo = new BigDecimal(colunas.get(3));

                Categoria categoria = mapaCategorias.get(categoriaId);
                if (categoria == null) {
                    throw new IOException("Categoria não encontrada para limite: " + categoriaId);
                }

                limites.add(new LimiteGasto(id, categoria, mes, valorMaximo));
            }
        } catch (IllegalArgumentException e) {
            throw new IOException("Erro ao interpretar dados em limites.csv.", e);
        }
        return limites;
    }

    private Map<UUID, Categoria> mapearCategorias(List<Categoria> categorias) {
        Map<UUID, Categoria> mapa = new HashMap<>();
        for (Categoria c : categorias) {
            mapa.put(c.getId(), c);
        }
        return mapa;
    }

    private String escaparCsv(String texto) {
        if (texto == null) return "";
        String limpo = texto.replace("\r\n", "\\n").replace("\n", "\\n").replace("\r", "\\n");
        if (limpo.contains(";") || limpo.contains("\"")) {
            limpo = "\"" + limpo.replace("\"", "\"\"") + "\"";
        }
        return limpo;
    }

    private List<String> parseLinhaCsv(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean entreAspas = false;

        for (int i = 0; i < linha.length(); i++) {
            char c = linha.charAt(i);
            if (entreAspas) {
                if (c == '"') {
                    if (i + 1 < linha.length() && linha.charAt(i + 1) == '"') {
                        atual.append('"');
                        i++;
                    } else {
                        entreAspas = false;
                    }
                } else {
                    atual.append(c);
                }
            } else {
                if (c == '"') {
                    entreAspas = true;
                } else if (c == ';') {
                    campos.add(atual.toString().replace("\\n", "\n"));
                    atual.setLength(0);
                } else {
                    atual.append(c);
                }
            }
        }
        campos.add(atual.toString().replace("\\n", "\n"));
        return campos;
    }
}
