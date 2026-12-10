# Relatório de Testes — API Almoxarifado Bebidas

**Projeto:** Indústria de Bebidas — Módulo 2  
**Versão da API:** 1.0  
**Data da execução:** 09/12/2026  
**Ambiente:** Spring Boot 4.2.0, Java 21, H2 em memória, porta de teste 18080  
**Como foi executado:** build com `mvn package -DskipTests`, subida do JAR com `APP_JWT_SECRET` definido e execução de um script de verificação HTTP contra a API real (não foram usados mocks).  
**Evidências:** respostas HTTP observadas na execução; collection Postman em `Entregaveis/programacao/bebidas/AlmoxarifadoBebidas.postman_collection.json`.

## Sumário

| CT | Teste | Status | Observação |
|----|-------|--------|------------|
| CT01 | Cadastrar usuário válido | ✅ | 201; resposta sem campo senha |
| CT02 | Login duplicado | ✅ | 409 |
| CT03 | Login correto | ✅ | 200; JWT com `expiraEm: 3600` |
| CT04 | Login incorreto ou usuário inativo | ✅ | 401 nos dois cenários |
| CT05 | GET protegido sem token | ✅ | 401 |
| CT06 | Criar setor/fornecedor | ✅ | 201 para os dois cadastros |
| CT07 | Criar insumo | ✅ | 201; `quantidadeAtual: 0`; `unidadeMedida` presente |
| CT08 | Listar e pesquisar insumos | ✅ | 200; busca parcial, ignora caixa, ordem alfabética |
| CT09 | Entrada de 100 | ✅ | 201; saldo anterior 0, saldo atual 100 |
| CT10 | Saída de 30 | ✅ | 201; saldo anterior 100, saldo atual 70 |
| CT11 | Saída maior que saldo | ✅ | 409; saldo permaneceu 70 |
| CT12 | Quantidade zero/negativa | ✅ | 400 nos dois cenários |
| CT13 | Insumo inativo em movimentação | ✅ | 409 |
| CT14 | Filtrar histórico | ✅ | 200; apenas registros `SAIDA` do insumo filtrado |
| CT15 | Alertas de estoque | ✅ | 200; somente situação `CRITICO` |
| CT16 | Excluir insumo com histórico | ✅ | 204; `ativo=false`; histórico preservado |
| CT17 | Reativar cadastro por PUT | ✅ | 200; `ativo=true` |
| CT18 | Listagem `?ativo=todos` | ✅ | inclui inativos; `?ativo=false` só inativos |
| CT19 | Falha durante registro de movimentação | ✅ | falha forçada por estouro de `DECIMAL(15,3)`; transação revertida; saldo e histórico inalterados |
| CT20 | Duas saídas concorrentes com saldo insuficiente | ✅ | uma requisição 201 e outra 409; saldo final 2 |
| CT21 | Data operacional futura | ✅ | 400 |
| CT22 | Entrada com lote e validade opcionais | ✅ | 201; lote e validade preservados |

**Resultado da execução:** 41 verificações dos casos CT01–CT22 executadas com sucesso, incluindo CT19 e CT20.

## Detalhe por caso de teste

### CT01 — Cadastrar usuário válido
- **Entrada:** `POST /api/usuarios` `{ "nome": "João Silva", "login": "joao.silva", "senha": "Senha123" }`
- **Esperado:** HTTP 201; JSON sem senha/hash.
- **Observado:** HTTP 201; resposta sem `senha`/`senhaHash`.
- **Evidência:** status 201 e inspeção do JSON retornado.

### CT02 — Login duplicado
- **Entrada:** `POST /api/usuarios` com `login` já existente.
- **Esperado:** HTTP 409.
- **Observado:** HTTP 409.
- **Evidência:** status 409 retornado pelo `GlobalExceptionHandler`.

### CT03 — Login correto
- **Entrada:** `POST /api/auth/login` `{ "login": "joao.silva", "senha": "Senha123" }`
- **Esperado:** HTTP 200; `expiraEm: 3600`.
- **Observado:** HTTP 200; `expiraEm` igual a 3600 (derivado de `app.jwt.expiration`).
- **Evidência:** corpo do login com token e `expiraEm`.

