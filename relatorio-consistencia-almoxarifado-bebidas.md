# Relatório de consistência — Almoxarifado de Bebidas

**Base de comparação:** `Contrato_Tecnico_API_Industria_Bebidas.docx` e `Enunciado_Projeto_Integrador_Industria_Bebidas.docx`
**Escopo:** código Java, schemas, Postman, documentos de entrega, `docs/explicacao`, Modelagem, README, TODO e histórico Git.

**Limites da análise:** não foi possível compilar nem executar a API (o ambiente não tem Maven nem acesso ao Maven Central). Tudo vem de leitura do código e do `git log`. Os 57 arquivos de `docs/explicacao` e o `documento-casos-de-uso.md` foram conferidos por busca e amostragem, não linha a linha.

---

## 1. Divergências do contrato (corrigir primeiro)

| # | Problema | Onde | Referência |
|---|----------|------|------------|
| 1 | `?ativo=todos` devolve só ativos em usuários, setores, fornecedores e insumos. O código usa `if (filtro == null \|\| filtro)`, mas `null` significa "todos". Regressão do commit `0a1fdcf`. O relatório de testes marca CT18 como ✅, o que não procede com esse código. | `UsuarioService`, `SetorService`, `FornecedorService`, `InsumoService` (`listar`) | CT18, RN-09 |
| 2 | Validações de entrada respondem 409 em vez de 400: tipo inválido, UN fracionária, validade anterior à data, SAÍDA com lote/validade, SAÍDA sem setor, estoque mínimo fracionário em UN. | `MovimentacaoService`, `InsumoService` (`BusinessException`) | Contrato §6; RF 23; casos de uso |
| 3 | KG/L com mais de 3 casas decimais não é validado na movimentação. `MovimentacaoRequest` não tem `@Digits` e `validarQuantidade` só checa UN. | `MovimentacaoRequest`, `MovimentacaoService.validarQuantidade` | RN-02; RF 23 (CA 04) |
| 4 | `GET /movimentacoes?tipo=XYZ` retorna 500. `Tipo.valueOf` lança `IllegalArgumentException` e cai no handler genérico. | `MovimentacaoService.listar` | Contrato §6; RF 24 |
| 5 | Rota inexistente, método errado e Content-Type errado viram 500. O `@ExceptionHandler(Exception.class)` engole 404, 405 e 415 e não loga nada. | `GlobalExceptionHandler.handleGeneric` | Contrato §6 |
| 6 | PUT de insumo: a unidade é sempre imutável. O contrato e o RF 21 dizem "imutável após existir movimentação". | `InsumoService.atualizar` | Contrato §4 (PUT insumos) |
| 7 | Reativar setor com nome igual ao de outro setor ativo passa, porque a duplicidade só é checada quando o nome muda. | `SetorService.atualizar` | Contrato §4 (setores) |
| 8 | `UsuarioService.listar` não ordena por id (os outros services ordenam). | `UsuarioService.listar` | Contrato §2 |

## 2. Divergências menores

- `LocalDate.now()` usa o fuso do servidor, mas o registro usa America/Sao_Paulo. Em servidor UTC, a validação de "data futura" pode errar à noite (`MovimentacaoService.validarData`).
- Faltam `@Size` em nome, login, descrição e lote. Texto maior que a coluna vira 409 genérico de integridade, não 400.
- `JwtAuthFilter` responde "Autenticacao necessaria" sem acento e sem charset. `RestAuthenticationEntryPoint` responde "Autenticação necessária".
- O regex de telefone `\d{10,11}` é mais restritivo que o contrato, que só diz "opcional".
- `LoginResponse` tem `3600L` fixo, em vez de derivar de `app.jwt.expiration`.
- Chave JWT default versionada em `application.properties` (commit `839cb55`). O Javadoc de `JwtUtil` e a análise de engenharia dizem que a chave não é versionada e que a aplicação não sobe sem a variável de ambiente. O valor default tem 63 caracteres e não é Base64 estrito; funciona por causa do fallback para UTF-8.
- Banco:
  - A API roda `schema-h2.sql` e não tem driver MySQL no `pom.xml`. O `schema.sql` MySQL (com triggers e funções) é um entregável separado do que a API executa, e o documento técnico o chama de "produção".
  - O `schema.sql` não é re-executável: `CREATE FUNCTION` não tem `DROP FUNCTION IF EXISTS`.
  - A RN-07 bloqueia UPDATE por trigger, mas não DELETE.
  - `Movimentacao.dataRegistro` usa `columnDefinition = "TIMESTAMP WITH TIME ZONE"`, que o MySQL não tem e que difere do `schema-h2.sql` (`TIMESTAMP`).
  - O H2 perde triggers e alguns CHECKs do MySQL (CNPJ por regexp, `ativo IN (0,1)`).

