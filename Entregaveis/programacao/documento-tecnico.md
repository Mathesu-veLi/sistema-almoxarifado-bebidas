# Documento Técnico — API Almoxarifado Bebidas

## 1. Visão geral

API REST para controle de almoxarifado de indústria de bebidas, desenvolvida em Java + Spring Boot, integrada a banco relacional. Permite autenticação JWT, cadastros (usuários, setores, fornecedores, insumos), controle de estoque via entradas e saídas, histórico imutável de movimentações e alertas de estoque crítico.

O front-end é externo e consome exatamente as URLs, métodos HTTP e formatos JSON definidos no Contrato Técnico da API. Esta equipe é responsável exclusivamente pela API REST, regras de negócio e integração com banco de dados.

## 2. Tecnologias e versões

| Camada | Tecnologia | Versão |
|--------|------------|--------|
| Linguagem | Java | 21 |
| Framework | Spring Boot | 4.2.0 |
| Camada HTTP | Spring Web MVC | via Spring Boot 4.2.0 |
| Persistência | Spring Data JPA + Hibernate | Hibernate 7.4.x (via Spring Boot 4.2.0) |
| Banco (desenvolvimento) | H2 | 2.5.252 |
| Banco (produção/modelagem) | MySQL | 8.0.16+ |
| Segurança | Spring Security + JWT | jjwt 0.12.3 |
| Validação | Jakarta Bean Validation | via spring-boot-starter-validation |
| Build | Maven (wrapper) | — |
| Documentação/teste | Postman | coleção incluída |

## 3. Banco de dados

### Desenvolvimento
- **H2 em memória:** `jdbc:h2:mem:bebidas_db`
- **Porta:** 8080 (configurável via `server.port`)
- **Scripts:** `Entregaveis/programacao/bebidas/src/main/resources/banco/schema-h2.sql`
- **Execução:** automática na inicialização via `spring.sql.init.mode=always`

### Produção (modelagem)
- **MySQL 8.0.16+:** script em `Entregaveis/banco/schema.sql` (estrutura; sem script de carga)

### Tabelas
`usuarios`, `setores`, `fornecedores`, `insumos`, `movimentacoes`

## 4. Configurações necessárias

Arquivo: `Entregaveis/programacao/bebidas/src/main/resources/application.properties`

| Propriedade | Valor | Observação |
|-------------|-------|------------|
| `server.port` | 8080 | porta da aplicação |
| `spring.datasource.url` | `jdbc:h2:mem:bebidas_db` | H2 em memória |
| `spring.jpa.hibernate.ddl-auto` | none | esquema gerenciado manualmente |
| `spring.sql.init.mode` | always | carrega o schema na inicialização (sem seed; banco inicia vazio) |
| `app.jwt.secret` | `${APP_JWT_SECRET}` | chave Base64 (mínimo 32 bytes) lida da variável de ambiente; **sem valor padrão** — a aplicação não inicia sem ela |
| `app.jwt.expiration` | 3600000 | 3600 segundos (1 hora) |
| `spring.jackson.time-zone` | America/Sao_Paulo | fuso horário para serialização |
| `spring.jpa.properties.hibernate.jdbc.time_zone` | America/Sao_Paulo | fuso do banco |

**Não versionar senhas reais nem a chave JWT em produção.**

## 5. Arquitetura

Camadas organizadas em **Controller → Service → Repository → Banco relacional**:

- **Controller:** expõe rotas REST, recebe JSON, aplica `@Valid` nos DTOs de entrada e devolve status HTTP conforme contrato.
- **Service:** aplica regras de negócio, controla transações (`@Transactional`) e converte entidades em DTOs.
- **Repository:** interfaces Spring Data JPA para consulta e gravação no banco.
- **DTO:** objetos de transporte de dados; nunca expõem senhas ou hashes.
- **Exception Handler:** `@RestControllerAdvice` centraliza erros no formato `{status, mensagem, timestamp}`.
- **Security:** `SecurityFilterChain` com filtro JWT (`OncePerRequestFilter`) antes de `UsernamePasswordAuthenticationFilter`. Apenas `POST /api/usuarios` e `POST /api/auth/login` são públicos.

## 6. Endpoints (26 operações)

