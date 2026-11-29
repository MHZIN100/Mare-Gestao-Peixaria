# Maré — Gestão da Peixaria

Projeto acadêmico e pessoal desenvolvido por Reginaldo da França Evangelista Neto, estudante de Gestão da Tecnologia da Informação (GTI).

## Finalidade

Sistema criado exclusivamente para aprendizado e demonstração de conhecimentos técnicos. Não possui finalidade comercial, não representa um produto profissional finalizado e não é destinado a ambientes de produção.

## Funcionalidades

- Cadastro, consulta, edição e exclusão de peixes (CRUD).
- Controle de preços e estoque.
- Interface Java Swing com temas claro e escuro (FlatLaf).
- Integração com MySQL via JDBC.

## Execução local

1. Instale o JDK 21 e o MySQL.
2. Execute `sql/schema.sql` no MySQL.
3. Configure a conexão em `src/c/ConexaoDB.java` com suas credenciais locais. Não publique senhas.
4. No Windows, compile com `javac -encoding UTF-8 -cp "lib/*" -d out src/c/*.java` e execute com `java -cp "out;lib/*" c.LojaPeixes`.

As dependências necessárias são FlatLaf e MySQL Connector/J. A compilação foi verificada com JDK 21; o funcionamento com banco de dados não foi testado nesta revisão.