### CT04 — Login incorreto ou usuário inativo
- **Entrada:** login com senha errada; login de usuário inativado.
- **Esperado:** HTTP 401 nos dois cenários.
- **Observado:** HTTP 401 nos dois cenários.
- **Evidência:** status das duas tentativas.

### CT05 — GET protegido sem token
- **Entrada:** `GET /api/usuarios` sem `Authorization`.
- **Esperado:** HTTP 401.
- **Observado:** HTTP 401.
- **Evidência:** status retornado pelo filtro/entry point.

### CT06 — Criar setor/fornecedor
- **Entrada:** `POST /api/setores` e `POST /api/fornecedores`.
- **Esperado:** HTTP 201 nos dois.
- **Observado:** HTTP 201 nos dois.
- **Evidência:** respostas com `id` gerado.

### CT07 — Criar insumo
- **Entrada:** `POST /api/insumos` `{ "nome": "Garrafa PET 2L", "unidadeMedida": "UN", "estoqueMinimo": 5, "fornecedorId": 1 }`
- **Esperado:** HTTP 201; `quantidadeAtual: 0`; DTO com `unidadeMedida`.
- **Observado:** HTTP 201; `quantidadeAtual: 0`; `unidadeMedida: "UN"`.
- **Evidência:** JSON atual do DTO (inclui `unidadeMedida`).

### CT08 — Listar e pesquisar insumos
- **Entrada:** `GET /api/insumos?nome=garrafa` e `GET /api/insumos`.
- **Esperado:** HTTP 200; busca parcial, ignora caixa, ordem alfabética.
- **Observado:** HTTP 200; encontrou "Garrafa PET 2L" com termo minúsculo; retorno ordenado (`Açúcar KG`, `Garrafa PET 2L`).
- **Evidência:** lista retornada pela API.

### CT09 — Entrada de 100
- **Entrada:** `POST /api/movimentacoes` `ENTRADA` de 100 para insumo com saldo 0.
- **Esperado:** HTTP 201; saldo anterior 0, saldo atual 100.
- **Observado:** HTTP 201; `saldoAtual: 100`.
- **Evidência:** JSON da movimentação.

### CT10 — Saída de 30
- **Entrada:** `POST /api/movimentacoes` `SAIDA` de 30 com setor ativo.
- **Esperado:** HTTP 201; saldo atual 70.
- **Observado:** HTTP 201; `saldoAtual: 70`.
- **Evidência:** JSON da movimentação.

### CT11 — Saída maior que saldo
- **Entrada:** `POST /api/movimentacoes` `SAIDA` de 9999 com saldo 70.
- **Esperado:** HTTP 409; saldo inalterado.
- **Observado:** HTTP 409; consulta posterior confirmou saldo 70.
- **Evidência:** status 409 e saldo após a tentativa.

### CT12 — Quantidade zero/negativa
- **Entrada:** `ENTRADA` com quantidade 0 e com quantidade -5.
- **Esperado:** HTTP 400 nos dois.
- **Observado:** HTTP 400 nos dois.
- **Evidência:** status de validação.

### CT13 — Insumo inativo em movimentação
- **Entrada:** insumo com histórico foi inativado por `DELETE` e depois recebeu nova tentativa de movimentação.
- **Esperado:** HTTP 409.
- **Observado:** HTTP 409.
- **Evidência:** status retornado pelo service.

### CT14 — Filtrar histórico
- **Entrada:** `GET /api/movimentacoes?insumoId=X&tipo=SAIDA`.
- **Esperado:** HTTP 200; somente `SAIDA` do insumo.
- **Observado:** HTTP 200; todos os itens retornados eram `SAIDA`.
- **Evidência:** lista filtrada.