## 3. Código morto

- `EntityNotFoundException` e `EntidadeDuplicadaException`: nunca são lançadas. Existem só handler, imports e docs.
- `JwtUtil.isTokenValid` não é chamado. `extractExpiration` e `isTokenExpired` só servem a ele.
- `UsuarioController.me` e `MovimentacaoController.extrairToken`: o `if (authorization == null ...)` é inalcançável (o filtro barra antes e `@RequestHeader` é obrigatório). O `AuthenticationException` customizado fica praticamente sem uso e ainda colide de nome com o do Spring Security.
- Esses dois controllers reparseiam o JWT à mão em vez de usar o `SecurityContext`. O `JwtAuthFilter` monta um `User` simples, então `UserDetailsImpl.getId/getLogin/getSenha/isAtivo` não são usados.
- `UsuarioRequest.ativo`: campo marcado como "ignorado".
- 19 imports sem uso:
  - `UsuarioController`: `ValidationException`
  - `FornecedorRequest`, `SetorRequest`: `NotNull`
  - `FornecedorRepository`: `Param`
  - `MovimentacaoRepository`: `Page`, `Pageable`
  - `AlertaService`: `BigDecimal`
  - `FornecedorService`: `EntityNotFoundException`, `BusinessException`
  - `InsumoService`: `EntityNotFoundException`, `Sort`
  - `MovimentacaoService`: `EntityNotFoundException`, `EstoqueInsuficienteException`, `LocalDateTime`
  - `SetorService`: `EntityNotFoundException`, `BusinessException`
  - `UsuarioService`: `EntityNotFoundException`, `BusinessException`, `ValidationException`
- Redundâncias:
  - `parseTipo` é chamado duas vezes em `MovimentacaoService`.
  - `FiltroAtivo.interpretar` roda no controller e de novo no service (Fornecedor, Setor, Usuário).
  - `quantidade <= 0` é checado depois de `@Positive`.
  - `JpaSpecificationExecutor` em Insumo, Setor e Fornecedor não é usado.
- `pom.xml` com boilerplate vazio (`<name/>`, `<license/>`, `<developer/>`, `<scm>` e executions vazias do compiler plugin).
- Mensagens da API vazam "(RN-02)" e "(RN-13)". Algumas mensagens de `MovimentacaoRequest` estão sem acento.
- `.gitignore` raiz tem regra para banco H2 em arquivo, que não é usado (o banco é em memória).

## 4. Documentação desatualizada

