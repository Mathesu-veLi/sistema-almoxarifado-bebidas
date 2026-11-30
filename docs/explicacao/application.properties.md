# Explicação do arquivo `application.properties`

**Caminho:** `src/main/resources/application.properties`  
**Tipo:** Arquivo de configuração da aplicação Spring Boot  
**Camada:** Configuração

## Resumo para quem não sabe nada de código

Este arquivo contém as configurações da aplicação: em que porta ela roda, como se conectar ao banco de dados, qual dialeto usar, se mostra os SQLs no console, onde ficam os scripts de criação do banco e dados de demonstração, e a chave secreta do JWT. É como um "painel de controles" da aplicação. Alguns valores vêm de variáveis de ambiente (como a chave JWT) para não serem versionados no Git por segurança.

---

## Explicação linha por linha

**Linha 1:** `spring.application.name=bebidas`  
Nome da aplicação (apenas identificação).

**Linha 2:** `server.port=8080`  
Porta em que o servidor web embarcado (Tomcat) vai ouvir. A API estará acessível em `http://localhost:8080`.

**Linha 4:** `spring.datasource.url=jdbc:mysql://localhost:3306/bebidas_db?createDatabaseIfNotExist=true&connectionTimeZone=America/Sao_Paulo`  
URL de conexão com o banco MySQL:
- `localhost:3306`: servidor MySQL na máquina local, porta padrão.
- `bebidas_db`: nome do banco de dados.
- `createDatabaseIfNotExist=true`: cria o banco automaticamente se não existir.
- `connectionTimeZone=America/Sao_Paulo`: fuso horário da conexão.

**Linha 5:** `spring.datasource.username=root`  
Usuário do banco de dados.

**Linha 6:** `spring.datasource.password=`  
Senha do banco de dados (vazia por padrão em desenvolvimento local).

**Linha 7:** `spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver`  
Driver JDBC do MySQL.

**Linha 9:** `spring.jpa.hibernate.ddl-auto=none`  
Não deixa o Hibernate criar/alterar tabelas automaticamente. A estrutura do banco vem dos scripts `schema.sql` e `seed.sql`.

**Linha 10:** `spring.jpa.show-sql=true`  
Mostra os comandos SQL executados no console (útil para depuração).

**Linha 11:** `spring.jpa.properties.hibernate.format_sql=true`  
Formata o SQL para ficar mais legível no console.

**Linha 12:** `spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect`  
Dialeto do Hibernate para MySQL (gera SQL compatível com MySQL).

**Linha 14-16:**  
`spring.sql.init.schema-locations=file:../../../../banco/schema.sql`  
`spring.sql.init.data-locations=file:../../../../banco/seed.sql`  
`spring.sql.init.mode=always`  
Define onde ficam os scripts de estrutura (`schema.sql`) e de dados de demonstração (`seed.sql`), e que devem ser executados sempre que a aplicação inicia.

**Linha 18-22:** Comentários sobre a chave JWT.  
**Linha 23:** `app.jwt.secret=${APP_JWT_SECRET:}`  
Lê a chave secreta do JWT da variável de ambiente `APP_JWT_SECRET`. Se não estiver definida, fica vazia (a aplicação não sobe porque o `JwtUtil` lança exceção no `@PostConstruct`).

**Linha 24:** `app.jwt.expiration=3600000`  
Tempo de expiração do token JWT em milissegundos (3600000 ms = 3600 segundos = 1 hora).

**Linha 26-27:**  
`spring.jpa.properties.hibernate.jdbc.time_zone=America/Sao_Paulo`  
`spring.jackson.time-zone=America/Sao_Paulo`  
Define o fuso horário para datas/horas no banco e na serialização JSON (OffsetDateTime).

---

## Relação com o contrato da API e regras de negócio

- **Porta 8080:** a API responde em `http://localhost:8080/api/...`.
- **Token expira em 3600 segundos** (conforme contrato).
- **Fuso horário:** datas/horas usam `America/Sao_Paulo` (dataRegistro das movimentações).
- **Banco:** MySQL com scripts `schema.sql` (estrutura) e `seed.sql` (dados de demonstração).
- **Segurança:** a chave JWT vem de variável de ambiente, nunca versionada no Git.