### CT15 — Alertas de estoque
- **Entrada:** `GET /api/alertas/estoque`.
- **Esperado:** HTTP 200; somente insumos ativos com `quantidadeAtual <= estoqueMinimo`, situação `CRITICO`.
- **Observado:** HTTP 200; todos os itens com `situacao: "CRITICO"`.
- **Evidência:** lista de alertas.

### CT16 — Excluir insumo com histórico
- **Entrada:** `DELETE /api/insumos/{id}` de insumo com movimentações.
- **Esperado:** HTTP 204; `ativo=false`; histórico preservado.
- **Observado:** HTTP 204; consulta por ID retornou `ativo=false`; a quantidade de movimentações permaneceu igual.
- **Evidência:** consulta por ID e contagem do histórico antes/depois.

### CT17 — Reativar cadastro por PUT
- **Entrada:** `PUT /api/insumos/{id}` com `ativo: true`.
- **Esperado:** HTTP 200; `ativo=true`.
- **Observado:** HTTP 200; `ativo=true`.
- **Evidência:** JSON de resposta.

### CT18 — Listagem `?ativo=todos`
- **Entrada:** `GET /api/insumos?ativo=todos`, `?ativo=false` e listagem padrão.
- **Esperado:** `?ativo=todos` inclui inativos; `?ativo=false` só inativos; padrão só ativos.
- **Observado:** os três cenários conforme o esperado.
- **Evidência:** listas retornadas.

### CT19 — Falha durante registro de movimentação
- **Entrada:** insumo com saldo `999999999999`; nova `ENTRADA` de `999999999999` faria o saldo (`1999999999998`) exceder `DECIMAL(15,3)`.
- **Esperado:** falha com rollback integral; saldo e histórico inalterados.
- **Observado:** HTTP 409 "Operação viola uma restrição de integridade dos dados"; saldo permaneceu `999999999999` e a consulta de movimentações continuou com 1 registro.
- **Evidência:** log do Hibernate (`Value too long for column "SALDO_ATUAL DECIMAL(15,3)"`), status 409 e consultas posteriores de saldo/histórico.

### CT20 — Duas saídas concorrentes com saldo insuficiente
- **Entrada:** insumo com saldo 10; duas threads dispararam simultaneamente `SAIDA` de 8 cada.
- **Esperado:** uma resposta 201 e uma 409; saldo final 2 (nunca negativo).
- **Observado:** códigos `[201, 409]` e saldo final 2.
- **Evidência:** códigos HTTP das duas requisições e consulta do saldo.

### CT21 — Data operacional futura
- **Entrada:** `POST /api/movimentacoes` com `dataMovimentacao: "2099-01-01"`.
- **Esperado:** HTTP 400.
- **Observado:** HTTP 400.
- **Evidência:** status de validação.

### CT22 — Entrada com lote e validade opcionais
- **Entrada:** `POST /api/movimentacoes` `ENTRADA` com `lote: "PET-001"` e `validade: "2027-05-10"`.
- **Esperado:** HTTP 201; lote e validade preservados.
- **Observado:** HTTP 201; `lote` e `validade` retornados iguais aos enviados.
- **Evidência:** JSON da movimentação.

## Limitações e pendências

- O CT19 foi executado forçando um estouro de `DECIMAL(15,3)` no `saldo_atual`; a falha ocorreu no INSERT da movimentação e o rollback foi confirmado pela consulta de saldo e histórico. Um teste automatizado dedicado a rollback ainda não existe.
- O ambiente de execução usou H2 em memória e a porta 18080 para não conflitar com outros processos; o contrato permanece na porta 8080.
- Os testes acima foram feitos por script HTTP contra a API real. A collection Postman cobre as 26 operações positivas e uma pasta **Testes Negativos** com casos 400/401/404/405/409/415; ela foi executada com Newman contra a API real e passou em **46 requisições / 46 asserções, 0 falhas**. Cada requisição tem `pm.test` verificando o status esperado, e o login salva o token em variável de coleção.
- Nenhuma credencial real foi usada; a chave JWT da execução veio da variável `APP_JWT_SECRET`.
