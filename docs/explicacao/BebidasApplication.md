# Explicação da classe `BebidasApplication`

**Caminho:** `src/main/java/com/senai/bebidas/BebidasApplication.java`  
**Pacote:** `com.senai.bebidas`  
**Tipo:** Classe principal da aplicação Spring Boot — ponto de partida do programa  
**Camada:** Aplicação

## Resumo para quem não sabe nada de código

Esta é a "porta de entrada" da aplicação. Quando alguém executa o programa, este é o primeiro código que roda. Ela contém o método `main`, que é o ponto de partida de qualquer programa Java. A anotação `@SpringBootApplication` diz ao Spring que esta é a classe principal da aplicação Spring Boot, que deve:
1. Escanear todos os pacotes abaixo dela (`com.senai.bebidas`) para encontrar controllers, services, repositories, configurações de segurança, etc.
2. Configurar automaticamente o banco de dados, a web, o JPA, a segurança e outras funcionalidades.
3. Iniciar o servidor web embarcado (Tomcat) na porta configurada (8080).

---

## Explicação linha por linha (sem imports)

**Linha 6:** `@SpringBootApplication`  
Anotação principal do Spring Boot. É na verdade um conjunto de três anotações em uma:
- `@SpringBootConfiguration`: marca como classe de configuração.
- `@EnableAutoConfiguration`: ativa a configuração automática do Spring Boot (configura banco, web, JPA, etc. com base nas dependências).
- `@ComponentScan`: escaneia o pacote da classe e subpacotes para encontrar beans (@Controller, @Service, @Repository, @Component, etc.).

**Linha 7:** `public class BebidasApplication {`  
Declara a classe principal.

**Linha 9-11:**  
`public static void main(String[] args) {`  
`SpringApplication.run(BebidasApplication.class, args);`  
`}`  
Método `main`: ponto de entrada da aplicação. `SpringApplication.run` inicia o contexto do Spring, carrega todas as configurações, inicia o servidor web e deixa a aplicação pronta para receber requisições HTTP.

**Linha 12:** `}`  
Fecha a classe.

---

## Como executar

1. Tenha o MySQL rodando em `localhost:3306` com o banco `bebidas_db` (ou deixe `createDatabaseIfNotExist=true` criar automaticamente).
2. Defina a variável de ambiente `APP_JWT_SECRET` com uma chave Base64 de no mínimo 32 bytes (ex: `openssl rand -base64 48`).
3. Execute: `./mvnw spring-boot:run` ou `mvn spring-boot:run` na pasta do projeto.
4. A aplicação sobe na porta `8080` (configurado em `application.properties`).
