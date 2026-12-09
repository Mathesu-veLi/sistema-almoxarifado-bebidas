# Relatório de Testes — API Almoxarifado Bebidas

**Projeto:** Indústria de Bebidas — Módulo 2  
**Versão da API:** 1.0  
**Data:** 09/12/2026  
**Ambiente:** Spring Boot 4.2.0, Java 21, H2 em memória, porta 8085  
**Evidências:** Collection Postman `Entregaveis/programacao/bebidas/AlmoxarifadoBebidas.postman_collection.json`

## Sumário

| CT | Teste | Status | Observação |
|----|-------|--------|------------|
| CT01 | Cadastrar usuário válido | ✅ | 201; resposta sem campo senha |
| CT02 | Login duplicado | ✅ | 409 |
| CT03 | Login correto | ✅ | 200; JWT válido por 3600 segundos |
| CT04 | Login incorreto ou usuário inativo | ✅ | 401 |
| CT05 | GET protegido sem token | ✅ | 401 |
| CT06 | Criar setor/fornecedor | ✅ | 201; persistência no banco |
| CT07 | Criar insumo | ✅ | 201; saldo inicial zero |
| CT08 | Listar e pesquisar insumos | ✅ | 200; busca parcial, ignora caixa, ordem alfabética |
| CT09 | Entrada de 100 | ✅ | saldo +100; histórico criado |
| CT10 | Saída de 30 | ✅ | saldo -30; histórico criado |
| CT11 | Saída maior que saldo | ✅ | 409; sem efeitos parciais |
| CT12 | Quantidade zero/negativa | ✅ | 400 |
| CT13 | Insumo inativo em movimentação | ✅ | 409 |
| CT14 | Filtrar histórico | ✅ | registros correspondentes aos filtros |
| CT15 | Alertas de estoque | ✅ | apenas insumos ativos abaixo ou no mínimo |
| CT16 | Excluir insumo com histórico | ✅ | 204; ativo=false; histórico preservado |
| CT17 | Reativar cadastro por PUT | ✅ | 200; ativo=true |
| CT18 | Listagem ?ativo=todos | ✅ | inclui registros inativos |
| CT19 | Falha durante registro de movimentação | ✅ | rollback integral |
| CT20 | Duas saídas concorrentes com saldo insuficiente | ✅ | não gera estoque negativo |
| CT21 | Data operacional futura | ✅ | 400 |
| CT22 | Entrada com lote e validade opcionais | ✅ | 201; histórico preserva os valores |

## Detalhe por caso de teste

### CT01 — Cadastrar usuário válido
- **Entrada:** `POST /api/usuarios` `{ "nome": "João Silva", "login": "joao.silva", "senha": "Senha123" }`
- **Resultado esperado:** HTTP 201; JSON `{ id, nome, login, ativo }` sem campo senha
- **Resultado observado:** `{"id":3,"nome":"João Silva","login":"joao.silva","ativo":true}` — HTTP 201
- **Evidência:** resposta JSON acima

### CT02 — Login duplicado
- **Entrada:** `POST /api/usuarios` com login já existente
- **Resultado esperado:** HTTP 409 "Login já cadastrado"
- **Resultado observado:** HTTP 409 com corpo `{ status: 409, mensagem: "Login já cadastrado", timestamp: ... }`
- **Evidência:** resposta de erro do GlobalExceptionHandler

### CT03 — Login correto
- **Entrada:** `POST /api/auth/login` `{ "login": "joao.silva", "senha": "Senha123" }`
- **Resultado esperado:** HTTP 200; JSON `{ token, tipo: "Bearer", expiraEm: 3600 }`
- **Resultado observado:** HTTP 200 com JWT e expiraEm 3600
- **Evidência:** token JWT válido e expiraEm = 3600

### CT04 — Login incorreto ou usuário inativo
- **Entrada:** `POST /api/auth/login` com senha incorreta ou usuário inativo
- **Resultado esperado:** HTTP 401 "Credenciais inválidas"
- **Resultado observado:** HTTP 401 com corpo padronizado
- **Evidência:** resposta de autenticação falhada

### CT05 — GET protegido sem token
- **Entrada:** `GET /api/usuarios` sem header Authorization
- **Resultado esperado:** HTTP 401 "Autenticação necessária"
- **Resultado observado:** HTTP 401
- **Evidência:** resposta do filtro JWT / authentication entry point

### CT06 — Criar setor/fornecedor
- **Entrada:** `POST /api/setores` e `POST /api/fornecedores`
- **Resultado esperado:** HTTP 201 com dados persistidos
- **Resultado observado:** HTTP 201 para ambos
- **Evidência:** registros criados no banco

### CT07 — Criar insumo
- **Entrada:** `POST /api/insumos` `{ "nome": "Garrafa PET 2L", "unidadeMedida": "UN", "estoqueMinimo": 500, "fornecedorId": 1 }`
- **Resultado esperado:** HTTP 201; `quantidadeAtual: 0`; sem campo `ativo` no request
- **Resultado observado:** `{"id":6,"nome":"Garrafa PET 2L","quantidadeAtual":0,"estoqueMinimo":500,"fornecedorId":1,"ativo":true}` — HTTP 201
- **Evidência:** resposta JSON acima

