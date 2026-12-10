# Explicação do arquivo `application.properties`

**Caminho:** `src/main/resources/application.properties`  
**Tipo:** Arquivo de configuração da aplicação Spring Boot  
**Camada:** Configuração

## Resumo para quem não sabe nada de código

Este arquivo contém as configurações da aplicação: em que porta ela roda, como se conectar ao banco de dados, qual dialeto usar, se mostra os SQLs no console, onde fica o script de criação do banco e a chave secreta do JWT. É como um "painel de controles" da aplicação.

A configuração versionada usa **H2 em memória**, que sobe junto com a API e é recriado a cada inicialização. O `schema.sql` de MySQL em `Entregaveis/banco/` é um entregável separado de modelagem/banco; a API executada neste repositório roda o `schema-h2.sql`.

---

## Explicação linha por linha

**Linha 1:** `spring.application.name=bebidas`  
Nome da aplicação (apenas identificação).

**Linha 2:** `server.port=8080`  
Porta em que o servidor web embarcado (Tomcat) ouve. A API fica acessível em `http://localhost:8080/api/...`.

**Linha 4:** `spring.datasource.url=jdbc:h2:mem:bebidas_db`  
URL do banco H2 em memória. O banco existe apenas enquanto a aplicação está rodando e é recriado a cada inicialização (não usa arquivo `.mv.db`).

**Linha 5:** `spring.datasource.username=sa`  
Usuário padrão do H2.

**Linha 6:** `spring.datasource.password=`  
Senha vazia no ambiente local em memória.

**Linha 7:** `spring.datasource.driver-class-name=org.h2.Driver`  
Driver JDBC do H2 (já declarado no `pom.xml`).

**Linha 9:** `spring.jpa.hibernate.ddl-auto=none`  
O Hibernate **não** cria nem altera tabelas. A estrutura vem do script `schema-h2.sql`.

**Linha 10:** `spring.jpa.show-sql=true`  
Mostra os comandos SQL executados no console (útil para depuração).

**Linha 11:** `spring.jpa.properties.hibernate.format_sql=true`  
Formata o SQL para ficar mais legível no console.

**Linha 12:** `spring.jpa.database-platform=org.hibernate.dialect.H2Dialect`  
Dialeto do Hibernate para H2.

**Linha 14:** `spring.sql.init.schema-locations=classpath:banco/schema-h2.sql`  
Indica o script que cria as tabelas e restrições no H2.

**Linha 15:** `spring.sql.init.mode=always`  
Executa o script acima em toda inicialização. O `schema-h2.sql` começa com `DROP TABLE IF EXISTS`, por isso pode ser reexecutado.

**Linhas 17-22:** comentários e `app.jwt.secret=${APP_JWT_SECRET:}`  
A chave JWT **não fica versionada**. A aplicação lê a variável de ambiente `APP_JWT_SECRET`, que deve conter uma chave em Base64 de no mínimo 32 bytes. Para gerar:

```bash
openssl rand -base64 48
```

Sem a variável, o `JwtUtil` interrompe a inicialização com uma mensagem explicando como configurá-la (não há chave padrão no repositório).

**Linha 23:** `app.jwt.expiration=3600000`  
Tempo de expiração do token em milissegundos: 3.600.000 ms = 3.600 segundos = 1 hora. O `LoginResponse` devolve esse valor em segundos (`expiraEm`).

**Linhas 25-27:**  
`spring.jpa.properties.hibernate.jdbc.time_zone=America/Sao_Paulo`  
`spring.jackson.time-zone=America/Sao_Paulo`  
Fuso horário usado na persistência e na serialização das datas.

---

## Relação com o contrato da API e regras de negócio

- **Porta 8080:** a API responde em `http://localhost:8080/api/...`.
- **Token expira em 3600 segundos** (conforme contrato), derivado de `app.jwt.expiration`.
- **Banco da API:** H2 em memória com `banco/schema-h2.sql`, executado automaticamente na inicialização. Não há `seed.sql` versionado: os dados de demonstração são criados via API.
- **Banco de modelagem:** o `Entregaveis/banco/schema.sql` (MySQL) é o entregável de banco; ele contém triggers/funções que não são executados pela API deste repositório.
- **Segurança:** a chave JWT vem de `APP_JWT_SECRET` e nunca é commitada.
