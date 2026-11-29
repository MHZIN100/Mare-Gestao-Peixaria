# Maré — Gestão da Peixaria

Projeto acadêmico e pessoal desenvolvido por Reginaldo da França Evangelista Neto, estudante de Gestão da Tecnologia da Informação (GTI).

> Sistema desenvolvido exclusivamente para aprendizado e demonstração de conhecimentos técnicos. Não possui finalidade comercial, não representa um produto profissional finalizado e não é destinado a ambientes de produção.

## Funcionalidades

- Cadastro, consulta, edição e exclusão de produtos (CRUD).
- Controle de preços e estoque, indicadores de catálogo e alertas de reposição.
- Pesquisa e filtros de produtos.
- Interface gráfica Java Swing com temas claro e escuro (FlatLaf).
- Exportação de catálogo em CSV.
- Integração com MySQL via JDBC e consultas parametrizadas.
- Operações de banco de dados em segundo plano com SwingWorker.

## Tecnologias

Java 21, Java Swing, MySQL, SQL, JDBC, FlatLaf e Maven.

## Estrutura

- `src/c/LojaPeixes.java`: interface gráfica original.
- `src/c/Peixe.java`: modelo de dados.
- `src/c/PeixeDAO.java`: acesso ao banco de dados.
- `src/c/ConexaoDB.java`: configuração de conexão.
- `sql/schema.sql`: criação do banco e da tabela.
- `pom.xml`: configuração das dependências.

## Execução local

1. Instale o JDK 21, o Maven e o MySQL.
2. Execute `sql/schema.sql` no MySQL para criar o banco local.
3. Configure as variáveis de ambiente `DB_URL`, `DB_USER` e `DB_PASSWORD` de acordo com sua instalação. O endereço padrão é localhost, com o banco `peixaria`. Não inclua credenciais reais no código ou em commits. Use uma conta de banco de dados dedicada com permissões limitadas.
4. Na raiz do projeto, execute:

```shell
mvn clean compile exec:java
```

Também é possível abrir o projeto Maven no NetBeans e executar a classe `c.LojaPeixes`.

As versões originais do FlatLaf (3.8) e do MySQL Connector/J (26.10.0) são declaradas no Maven, em vez de incluir os arquivos JAR no repositório. O Maven obtém essas dependências diretamente de suas fontes públicas.

## Estado e limitações

Projeto demonstrativo. Não há garantia de adequação para uso em produção. A interface original foi preservada; a conexão foi adaptada para aceitar variáveis de ambiente. A execução completa com um servidor MySQL e o novo fluxo Maven ainda precisam ser testados.