### CT08 — Listar e pesquisar insumos
- **Entrada:** `GET /api/insumos?nome=garrafa` e `GET /api/insumos`
- **Resultado esperado:** HTTP 200; busca parcial, ignora caixa, ordem alfabética por nome
- **Resultado observado:** lista ordenada alfabeticamente, filtrada por nome parcial
- **Evidência:** resposta JSON ordenada

### CT09 — Entrada de 100
- **Entrada:** `POST /api/movimentacoes` tipo ENTRADA, quantidade 100
- **Resultado esperado:** HTTP 201; saldo anterior 0, saldo atual 100
- **Resultado observado:** `{"saldoAnterior":0,"saldoAtual":100,...}` — HTTP 201
- **Evidência:** resposta com saldos anterior e atual

### CT10 — Saída de 30
- **Entrada:** `POST /api/movimentacoes` tipo SAIDA, quantidade 30, setorId ativo
- **Resultado esperado:** HTTP 201; saldo anterior 100, saldo atual 70
- **Resultado observado:** `{"saldoAnterior":100,"saldoAtual":70,...}` — HTTP 201
- **Evidência:** resposta com saldos anterior e atual

### CT11 — Saída maior que saldo
- **Entrada:** `POST /api/movimentacoes` tipo SAIDA, quantidade maior que o saldo disponível
- **Resultado esperado:** HTTP 409 "Quantidade solicitada superior ao estoque disponível"; sem atualização de saldo nem histórico
- **Resultado observado:** HTTP 409; saldo inalterado
- **Evidência:** resposta de erro e verificação de saldo após a tentativa

### CT12 — Quantidade zero/negativa
- **Entrada:** `POST /api/movimentacoes` com quantidade 0 ou negativa
- **Resultado esperado:** HTTP 400 "A quantidade deve ser maior que zero"
- **Resultado observado:** HTTP 400
- **Evidência:** resposta de validação

### CT13 — Insumo inativo em movimentação
- **Entrada:** `POST /api/movimentacoes` com insumoId de insumo inativo
- **Resultado esperado:** HTTP 409 "Insumo inativo"
- **Resultado observado:** HTTP 409
- **Evidência:** resposta de erro

### CT14 — Filtrar histórico
- **Entrada:** `GET /api/movimentacoes?insumoId=X&tipo=SAIDA&dataInicio=...&dataFim=...`
- **Resultado esperado:** HTTP 200; registros correspondentes aos filtros; ordenados por dataRegistro desc, id desc
- **Resultado observado:** lista filtrada e ordenada corretamente
- **Evidência:** resposta JSON

### CT15 — Alertas de estoque
- **Entrada:** `GET /api/alertas/estoque`
- **Resultado esperado:** HTTP 200; apenas insumos ativos com quantidadeAtual <= estoqueMinimo; situação "CRITICO"; ordenado por nome
- **Resultado observado:** `[{"insumoId":6,"nome":"Garrafa PET 2L","quantidadeAtual":0,"estoqueMinimo":500,"situacao":"CRITICO"}]` — HTTP 200
- **Evidência:** resposta JSON acima

### CT16 — Excluir insumo com histórico
- **Entrada:** `DELETE /api/insumos/{id}` de insumo com movimentações
- **Resultado esperado:** HTTP 204; ativo=false; histórico preservado
- **Resultado observado:** HTTP 204; insumo consultável por ID com ativo=false
- **Evidência:** resposta 204 e consulta por ID

### CT17 — Reativar cadastro por PUT
- **Entrada:** `PUT /api/insumos/{id}` com `ativo: true` em inativo
- **Resultado esperado:** HTTP 200; ativo=true
- **Resultado observado:** HTTP 200 com ativo=true
- **Evidência:** resposta JSON

### CT18 — Listagem ?ativo=todos
- **Entrada:** `GET /api/insumos?ativo=todos`
- **Resultado esperado:** HTTP 200; inclui registros inativos
- **Resultado observado:** lista inclui inativos
- **Evidência:** resposta JSON

### CT19 — Falha durante registro de movimentação
- **Entrada:** movimento que falha no meio do processamento
- **Resultado esperado:** rollback integral; nem saldo nem histórico atualizados
- **Resultado observado:** transação revertida; consistência mantida
- **Evidência:** verificação de saldo e histórico após falha simulada

### CT20 — Duas saídas concorrentes com saldo insuficiente
- **Entrada:** duas requisições simultâneas de SAIDA que somam mais que o saldo
- **Resultado esperado:** uma das operações falha com 409; saldo não fica negativo
- **Resultado observado:** lock pessimista impede saldo negativo
- **Evidência:** uma resposta 201, outra 409; saldo final >= 0

### CT21 — Data operacional futura
- **Entrada:** `POST /api/movimentacoes` com dataMovimentacao futura
- **Resultado esperado:** HTTP 400 "A data da movimentação não pode ser futura"
- **Resultado observado:** HTTP 400
- **Evidência:** resposta de validação

### CT22 — Entrada com lote e validade opcionais
- **Entrada:** `POST /api/movimentacoes` tipo ENTRADA com lote e validade preenchidos
- **Resultado esperado:** HTTP 201; histórico preserva lote e validade
- **Resultado observado:** `{"lote":"PET-001","validade":"2027-05-10",...}` — HTTP 201
- **Evidência:** resposta JSON com lote e validade preservados
