# Explicação do arquivo `application.properties`

**Caminho:** `src/main/resources/application.properties`  
**Tipo:** Arquivo de configuração da aplicação Spring Boot  
**Camada:** Configuração

## Resumo para quem não sabe nada de código

Este arquivo contém as configurações da aplicação: em que porta ela roda, como se conectar ao banco de dados, qual dialeto usar, se mostra os SQLs no console, onde ficam os scripts de criação do banco e dados de demonstração, e a chave secreta do JWT. É como um "painel de controles" da aplicação.

---

## Explicação linha por linha

**Linha 1:** `spring.application.name=bebidas`  
Nome da aplicação (apenas identificação).

**Linha 2:** `server.port=8081`  
Porta em que o servidor web embarcado (Tomcat) vai ouvir. A API estará acessível em `http://localhost:8081`.

**Linha 4:** `spring.datasource.url=jdbc:mysql://localhost:3306/bebidas_db?createDatabaseIfNotExist=true`  
URL de conexão com o banco MySQL:
- `localhost:3306`: servidor MySQL na máquina local, porta padrão.
- `bebidas_db`: nome do banco de dados.
- `createDatabaseIfNotExist=true`: cria o banco automaticamente se não existir.

**Linha 5:** `spring.datasource.username=root`  
Usuário do banco de dados.

**Linha 6:** `spring.datasource.password=`  
Senha do banco de dados (vazia por padrão em desenvolvimento local).

**Linha 7:** `spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver`  
Driver JDBC do MySQL.

**Linha 9:** `spring.jpa.hibernate.ddl-auto=none`  
Não deixa o Hibernate criar/alterar tabelas automaticamente. A estrutura do banco vem do script `schema.sql`, executado manualmente no MySQL Workbench/XAMPP.

**Linha 10:** `spring.jpa.show-sql=true`  
Mostra os comandos SQL executados no console (útil para depuração).

**Linha 11:** `spring.jpa.properties.hibernate.format_sql=true`  
Formata o SQL para ficar mais legível no console.

**Linha 12:** `spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect`  
Dialeto do Hibernate para MySQL (gera SQL compatível com MySQL).

**Linha 14-19:**  
`spring.sql.init.schema-locations=`  
`# seed.sql já foi executado manualmente no MySQL (não rodar novamente para evitar duplicidade)`  
`spring.sql.init.data-locations=`  
`spring.sql.init.mode=never`  
Os scripts SQL (`schema.sql` e `seed.sql`) são executados manualmente no MySQL, não na inicialização da aplicação. O `schema.sql` contém `DELIMITER`, que o Spring/JDBC não entende, por isso não é rodado automaticamente. O `seed.sql` já foi executado manualmente para evitar duplicidade de dados ao reiniciar.

**Linha 21-23:**  
`# Configuracao do JWT.`  
`app.jwt.secret=SUA_CHAVE_SECRETA_AQUI_MINIMO_256_BITS`  
`app.jwt.expiration=3600000`  
Chave secreta usada para assinar e verificar tokens JWT. O valor acima é um exemplo e deve ser trocado por uma chave real (mínimo 256 bits). O tempo de expiração do token é 3600000 ms = 3600 segundos = 1 hora.

---

## Relação com o contrato da API e regras de negócio

- **Porta 8081:** a API responde em `http://localhost:8081/api/...`.
- **Token expira em 3600 segundos** (conforme contrato).
- **Banco:** MySQL com scripts `schema.sql` (estrutura, executado manualmente no MySQL Workbench/XAMPP) e `seed.sql` (dados de demonstração, executado manualmente).
- **Segurança:** a chave JWT é configurada em `app.jwt.secret` (exemplo versionado; trocar por uma chave real antes de usar em produção).
