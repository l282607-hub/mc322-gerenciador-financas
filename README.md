# Gerenciador de Finanças Pessoais — MC322A

Projeto Final da disciplina **MC322A — Programação Orientada a Objetos** (Instituto de Computação — UNICAMP).

## Integrantes do Grupo
- **Giovanni Schettini Innecco** — RA: 282589 — GitHub: [@giovannisinnecco](https://github.com/giovannisinnecco)
- **Leonardo Oliveira Bertoli** — RA: 282607 — GitHub: [@l282607-hub](https://github.com/1282607-hub)
- **Rodrigo Soares de Lima** — RA: 197361 — GitHub: [@rodrigosoaresl](https://github.com/rodrigosoaresl)

## Funcionalidades
- Cadastro, consulta com filtros, edição e exclusão de **Receitas** e **Despesas**;
- Gerenciamento de **Categorias** com validação de compatibilidade e integridade referencial;
- Definição de **Limites Mensais de Gastos** por categoria com emissão automática de alertas;
- Geração de **Relatórios por Período** e **Relatórios por Categoria** (Padrão *Strategy*);
- Persistência local automática em arquivos CSV (`dados/categorias.csv`, `dados/transacoes.csv` e `dados/limites.csv`);
- Interface gráfica desktop construída em **Java Swing**.

## Pré-requisitos
- **Java Development Kit (JDK) 17** (obrigatório);
- **Gradle** (ou o Gradle Wrapper incluído no projeto).

## Como Executar e Testar (Gradle)

### Executar a aplicação
```bash
gradle run