| Arquivo | Problema |
|---------|----------|
| `docs/explicacao/*` | 36 de 57 arquivos descrevem anotações Lombok (removido no commit `eac8f6a`). `application.properties.md` descreve MySQL, porta 8081, `seed.sql` e chave placeholder; o real é H2, 8080, sem seed e `APP_JWT_SECRET`. Falta doc para `AuthenticationException`. O roadmap lista as duas exceções mortas como ativas. |
| `engenharia-de-software-analise.md` | Cita Lombok, MySQL, Java 17+ e `ddl-auto=validate` (o real é `none`). Diz que há testes de persistência (só existe `contextLoads`) e matriz de rastreabilidade nos RNF (não existe). Diz que `regras-de-negocio.md` traz impacto e validação por regra (é uma lista simples). Aponta pastas inexistentes (`Banco de Dados/`, `modelagem/`) e cita `engenharia_de_software.md`, que não está no repo. A nota sobre diagramas só em link externo já não vale (há PNGs). |
| `documento-tecnico.md` | Spring Web, Data e Hibernate com versão "4.2.0" (é a versão do Boot). Caminhos de relatório e demonstração errados (`Entregaveis/…` em vez de `Entregaveis/programacao/…`). Afirma KG/L até 3 casas como implementado (item 1.3). Versão do H2 (2.5.252) não conferida. |
| `demonstracao-pratica.md` | Mesmos caminhos errados do documento técnico. |
| `Diversos/TODO.md` | 193 caixas abertas contra 5 marcadas. Fala de MySQL, seed, `.opencode` e `Banco de Dados/`. O README diz que o TODO foi removido. |
| `requisitos-nao-funcionais.md` | RNF-05 (token de no máximo 15 min) contradiz o contrato (3600 s). RNF-09 (RBAC) contradiz a RN-15 e o escopo. RNF-04, 07, 12, 13, 14 e 15 (backup, multi-tenant, /health, Docker, LGPD, monitoramento) não têm implementação nem justificativa de fora de escopo. |
| `diagrama-comunicacao.md` | Usa `BancoMySQL` e `JwtFilter` (a classe é `JwtAuthFilter`; o banco é H2). |
| `diagrama-sequencia.md` | Aponta para `C:\Users\aluno.lauro\...`, fora do repo. Não há PNG. |
| `diagrama-classes.png` | Enums `TipoMovimentacao` e `UnidadeMedida`, mas o código tem `Movimentacao.Tipo` e `Insumo.UnidadeMedida`. Os métodos `aceitaCasasDecimais`, `precisaAlerta`, `aplicarEntrada/Saida`, `isSaida` e `verificarSenha` não existem. |

## 5. Testes e evidências

- O relatório de testes marca CT01 a CT22 como ✅, com evidência digitada à mão. O CT07 mostra um JSON sem `unidadeMedida`, campo que o DTO atual retorna, então a evidência é antiga.
- O Postman tem 31 requisições (26 do contrato mais 5 auxiliares), todas positivas, sem `pm.test` e sem query params (`ativo=todos`, `nome=`, filtros). Não cobre CT02, 04, 05, 11–13, 16 e 18–21, embora o relatório cite a coleção como evidência de todos.
- O único teste automatizado é `contextLoads`. CT19 (rollback) e CT20 (concorrência) não têm teste.
- O working tree tem mudanças não commitadas:
  - `seed.sql` e `seed-h2.sql` deletados;
  - `documento-tecnico.md`, `relatorio-testes.md` e `demonstracao-pratica.md` movidos de `Entregaveis/` para `Entregaveis/programacao/`;
  - porta de 8085 (HEAD) para 8080;
  - `.dsh/`, `.opencode/` e arquivos `.patch` deletados.

## 6. O que está conforme

- As 26 rotas existem, com os verbos corretos.
- JWT de 3600 s e senha com BCrypt.
- 201 e 204 corretos; senha nunca exposta.
- Só `POST /usuarios` e `POST /auth/login` são públicos.
- Lock pessimista e `@Transactional` na movimentação.
- Não há PUT nem DELETE de histórico.
- Ordenação do histórico (`dataRegistro` desc, `id` desc) e alerta com `<=` somente para ativos.
- `ativo` inválido ou `dataInicio > dataFim` retornam 400.
- Java nativo sem Lombok, coerente com o README.

## 7. Ordem sugerida de correção

1. Itens 1.1 a 1.4 (afetam testes do contrato).
2. Itens 1.5 a 1.8.
3. Regravar relatório de testes e Postman com casos negativos e `ativo=todos`.
4. Atualizar `docs/explicacao`, `documento-tecnico.md`, `engenharia-de-software-analise.md`, `TODO.md` e RNF.
5. Remover código morto e imports sem uso.