| Grupo | Endpoints | Total |
|-------|-----------|-------|
| Usuários e autenticação | `POST /api/usuarios`, `POST /api/auth/login`, `GET /api/usuarios/me`, `GET /api/usuarios`, `GET /api/usuarios/{id}`, `PUT /api/usuarios/{id}`, `DELETE /api/usuarios/{id}` | 7 |
| Setores | `POST /api/setores`, `GET /api/setores`, `GET /api/setores/{id}`, `PUT /api/setores/{id}`, `DELETE /api/setores/{id}` | 5 |
| Fornecedores | `POST /api/fornecedores`, `GET /api/fornecedores`, `GET /api/fornecedores/{id}`, `PUT /api/fornecedores/{id}`, `DELETE /api/fornecedores/{id}` | 5 |
| Insumos | `POST /api/insumos`, `GET /api/insumos`, `GET /api/insumos/{id}`, `PUT /api/insumos/{id}`, `DELETE /api/insumos/{id}` | 5 |
| Movimentações | `POST /api/movimentacoes`, `GET /api/movimentacoes`, `GET /api/movimentacoes/{id}` | 3 |
| Alertas | `GET /api/alertas/estoque` | 1 |
| **Total** | | **26** |

Coleção Postman: `Entregaveis/programacao/bebidas/AlmoxarifadoBebidas.postman_collection.json`

## 7. Regras de negócio implementadas (RN-01 a RN-16)

- **RN-01:** saldo começa em zero; muda somente por ENTRADA ou SAIDA; nunca por edição direta do cadastro.
- **RN-02:** entradas aumentam, saídas diminuem o saldo; quantidades positivas; UN inteira; KG/L até 3 casas decimais.
- **RN-03:** não permite saldo negativo, inclusive com retiradas simultâneas (controle de concorrência via lock pessimista).
- **RN-04:** histórico e atualização de saldo constituem operação transacional única (rollback em falha).
- **RN-05:** toda movimentação registra usuário autenticado (JWT), data operacional informada, data/hora real do registro e saldos anterior/posterior.
- **RN-06:** SAIDA exige setor ativo; ENTRADA pode ter lote e validade opcionais; não há saldo separado por lote.
- **RN-07:** movimentações são imutáveis; não existem endpoints de edição ou exclusão do histórico.
- **RN-08:** insumos com histórico são inativados (ativo=false), não excluídos; referências preservadas.
- **RN-09:** cadastros inativos continuam consultáveis por ID; listagens mostram ativos por padrão e aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** setores, fornecedores, insumos e usuários podem ser reativados pela atualização do atributo `ativo`.
- **RN-11:** cada insumo tem um único fornecedor principal; alterações respeitam vínculos e situação ativa.
- **RN-12:** alerta quando `quantidadeAtual <= estoqueMinimo`, considerando somente insumos ativos.
- **RN-13:** data operacional informada pelo cliente, não pode ser futura; não muda a ordem contábil de registro dos saldos.
- **RN-14:** cadastro de usuário e login são públicos; todos os demais endpoints exigem JWT.
- **RN-15:** todos os usuários autenticados possuem as mesmas permissões; a senha nunca é devolvida na API.
- **RN-16:** pesquisa de insumos por nome é parcial e ignora caixa; ordenação alfabética via banco ou Java.

## 8. Segurança

- Senhas armazenadas com hash BCrypt (não texto puro).
- Senha nunca devolvida nas respostas da API.
- Endpoints públicos: `POST /api/usuarios` (cadastro) e `POST /api/auth/login` (autenticação).
- Todos os demais endpoints exigem `Authorization: Bearer <JWT>`.
- Token expira em 3600 segundos.
- Respostas de erro 401 padronizadas no formato `{status, mensagem, timestamp}`.

## 9. Códigos de erro

| HTTP | Situação | Exemplo |
|------|----------|---------|
| 400 | Validação de entrada | "O campo nome é obrigatório" |
| 401 | Credenciais inválidas ou token ausente/inválido/expirado | "Credenciais inválidas" / "Autenticação necessária" |
| 404 | Recurso não encontrado | "Insumo não encontrado" |
| 409 | Violação de regra/estado | "Login já cadastrado", "Quantidade solicitada superior ao estoque disponível" |
| 500 | Falha inesperada | "Erro interno do servidor" |

## 10. Execução local

```bash
cd Entregaveis/programacao/bebidas
./mvnw spring-boot:run
```

A API sobe na porta 8080 com H2 em memória e banco vazio (sem seed).

## 11. Testes

- **Testes manuais:** via collection Postman (26 operações).
- **Relatório de testes:** `Entregaveis/programacao/relatorio-testes.md` (CT01 a CT22).
- **Demonstração prática:** `Entregaveis/programacao/demonstracao-pratica.md`.
