# Documento de casos de uso — descrição textual das elipses

**Projeto:** Sistema de Almoxarifado e Controle de Estoque — Indústria de Bebidas (API REST)  
**Entrega:** 5 — descrição textual de cada elipse do diagrama de casos de uso (entrega 4)  
**Diagrama de origem:** `Entregaveis/Modelagem/diagrama-casos-de-uso.png`  
**Fontes de verdade:** `Diversos/Contrato_Tecnico_API_Industria_Bebidas.docx`, `Diversos/Enunciado_Projeto_Integrador_Industria_Bebidas.docx`, `Entregaveis/Modelagem/requisitos-funcionais.md` e `Entregaveis/Modelagem/regras-de-negocio.md`  
**Data:** 08/12/2026

---

## 1. Atores

| Ator | Descrição | Casos de uso |
|---|---|---|
| **Visitante** | Pessoa ainda não autenticada. Pode cadastrar um usuário e efetuar login. | `Autenticar (login)`, `Cadastrar usuário` (incluído em `Gerenciar usuários`) |
| **Usuário autenticado** | Usuário ativo identificado por um JWT válido. Todos os usuários autenticados têm as mesmas permissões (RN-15). | Demais casos de uso do diagrama |

O diagrama representa o ator **Usuário autenticado**. O **Visitante** é o ator das duas operações públicas previstas no contrato (RF-01 e RF-02) e é quem aciona o caso `Autenticar (login)` para passar à condição de usuário autenticado.

---

## 2. Convenções deste documento

- Cada seção de caso de uso usa **exatamente o nome da elipse** apresentado no diagrama.
- Os casos de uso de agrupamento (`Gerenciar usuários`, `Gerenciar setores`, `Gerenciar fornecedores` e `Gerenciar insumos`) são detalhados por **casos de uso incluídos**, um para cada operação do contrato. Isso permite descrever as 26 operações sem criar elipses que não existam no diagrama.
- **FA** = fluxo alternativo (caminho válido que não é o principal).  
  **EX** = exceção (erro ou violação de regra).
- Todo FA e toda EX indicam se **retornam ao fluxo principal** (com o número do passo) ou se **encerram o caso de uso**.
- Os códigos de status seguem o Contrato Técnico: `200`, `201`, `204`, `400`, `401`, `404`, `409` e `500`.
- O corpo de erro, quando houver, segue o formato `{ "status", "mensagem", "timestamp" }`.
- Rotas protegidas exigem `Authorization: Bearer <JWT>`. Sem token válido, a resposta é `401` com a mensagem `Autenticação necessária`.
- Salvo indicação contrária, uma falha inesperada retorna `500` com a mensagem `Erro interno do servidor`, sem stack trace.

### 2.1 Relações entre as elipses

| Relação | Casos de uso |
|---|---|
| `<<include>>` | `Gerenciar usuários` inclui cadastrar, listar, consultar por ID, atualizar/reativar e inativar usuário. |
| `<<include>>` | `Gerenciar setores` inclui criar, listar, consultar por ID, atualizar/reativar e excluir/inativar setor. |
| `<<include>>` | `Gerenciar fornecedores` inclui criar, listar, consultar por ID, atualizar/reativar e excluir/inativar fornecedor. |
| `<<include>>` | `Gerenciar insumos` inclui criar, listar/pesquisar, consultar por ID, atualizar sem alterar saldo e excluir/inativar insumo. |
| `<<include>>` | `Consultar o histórico de movimentações` inclui consultar movimentação por ID. |
| `<<extend>>` | `Aplicar filtros no histórico` estende `Consultar o histórico de movimentações`. |
| `<<extend>>` | `Registrar entrada (lote/validade)` estende `Registrar movimentação`. |
| `<<extend>>` | `Registrar saída (setor)` estende `Registrar movimentação`. |

---

## 3. Visão geral e rastreabilidade

### 3.1 Elipses do diagrama

| Elipse no diagrama | UC | Tipo | RF | Endpoint(s) | Sucesso | Erros previstos | RNs |
|---|---|---|---|---|---|---|---|
| `Autenticar (login)` | UC-01 | Principal | RF 02 | `POST /api/auth/login` | 200 | 400, 401 | RN-14, RN-15 |
| `Consultar os dados do próprio perfil` | UC-02 | Principal | RF 03 | `GET /api/usuarios/me` | 200 | 401 | RN-14, RN-15 |
| `Gerenciar usuários` | UC-03 | Principal | RF 01, 04, 05, 06, 07 | `/api/usuarios` e `/api/usuarios/{id}` | 200, 201, 204 | 400, 401, 404, 409 | RN-08 a RN-10, RN-14, RN-15 |
| `Gerenciar setores` | UC-04 | Principal | RF 08 a RF 12 | `/api/setores` e `/api/setores/{id}` | 200, 201, 204 | 400, 401, 404, 409 | RN-08 a RN-10, RN-14 |
| `Gerenciar fornecedores` | UC-05 | Principal | RF 13 a RF 17 | `/api/fornecedores` e `/api/fornecedores/{id}` | 200, 201, 204 | 400, 401, 404, 409 | RN-08, RN-10, RN-11, RN-14 |
| `Gerenciar insumos` | UC-06 | Principal | RF 18 a RF 22 | `/api/insumos` e `/api/insumos/{id}` | 200, 201, 204 | 400, 401, 404, 409 | RN-01, RN-08 a RN-11, RN-14, RN-16 |
| `Consultar alertas de estoque` | UC-07 | Principal | RF 26 | `GET /api/alertas/estoque` | 200 | 401 | RN-12, RN-14 |
| `Consultar o histórico de movimentações` | UC-08 | Principal | RF 24, RF 25 | `GET /api/movimentacoes` e `GET /api/movimentacoes/{id}` | 200 | 400, 401, 404 | RN-07, RN-13, RN-14 |
| `Registrar movimentação` | UC-09 | Principal (base dos extends) | RF 23 | `POST /api/movimentacoes` | 201 | 400, 401, 404, 409 | RN-01 a RN-07, RN-13, RN-14 |
| `Registrar entrada (lote/validade)` | UC-10 | `<<extend>>` de UC-09 | RF 23 | `POST /api/movimentacoes` | 201 | 400, 401, 404, 409 | RN-01, RN-02, RN-05, RN-06, RN-13 |
| `Registrar saída (setor)` | UC-11 | `<<extend>>` de UC-09 | RF 23 | `POST /api/movimentacoes` | 201 | 400, 401, 404, 409 | RN-02, RN-03, RN-05, RN-06 |
| `Aplicar filtros no histórico` | UC-12 | `<<extend>>` de UC-08 | RF 24 | `GET /api/movimentacoes` | 200 | 400, 401 | RN-07, RN-13, RN-14 |

### 3.2 Matriz RF → UC → endpoint

| RF | Operação | UC | Endpoint | Sucesso | Erros | RNs | CTs |
|---|---|---|---|---|---|---|---|
| RF 01 | Cadastrar usuário | UC-03.1 | `POST /api/usuarios` | 201 | 400, 409 | RN-14, RN-15 | CT01, CT02 |
| RF 02 | Autenticar usuário | UC-01 | `POST /api/auth/login` | 200 | 400, 401 | RN-14, RN-15 | CT03, CT04 |
| RF 03 | Consultar o próprio perfil | UC-02 | `GET /api/usuarios/me` | 200 | 401 | RN-14, RN-15 | CT05 |
| RF 04 | Listar usuários | UC-03.2 | `GET /api/usuarios` | 200 | 400, 401 | RN-09, RN-14, RN-15 | CT18, CT05 |
| RF 05 | Consultar usuário por ID | UC-03.3 | `GET /api/usuarios/{id}` | 200 | 401, 404 | RN-09, RN-14, RN-15 | CT05 |
| RF 06 | Atualizar e reativar usuário | UC-03.4 | `PUT /api/usuarios/{id}` | 200 | 400, 401, 404, 409 | RN-10, RN-14, RN-15 | CT17, CT05 |
| RF 07 | Inativar usuário | UC-03.5 | `DELETE /api/usuarios/{id}` | 204 | 401, 404 | RN-08, RN-09, RN-14 | CT05 |
| RF 08 | Criar setor | UC-04.1 | `POST /api/setores` | 201 | 400, 401, 409 | RN-14 | CT06, CT05 |
| RF 09 | Listar setores | UC-04.2 | `GET /api/setores` | 200 | 400, 401 | RN-09, RN-14 | CT18, CT05 |
| RF 10 | Consultar setor por ID | UC-04.3 | `GET /api/setores/{id}` | 200 | 401, 404 | RN-09, RN-14 | CT05 |
| RF 11 | Atualizar e reativar setor | UC-04.4 | `PUT /api/setores/{id}` | 200 | 400, 401, 404, 409 | RN-08, RN-10, RN-14 | CT17, CT05 |
| RF 12 | Excluir ou inativar setor | UC-04.5 | `DELETE /api/setores/{id}` | 204 | 401, 404 | RN-08, RN-14 | CT05 |
| RF 13 | Criar fornecedor | UC-05.1 | `POST /api/fornecedores` | 201 | 400, 401, 409 | RN-14 | CT06, CT05 |
| RF 14 | Listar fornecedores | UC-05.2 | `GET /api/fornecedores` | 200 | 400, 401 | RN-09, RN-14 | CT18, CT05 |
| RF 15 | Consultar fornecedor por ID | UC-05.3 | `GET /api/fornecedores/{id}` | 200 | 401, 404 | RN-09, RN-14 | CT05 |
| RF 16 | Atualizar e reativar fornecedor | UC-05.4 | `PUT /api/fornecedores/{id}` | 200 | 400, 401, 404, 409 | RN-10, RN-11, RN-14 | CT17, CT05 |
| RF 17 | Excluir ou inativar fornecedor | UC-05.5 | `DELETE /api/fornecedores/{id}` | 204 | 401, 404 | RN-08, RN-11, RN-14 | CT05 |
| RF 18 | Criar insumo | UC-06.1 | `POST /api/insumos` | 201 | 400, 401, 404, 409 | RN-01, RN-11, RN-14 | CT07, CT05 |
| RF 19 | Listar e pesquisar insumos | UC-06.2 | `GET /api/insumos` | 200 | 400, 401 | RN-09, RN-14, RN-16 | CT08, CT18, CT05 |
| RF 20 | Consultar insumo por ID | UC-06.3 | `GET /api/insumos/{id}` | 200 | 401, 404 | RN-09, RN-14 | CT05 |
| RF 21 | Atualizar insumo sem alterar saldo | UC-06.4 | `PUT /api/insumos/{id}` | 200 | 400, 401, 404, 409 | RN-01, RN-10, RN-11, RN-14 | CT17, CT05 |
| RF 22 | Excluir ou inativar insumo | UC-06.5 | `DELETE /api/insumos/{id}` | 204 | 401, 404 | RN-08, RN-14 | CT16, CT05 |
| RF 23 | Registrar entrada ou saída | UC-09, UC-10, UC-11 | `POST /api/movimentacoes` | 201 | 400, 401, 404, 409 | RN-01 a RN-07, RN-13, RN-14 | CT09 a CT13, CT19 a CT22, CT05 |
| RF 24 | Consultar histórico com filtros | UC-08, UC-12 | `GET /api/movimentacoes` | 200 | 400, 401 | RN-07, RN-13, RN-14 | CT14, CT05 |
| RF 25 | Consultar movimentação por ID | UC-08.1 | `GET /api/movimentacoes/{id}` | 200 | 401, 404 | RN-07, RN-14 | CT05 |
| RF 26 | Consultar alertas de estoque | UC-07 | `GET /api/alertas/estoque` | 200 | 401 | RN-12, RN-14 | CT15, CT05 |

---

## 4. Descrições dos casos de uso

### UC-01 — Autenticar (login)

| Campo | Descrição |
|---|---|
| **Objetivo** | Validar as credenciais do visitante, gerar um JWT e devolver o token com o tempo de expiração. |
| **Ator principal** | Visitante (usuário não autenticado). |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | O usuário deve estar previamente cadastrado e ativo. |
| **Pós-condições** | Um JWT válido por 3600 segundos é emitido; nenhuma sessão é criada no servidor (API sem estado). |
| **Endpoint** | `POST /api/auth/login` |
| **RF / RN** | RF 02; RN-14, RN-15. |
| **Status HTTP** | Sucesso: 200. Erros: 400, 401, 500. |

**Fluxo principal**

1. O visitante envia `POST /api/auth/login` com o corpo `{ "login": "...", "senha": "..." }`.
2. O sistema valida se `login` e `senha` estão preenchidos.
3. O sistema busca o usuário pelo login informado.
4. O sistema compara a senha informada com o hash BCrypt armazenado.
5. O sistema verifica se o usuário está ativo.
6. O sistema gera um JWT que identifica o usuário, com validade de 3600 segundos.
7. O sistema retorna `200` com `{ "token": "...", "tipo": "Bearer", "expiraEm": 3600 }`, sem devolver senha nem hash.

**Fluxos alternativos**

- **FA01 — Usuário inativo:** no passo 5, o usuário existe mas está com `ativo=false`; o sistema retorna `401` com `Credenciais inválidas` e **encerra** o caso de uso.
- **FA02 — Senha incorreta:** no passo 4, a senha não corresponde ao hash; o sistema retorna `401` com `Credenciais inválidas` e **encerra** o caso de uso.
- **FA03 — Login inexistente:** no passo 3, não existe usuário com o login informado; o sistema retorna `401` com `Credenciais inválidas` e **encerra** o caso de uso.

**Exceções**

- **EX01 — Campo obrigatório ausente ou em branco:** no passo 2, o sistema retorna `400` com a mensagem do campo (`O campo login é obrigatório` ou `O campo senha é obrigatório`) e **encerra** o caso de uso.
- **EX02 — Corpo inválido:** o JSON está malformado ou com tipo incompatível; o sistema retorna `400` com `Corpo da requisição inválido ou campo com formato incorreto` e **encerra** o caso de uso.
- **EX03 — Falha inesperada:** o sistema retorna `500` com `Erro interno do servidor` e **encerra** o caso de uso.

---

### UC-02 — Consultar os dados do próprio perfil

| Campo | Descrição |
|---|---|
| **Objetivo** | Devolver os dados do usuário autenticado, identificado exclusivamente pelo JWT. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | O usuário deve estar autenticado com um JWT válido e ativo. |
| **Pós-condições** | Nenhum dado é alterado. |
| **Endpoint** | `GET /api/usuarios/me` |
| **RF / RN** | RF 03; RN-14, RN-15. |
| **Status HTTP** | Sucesso: 200. Erros: 401, 500. |

**Fluxo principal**

1. O usuário autenticado envia `GET /api/usuarios/me` com o cabeçalho `Authorization: Bearer <JWT>`.
2. O filtro JWT valida a assinatura, a expiração e a existência do usuário.
3. O sistema extrai o login do token, sem aceitar `id` enviado pelo cliente.
4. O sistema busca o usuário correspondente ao login do token.
5. O sistema retorna `200` com `{ "id", "nome", "login", "ativo" }`, sem senha nem hash.

**Fluxos alternativos**

- **FA01 — Usuário inativado após a emissão do token:** no passo 2, o sistema identifica que o usuário está inativo; retorna `401` com `Autenticação necessária` e **encerra** o caso de uso.

**Exceções**

- **EX01 — Token ausente:** o cabeçalho `Authorization` não foi enviado; o sistema retorna `401` com `Autenticação necessária` e **encerra** o caso de uso.
- **EX02 — Token inválido ou expirado:** o sistema retorna `401` com `Autenticação necessária` e **encerra** o caso de uso.
- **EX03 — Falha inesperada:** o sistema retorna `500` com `Erro interno do servidor` e **encerra** o caso de uso.

---

### UC-03 — Gerenciar usuários

| Campo | Descrição |
|---|---|
| **Objetivo** | Permitir o cadastro, a consulta, a atualização, a reativação e a inativação de usuários. |
| **Ator principal** | Usuário autenticado (a operação de cadastro tem o Visitante como ator principal). |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Para as operações protegidas: usuário autenticado com JWT válido. Para o cadastro: nenhuma. |
| **Pós-condições** | O cadastro é criado, consultado, atualizado ou inativado conforme a operação escolhida, sem exposição de senha. |
| **Endpoints** | `POST /api/usuarios`, `GET /api/usuarios`, `GET /api/usuarios/{id}`, `PUT /api/usuarios/{id}`, `DELETE /api/usuarios/{id}`. |
| **RF / RN** | RF 01, RF 04, RF 05, RF 06, RF 07; RN-08 a RN-10, RN-14, RN-15. |
| **Status HTTP** | Sucesso: 200, 201, 204. Erros: 400, 401, 404, 409, 500. |

**Fluxo principal (visão de agrupamento)**

1. O usuário autenticado envia uma requisição a um dos endpoints de `/api/usuarios` com `Authorization: Bearer <JWT>`.
2. O filtro JWT valida o token e identifica o usuário autenticado.
3. O sistema identifica a operação pelo método HTTP e pela URL.
4. O sistema executa o caso incluído correspondente: UC-03.1 (cadastro), UC-03.2 (listagem), UC-03.3 (consulta por ID), UC-03.4 (atualização/reativação) ou UC-03.5 (inativação).
5. O sistema devolve o status e o corpo definidos no caso incluído.

**Fluxos alternativos**

- **FA01 — Cadastro público:** a requisição é `POST /api/usuarios` e não envia token; o sistema executa UC-03.1 com o Visitante como ator e **retorna ao passo 5**.
- **FA02 — Reativação:** a requisição é `PUT /api/usuarios/{id}` com `ativo=true`; o sistema executa UC-03.4 e reativa o usuário, **retornando ao passo 5**.

**Exceções**

- **EX01 — Token ausente, inválido ou expirado em rota protegida:** o sistema retorna `401` com `Autenticação necessária` e **encerra** o caso de uso.
- **EX02 — Rota ou método não previsto:** o sistema responde com o erro padrão do framework (405) e **encerra** o caso de uso.
- **EX03 — Falha inesperada:** o sistema retorna `500` com `Erro interno do servidor` e **encerra** o caso de uso.

#### UC-03.1 — Cadastrar usuário

| Campo | Descrição |
|---|---|
| **Objetivo** | Criar um novo usuário com senha protegida por hash BCrypt. |
| **Ator principal** | Visitante. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | O login informado não pode estar cadastrado. |
| **Pós-condições** | Usuário criado com `ativo=true`; senha armazenada como hash; resposta sem senha nem hash. |
| **Endpoint** | `POST /api/usuarios` |
| **RF / RN** | RF 01; RN-14, RN-15. |
| **Status HTTP** | Sucesso: 201. Erros: 400, 409, 500. |

**Fluxo principal**

1. O visitante envia `POST /api/usuarios` com `{ "nome", "login", "senha" }`.
2. O sistema valida se `nome`, `login` e `senha` estão preenchidos.
3. O sistema valida se a senha tem no mínimo 8 caracteres.
4. O sistema verifica se o login já está cadastrado.
5. O sistema gera o hash BCrypt da senha e cria o usuário com `ativo=true`.
6. O sistema salva o usuário.
7. O sistema retorna `201` com `{ "id", "nome", "login", "ativo": true }`, sem senha nem hash.

**Fluxos alternativos**

- Nenhum.

**Exceções**

- **EX01 — Campo obrigatório ausente ou em branco:** no passo 2, o sistema retorna `400` com `O campo nome é obrigatório`, `O campo login é obrigatório` ou `O campo senha é obrigatório` e **encerra** o caso de uso.
- **EX02 — Senha curta:** no passo 3, a senha tem menos de 8 caracteres; o sistema retorna `400` com `A senha deve ter no mínimo 8 caracteres` e **encerra** o caso de uso.
- **EX03 — Login duplicado:** no passo 4, o login já existe; o sistema retorna `409` com `Login já cadastrado` e **encerra** o caso de uso.
- **EX04 — Corpo inválido:** o JSON está malformado ou com tipo incompatível; o sistema retorna `400` e **encerra** o caso de uso.
- **EX05 — Falha inesperada:** o sistema retorna `500` com `Erro interno do servidor` e **encerra** o caso de uso.

#### UC-03.2 — Listar usuários

| Campo | Descrição |
|---|---|
| **Objetivo** | Listar os usuários conforme o filtro de situação ativa. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado com JWT válido. |
| **Pós-condições** | Nenhum dado é alterado. |
| **Endpoint** | `GET /api/usuarios` |
| **RF / RN** | RF 04; RN-09, RN-14, RN-15. |
| **Status HTTP** | Sucesso: 200. Erros: 400, 401, 500. |

**Fluxo principal**

1. O usuário autenticado envia `GET /api/usuarios` com o JWT, sem parâmetro `ativo`.
2. O sistema valida o token.
3. O sistema aplica o filtro padrão: somente usuários ativos.
4. O sistema ordena o resultado por `id` crescente.
5. O sistema retorna `200` com um array de `{ "id", "nome", "login", "ativo" }`, sem senha nem hash; se não houver usuários, retorna `[]`.

**Fluxos alternativos**

- **FA01 — `?ativo=false`:** no passo 1, o usuário envia `ativo=false`; o sistema retorna somente os inativos e **retorna ao passo 4**.
- **FA02 — `?ativo=true`:** no passo 1, o usuário envia `ativo=true`; o sistema retorna somente os ativos e **retorna ao passo 4**.
- **FA03 — `?ativo=todos`:** no passo 1, o usuário envia `ativo=todos`; o sistema retorna ativos e inativos e **retorna ao passo 4**.

**Exceções**

- **EX01 — Valor inválido de `ativo`:** no passo 2, o valor é diferente de `true`, `false` ou `todos`; o sistema retorna `400` com `Parâmetro ativo deve ser true, false ou todos` e **encerra** o caso de uso.
- **EX02 — Token ausente, inválido ou expirado:** o sistema retorna `401` com `Autenticação necessária` e **encerra** o caso de uso.
- **EX03 — Falha inesperada:** o sistema retorna `500` com `Erro interno do servidor` e **encerra** o caso de uso.

#### UC-03.3 — Consultar usuário por ID

| Campo | Descrição |
|---|---|
| **Objetivo** | Retornar os dados de um usuário específico, inclusive inativo. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado com JWT válido; `id` informado na URL. |
| **Pós-condições** | Nenhum dado é alterado. |
| **Endpoint** | `GET /api/usuarios/{id}` |
| **RF / RN** | RF 05; RN-09, RN-14, RN-15. |
| **Status HTTP** | Sucesso: 200. Erros: 401, 404, 500. |

**Fluxo principal**

1. O usuário autenticado envia `GET /api/usuarios/{id}` com o JWT.
2. O sistema valida o token.
3. O sistema busca o usuário pelo `id`.
4. O sistema retorna `200` com `{ "id", "nome", "login", "ativo" }`, sem senha nem hash.

**Fluxos alternativos**

- **FA01 — Usuário inativo:** no passo 3, o registro existe com `ativo=false`; o sistema retorna `200` com `ativo=false` e **encerra** o caso de uso.

**Exceções**

- **EX01 — ID inexistente:** no passo 3, não há usuário com o `id`; o sistema retorna `404` com `Usuário não encontrado` e **encerra** o caso de uso.
- **EX02 — Token ausente, inválido ou expirado:** o sistema retorna `401` com `Autenticação necessária` e **encerra** o caso de uso.
- **EX03 — `id` com formato inválido:** o sistema retorna `400` com `Parâmetro inválido: id` e **encerra** o caso de uso.
- **EX04 — Falha inesperada:** o sistema retorna `500` com `Erro interno do servidor` e **encerra** o caso de uso.

#### UC-03.4 — Atualizar e reativar usuário

| Campo | Descrição |
|---|---|
| **Objetivo** | Atualizar nome, login e situação ativa do usuário, permitindo reativação. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado com JWT válido; usuário-alvo existente. |
| **Pós-condições** | Dados atualizados; a senha permanece inalterada; `ativo=true` reativa o usuário. |
| **Endpoint** | `PUT /api/usuarios/{id}` |
| **RF / RN** | RF 06; RN-10, RN-14, RN-15. |
| **Status HTTP** | Sucesso: 200. Erros: 400, 401, 404, 409, 500. |

**Fluxo principal**

1. O usuário autenticado envia `PUT /api/usuarios/{id}` com `{ "nome", "login", "ativo" }`.
2. O sistema valida o token.
3. O sistema busca o usuário pelo `id`.
4. O sistema valida os campos obrigatórios, inclusive `ativo`.
5. O sistema verifica se o novo login já pertence a outro usuário.
6. O sistema atualiza nome, login e situação ativa, sem alterar a senha.
7. O sistema salva e retorna `200` com os dados atualizados, sem senha nem hash.

**Fluxos alternativos**

- **FA01 — Reativação:** no passo 6, o corpo envia `ativo=true` para um usuário inativo; o sistema atualiza `ativo` para `true` e **retorna ao passo 7**.

**Exceções**

- **EX01 — Campo obrigatório ausente:** no passo 4, `nome`, `login` ou `ativo` está ausente/em branco; o sistema retorna `400` com a mensagem do campo e **encerra** o caso de uso.
- **EX02 — ID inexistente:** no passo 3, não há usuário com o `id`; o sistema retorna `404` com `Usuário não encontrado` e **encerra** o caso de uso.
- **EX03 — Login duplicado:** no passo 5, o login já pertence a outro usuário; o sistema retorna `409` com `Login já cadastrado` e **encerra** o caso de uso.
- **EX04 — Token ausente, inválido ou expirado:** o sistema retorna `401` com `Autenticação necessária` e **encerra** o caso de uso.
- **EX05 — Falha inesperada:** o sistema retorna `500` com `Erro interno do servidor` e **encerra** o caso de uso.

#### UC-03.5 — Inativar usuário

| Campo | Descrição |
|---|---|
| **Objetivo** | Inativar logicamente o usuário, preservando o registro e o histórico. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado com JWT válido; usuário-alvo existente. |
| **Pós-condições** | Usuário com `ativo=false`; registro mantido no banco e consultável por ID. |
| **Endpoint** | `DELETE /api/usuarios/{id}` |
| **RF / RN** | RF 07; RN-08, RN-09, RN-14. |
| **Status HTTP** | Sucesso: 204. Erros: 401, 404, 500. |

**Fluxo principal**

1. O usuário autenticado envia `DELETE /api/usuarios/{id}` com o JWT.
2. O sistema valida o token.
3. O sistema busca o usuário pelo `id`.
4. O sistema altera `ativo` para `false`, sem excluir o registro.
5. O sistema salva a alteração e retorna `204` sem corpo.

**Fluxos alternativos**

- **FA01 — Usuário já inativo:** no passo 4, o registro já está com `ativo=false`; o sistema mantém o estado e **retorna ao passo 5**.

**Exceções**

- **EX01 — ID inexistente:** no passo 3, não há usuário com o `id`; o sistema retorna `404` com `Usuário não encontrado` e **encerra** o caso de uso.
- **EX02 — Token ausente, inválido ou expirado:** o sistema retorna `401` com `Autenticação necessária` e **encerra** o caso de uso.
- **EX03 — Falha inesperada:** o sistema retorna `500` com `Erro interno do servidor` e **encerra** o caso de uso.

---

### UC-04 — Gerenciar setores

| Campo | Descrição |
|---|---|
| **Objetivo** | Permitir a criação, a consulta, a atualização, a reativação e a exclusão/inativação de setores solicitantes. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado com JWT válido. |
| **Pós-condições** | O setor é criado, consultado, atualizado ou excluído/inativado conforme a operação escolhida. |
| **Endpoints** | `POST /api/setores`, `GET /api/setores`, `GET /api/setores/{id}`, `PUT /api/setores/{id}`, `DELETE /api/setores/{id}`. |
| **RF / RN** | RF 08 a RF 12; RN-08 a RN-10, RN-14. |
| **Status HTTP** | Sucesso: 200, 201, 204. Erros: 400, 401, 404, 409, 500. |

**Fluxo principal (visão de agrupamento)**

1. O usuário autenticado envia uma requisição a um dos endpoints de `/api/setores` com o JWT.
2. O sistema valida o token.
3. O sistema identifica a operação pelo método HTTP e pela URL.
4. O sistema executa o caso incluído correspondente: UC-04.1 (criação), UC-04.2 (listagem), UC-04.3 (consulta por ID), UC-04.4 (atualização/reativação) ou UC-04.5 (exclusão/inativação).
5. O sistema devolve o status e o corpo definidos no caso incluído.

**Fluxos alternativos**

- **FA01 — Reativação:** a requisição é `PUT /api/setores/{id}` com `ativo=true`; o sistema executa UC-04.4 e reativa o setor, **retornando ao passo 5**.

**Exceções**

- **EX01 — Token ausente, inválido ou expirado:** o sistema retorna `401` com `Autenticação necessária` e **encerra** o caso de uso.
- **EX02 — Rota ou método não previsto:** o sistema responde com o erro padrão do framework (405) e **encerra** o caso de uso.
- **EX03 — Falha inesperada:** o sistema retorna `500` com `Erro interno do servidor` e **encerra** o caso de uso.

#### UC-04.1 — Criar setor

| Campo | Descrição |
|---|---|
| **Objetivo** | Cadastrar um novo setor, com nome único entre os setores ativos. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado; nome ainda não usado por outro setor ativo. |
| **Pós-condições** | Setor criado com `ativo=true`. |
| **Endpoint** | `POST /api/setores` |
| **RF / RN** | RF 08; RN-14. |
| **Status HTTP** | Sucesso: 201. Erros: 400, 401, 409, 500. |

**Fluxo principal**

1. O usuário autenticado envia `POST /api/setores` com `{ "nome", "descricao" }`.
2. O sistema valida o token e o campo obrigatório `nome`.
3. O sistema verifica se já existe setor ativo com o mesmo nome.
4. O sistema cria o setor com `ativo=true`.
5. O sistema salva e retorna `201` com `{ "id", "nome", "descricao", "ativo": true }`.

**Fluxos alternativos**

- Nenhum.

**Exceções**

- **EX01 — Nome ausente ou em branco:** no passo 2, o sistema retorna `400` com `O campo nome é obrigatório` e **encerra** o caso de uso.
- **EX02 — Nome duplicado entre ativos:** no passo 3, o sistema retorna `409` com `Nome já cadastrado para um setor ativo` e **encerra** o caso de uso.
- **EX03 — Token ausente, inválido ou expirado:** o sistema retorna `401` com `Autenticação necessária` e **encerra** o caso de uso.
- **EX04 — Falha inesperada:** o sistema retorna `500` com `Erro interno do servidor` e **encerra** o caso de uso.

#### UC-04.2 — Listar setores

| Campo | Descrição |
|---|---|
| **Objetivo** | Listar setores conforme o filtro de situação ativa. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado com JWT válido. |
| **Pós-condições** | Nenhum dado é alterado. |
| **Endpoint** | `GET /api/setores` |
| **RF / RN** | RF 09; RN-09, RN-14. |
| **Status HTTP** | Sucesso: 200. Erros: 400, 401, 500. |

**Fluxo principal**

1. O usuário autenticado envia `GET /api/setores` com o JWT.
2. O sistema valida o token.
3. O sistema aplica o filtro padrão de ativos.
4. O sistema ordena por `id` crescente.
5. O sistema retorna `200` com um array de `{ "id", "nome", "descricao", "ativo" }` ou `[]` se vazio.

**Fluxos alternativos**

- **FA01 — `?ativo=false`:** retorna somente inativos; **retorna ao passo 4**.
- **FA02 — `?ativo=true`:** retorna somente ativos; **retorna ao passo 4**.
- **FA03 — `?ativo=todos`:** retorna ativos e inativos; **retorna ao passo 4**.

**Exceções**

- **EX01 — Valor inválido de `ativo`:** o sistema retorna `400` com `Parâmetro ativo deve ser true, false ou todos` e **encerra** o caso de uso.
- **EX02 — Token ausente, inválido ou expirado:** o sistema retorna `401` com `Autenticação necessária` e **encerra** o caso de uso.
- **EX03 — Falha inesperada:** o sistema retorna `500` com `Erro interno do servidor` e **encerra** o caso de uso.

#### UC-04.3 — Consultar setor por ID

| Campo | Descrição |
|---|---|
| **Objetivo** | Retornar um setor específico, inclusive inativo. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado; `id` informado na URL. |
| **Pós-condições** | Nenhum dado é alterado. |
| **Endpoint** | `GET /api/setores/{id}` |
| **RF / RN** | RF 10; RN-09, RN-14. |
| **Status HTTP** | Sucesso: 200. Erros: 401, 404, 500. |

**Fluxo principal**

1. O usuário autenticado envia `GET /api/setores/{id}` com o JWT.
2. O sistema valida o token.
3. O sistema busca o setor pelo `id`.
4. O sistema retorna `200` com `{ "id", "nome", "descricao", "ativo" }`.

**Fluxos alternativos**

- **FA01 — Setor inativo:** no passo 3, o registro existe com `ativo=false`; o sistema retorna `200` com `ativo=false` e **encerra** o caso de uso.

**Exceções**

- **EX01 — ID inexistente:** o sistema retorna `404` com `Setor não encontrado` e **encerra** o caso de uso.
- **EX02 — Token ausente, inválido ou expirado:** o sistema retorna `401` com `Autenticação necessária` e **encerra** o caso de uso.
- **EX03 — `id` com formato inválido:** o sistema retorna `400` com `Parâmetro inválido: id` e **encerra** o caso de uso.
- **EX04 — Falha inesperada:** o sistema retorna `500` com `Erro interno do servidor` e **encerra** o caso de uso.

#### UC-04.4 — Atualizar e reativar setor

| Campo | Descrição |
|---|---|
| **Objetivo** | Atualizar nome, descrição e situação ativa do setor, permitindo reativação. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado; setor existente. |
| **Pós-condições** | Dados atualizados; `ativo=true` reativa o setor; histórico preservado. |
| **Endpoint** | `PUT /api/setores/{id}` |
| **RF / RN** | RF 11; RN-08, RN-10, RN-14. |
| **Status HTTP** | Sucesso: 200. Erros: 400, 401, 404, 409, 500. |

**Fluxo principal**

1. O usuário autenticado envia `PUT /api/setores/{id}` com `{ "nome", "descricao", "ativo" }`.
2. O sistema valida o token.
3. O sistema busca o setor pelo `id`.
4. O sistema valida `nome` e `ativo` obrigatórios.
5. O sistema verifica se o novo nome já pertence a outro setor ativo.
6. O sistema atualiza os dados.
7. O sistema salva e retorna `200` com os dados atualizados.

**Fluxos alternativos**

- **FA01 — Reativação:** no passo 6, `ativo=true` para um setor inativo; o sistema reativa o setor e **retorna ao passo 7**.
- **FA02 — Inativação sem exclusão:** no passo 6, `ativo=false`; o setor é inativado e o histórico é preservado; **retorna ao passo 7**.

**Exceções**

- **EX01 — Campo obrigatório ausente:** no passo 4, `nome` ou `ativo` está ausente; o sistema retorna `400` e **encerra** o caso de uso.
- **EX02 — ID inexistente:** no passo 3, o sistema retorna `404` com `Setor não encontrado` e **encerra** o caso de uso.
- **EX03 — Nome duplicado entre ativos:** no passo 5, o sistema retorna `409` com `Nome já cadastrado para um setor ativo` e **encerra** o caso de uso.
- **EX04 — Token ausente, inválido ou expirado:** o sistema retorna `401` com `Autenticação necessária` e **encerra** o caso de uso.
- **EX05 — Falha inesperada:** o sistema retorna `500` com `Erro interno do servidor` e **encerra** o caso de uso.

#### UC-04.5 — Excluir ou inativar setor

| Campo | Descrição |
|---|---|
| **Objetivo** | Excluir definitivamente um setor sem vínculos ou inativá-lo quando houver movimentações. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado; setor existente. |
| **Pós-condições** | Setor excluído fisicamente (sem vínculos) ou com `ativo=false` (com vínculos), sempre preservando o histórico. |
| **Endpoint** | `DELETE /api/setores/{id}` |
| **RF / RN** | RF 12; RN-08, RN-14. |
| **Status HTTP** | Sucesso: 204. Erros: 401, 404, 500. |

**Fluxo principal**

1. O usuário autenticado envia `DELETE /api/setores/{id}` com o JWT.
2. O sistema valida o token.
3. O sistema busca o setor pelo `id`.
4. O sistema verifica se existem movimentações vinculadas ao setor.
5. O sistema exclui fisicamente o setor quando não há vínculos.
6. O sistema retorna `204` sem corpo.

**Fluxos alternativos**

- **FA01 — Setor com movimentações:** no passo 4, existe vínculo; o sistema altera `ativo` para `false` em vez de excluir e **retorna ao passo 6**.
- **FA02 — Setor já inativo sem vínculos:** o sistema exclui fisicamente e **retorna ao passo 6**.

**Exceções**

- **EX01 — ID inexistente:** no passo 3, o sistema retorna `404` com `Setor não encontrado` e **encerra** o caso de uso.
- **EX02 — Token ausente, inválido ou expirado:** o sistema retorna `401` com `Autenticação necessária` e **encerra** o caso de uso.
- **EX03 — Falha inesperada:** o sistema retorna `500` com `Erro interno do servidor` e **encerra** o caso de uso.

---

### UC-05 — Gerenciar fornecedores

| Campo | Descrição |
|---|---|
| **Objetivo** | Permitir a criação, a consulta, a atualização, a reativação e a exclusão/inativação de fornecedores principais dos insumos. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado com JWT válido. |
| **Pós-condições** | O fornecedor é criado, consultado, atualizado ou excluído/inativado conforme a operação escolhida. |
| **Endpoints** | `POST /api/fornecedores`, `GET /api/fornecedores`, `GET /api/fornecedores/{id}`, `PUT /api/fornecedores/{id}`, `DELETE /api/fornecedores/{id}`. |
| **RF / RN** | RF 13 a RF 17; RN-08, RN-10, RN-11, RN-14. |
| **Status HTTP** | Sucesso: 200, 201, 204. Erros: 400, 401, 404, 409, 500. |

**Fluxo principal (visão de agrupamento)**

1. O usuário autenticado envia uma requisição a um dos endpoints de `/api/fornecedores` com o JWT.
2. O sistema valida o token.
3. O sistema identifica a operação pelo método HTTP e pela URL.
4. O sistema executa o caso incluído correspondente: UC-05.1 (criação), UC-05.2 (listagem), UC-05.3 (consulta por ID), UC-05.4 (atualização/reativação) ou UC-05.5 (exclusão/inativação).
5. O sistema devolve o status e o corpo definidos no caso incluído.

**Fluxos alternativos**

- **FA01 — Reativação:** a requisição é `PUT /api/fornecedores/{id}` com `ativo=true`; o sistema executa UC-05.4 e reativa o fornecedor, **retornando ao passo 5**.

**Exceções**

- **EX01 — Token ausente, inválido ou expirado:** o sistema retorna `401` com `Autenticação necessária` e **encerra** o caso de uso.
- **EX02 — Rota ou método não previsto:** o sistema responde com o erro padrão do framework (405) e **encerra** o caso de uso.
- **EX03 — Falha inesperada:** o sistema retorna `500` com `Erro interno do servidor` e **encerra** o caso de uso.

#### UC-05.1 — Criar fornecedor

| Campo | Descrição |
|---|---|
| **Objetivo** | Cadastrar um novo fornecedor com CNPJ único. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado; CNPJ ainda não cadastrado. |
| **Pós-condições** | Fornecedor criado com `ativo=true`. |
| **Endpoint** | `POST /api/fornecedores` |
| **RF / RN** | RF 13; RN-14. |
| **Status HTTP** | Sucesso: 201. Erros: 400, 401, 409, 500. |

**Fluxo principal**

1. O usuário autenticado envia `POST /api/fornecedores` com `{ "nome", "cnpj", "telefone" }`.
2. O sistema valida o token, os campos obrigatórios `nome` e `cnpj`, e o formato do CNPJ (14 dígitos) e do telefone (10 ou 11 dígitos, quando enviado).
3. O sistema verifica se o CNPJ já está cadastrado.
4. O sistema cria o fornecedor com `ativo=true`.
5. O sistema salva e retorna `201` com `{ "id", "nome", "cnpj", "telefone", "ativo": true }`.

**Fluxos alternativos**

- **FA01 — Telefone não informado:** no passo 1, o campo `telefone` é omitido; o sistema cadastra o fornecedor com telefone nulo e **retorna ao passo 5**.

**Exceções**

- **EX01 — Nome ou CNPJ ausente:** no passo 2, o sistema retorna `400` com a mensagem do campo e **encerra** o caso de uso.
- **EX02 — CNPJ fora do formato:** no passo 2, o CNPJ não tem 14 dígitos numéricos; o sistema retorna `400` com `O CNPJ deve conter 14 dígitos numéricos` e **encerra** o caso de uso.
- **EX03 — Telefone fora do formato:** no passo 2, o telefone não tem 10 ou 11 dígitos; o sistema retorna `400` com `O telefone deve conter 10 ou 11 dígitos numéricos` e **encerra** o caso de uso.
- **EX04 — CNPJ duplicado:** no passo 3, o CNPJ já existe; o sistema retorna `409` com `CNPJ já cadastrado` e **encerra** o caso de uso.
- **EX05 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.
- **EX06 — Falha inesperada:** o sistema retorna `500` e **encerra** o caso de uso.

#### UC-05.2 — Listar fornecedores

| Campo | Descrição |
|---|---|
| **Objetivo** | Listar fornecedores conforme o filtro de situação ativa. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado com JWT válido. |
| **Pós-condições** | Nenhum dado é alterado. |
| **Endpoint** | `GET /api/fornecedores` |
| **RF / RN** | RF 14; RN-09, RN-14. |
| **Status HTTP** | Sucesso: 200. Erros: 400, 401, 500. |

**Fluxo principal**

1. O usuário autenticado envia `GET /api/fornecedores` com o JWT.
2. O sistema valida o token.
3. O sistema aplica o filtro padrão de ativos.
4. O sistema ordena por `id` crescente.
5. O sistema retorna `200` com um array de `{ "id", "nome", "cnpj", "telefone", "ativo" }` ou `[]` se vazio.

**Fluxos alternativos**

- **FA01 — `?ativo=false`:** retorna somente inativos; **retorna ao passo 4**.
- **FA02 — `?ativo=true`:** retorna somente ativos; **retorna ao passo 4**.
- **FA03 — `?ativo=todos`:** retorna ativos e inativos; **retorna ao passo 4**.

**Exceções**

- **EX01 — Valor inválido de `ativo`:** o sistema retorna `400` e **encerra** o caso de uso.
- **EX02 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.
- **EX03 — Falha inesperada:** o sistema retorna `500` e **encerra** o caso de uso.

#### UC-05.3 — Consultar fornecedor por ID

| Campo | Descrição |
|---|---|
| **Objetivo** | Retornar um fornecedor específico, inclusive inativo. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado; `id` informado na URL. |
| **Pós-condições** | Nenhum dado é alterado. |
| **Endpoint** | `GET /api/fornecedores/{id}` |
| **RF / RN** | RF 15; RN-09, RN-14. |
| **Status HTTP** | Sucesso: 200. Erros: 401, 404, 500. |

**Fluxo principal**

1. O usuário autenticado envia `GET /api/fornecedores/{id}` com o JWT.
2. O sistema valida o token.
3. O sistema busca o fornecedor pelo `id`.
4. O sistema retorna `200` com `{ "id", "nome", "cnpj", "telefone", "ativo" }`.

**Fluxos alternativos**

- **FA01 — Fornecedor inativo:** no passo 3, o registro existe com `ativo=false`; o sistema retorna `200` com `ativo=false` e **encerra** o caso de uso.

**Exceções**

- **EX01 — ID inexistente:** o sistema retorna `404` com `Fornecedor não encontrado` e **encerra** o caso de uso.
- **EX02 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.
- **EX03 — `id` com formato inválido:** o sistema retorna `400` e **encerra** o caso de uso.
- **EX04 — Falha inesperada:** o sistema retorna `500` e **encerra** o caso de uso.

#### UC-05.4 — Atualizar e reativar fornecedor

| Campo | Descrição |
|---|---|
| **Objetivo** | Atualizar dados cadastrais e situação ativa do fornecedor, permitindo reativação. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado; fornecedor existente. |
| **Pós-condições** | Dados atualizados; `ativo=true` reativa o fornecedor. |
| **Endpoint** | `PUT /api/fornecedores/{id}` |
| **RF / RN** | RF 16; RN-10, RN-11, RN-14. |
| **Status HTTP** | Sucesso: 200. Erros: 400, 401, 404, 409, 500. |

**Fluxo principal**

1. O usuário autenticado envia `PUT /api/fornecedores/{id}` com `{ "nome", "cnpj", "telefone", "ativo" }`.
2. O sistema valida o token.
3. O sistema busca o fornecedor pelo `id`.
4. O sistema valida os campos obrigatórios e formatos.
5. O sistema verifica se o novo CNPJ já pertence a outro fornecedor.
6. O sistema atualiza os dados.
7. O sistema salva e retorna `200` com os dados atualizados.

**Fluxos alternativos**

- **FA01 — Reativação:** no passo 6, `ativo=true` para um fornecedor inativo; o sistema reativa o fornecedor e **retorna ao passo 7**.

**Exceções**

- **EX01 — Campo obrigatório ausente ou inválido:** o sistema retorna `400` e **encerra** o caso de uso.
- **EX02 — ID inexistente:** o sistema retorna `404` com `Fornecedor não encontrado` e **encerra** o caso de uso.
- **EX03 — CNPJ duplicado:** o sistema retorna `409` com `CNPJ já cadastrado` e **encerra** o caso de uso.
- **EX04 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.
- **EX05 — Falha inesperada:** o sistema retorna `500` e **encerra** o caso de uso.

#### UC-05.5 — Excluir ou inativar fornecedor

| Campo | Descrição |
|---|---|
| **Objetivo** | Excluir definitivamente um fornecedor sem vínculos ou inativá-lo quando houver insumos associados. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado; fornecedor existente. |
| **Pós-condições** | Fornecedor excluído fisicamente (sem vínculos) ou com `ativo=false` (com insumos), preservando as referências. |
| **Endpoint** | `DELETE /api/fornecedores/{id}` |
| **RF / RN** | RF 17; RN-08, RN-11, RN-14. |
| **Status HTTP** | Sucesso: 204. Erros: 401, 404, 500. |

**Fluxo principal**

1. O usuário autenticado envia `DELETE /api/fornecedores/{id}` com o JWT.
2. O sistema valida o token.
3. O sistema busca o fornecedor pelo `id`.
4. O sistema verifica se existem insumos vinculados ao fornecedor.
5. O sistema exclui fisicamente o fornecedor quando não há vínculos.
6. O sistema retorna `204` sem corpo.

**Fluxos alternativos**

- **FA01 — Fornecedor com insumos:** no passo 4, existe vínculo; o sistema altera `ativo` para `false` e **retorna ao passo 6**.
- **FA02 — Fornecedor inativo sem vínculos:** o sistema exclui fisicamente e **retorna ao passo 6**.

**Exceções**

- **EX01 — ID inexistente:** o sistema retorna `404` com `Fornecedor não encontrado` e **encerra** o caso de uso.
- **EX02 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.
- **EX03 — Falha inesperada:** o sistema retorna `500` e **encerra** o caso de uso.

---

### UC-06 — Gerenciar insumos

| Campo | Descrição |
|---|---|
| **Objetivo** | Permitir a criação, a consulta, a pesquisa, a atualização e a exclusão/inativação de insumos, sem alterar o saldo por edição de cadastro. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado com JWT válido. |
| **Pós-condições** | O insumo é criado, consultado, atualizado ou excluído/inativado conforme a operação escolhida; o saldo só muda por movimentação. |
| **Endpoints** | `POST /api/insumos`, `GET /api/insumos`, `GET /api/insumos/{id}`, `PUT /api/insumos/{id}`, `DELETE /api/insumos/{id}`. |
| **RF / RN** | RF 18 a RF 22; RN-01, RN-08 a RN-11, RN-14, RN-16. |
| **Status HTTP** | Sucesso: 200, 201, 204. Erros: 400, 401, 404, 409, 500. |

**Fluxo principal (visão de agrupamento)**

1. O usuário autenticado envia uma requisição a um dos endpoints de `/api/insumos` com o JWT.
2. O sistema valida o token.
3. O sistema identifica a operação pelo método HTTP e pela URL.
4. O sistema executa o caso incluído correspondente: UC-06.1 (criação), UC-06.2 (listagem/pesquisa), UC-06.3 (consulta por ID), UC-06.4 (atualização) ou UC-06.5 (exclusão/inativação).
5. O sistema devolve o status e o corpo definidos no caso incluído.

**Fluxos alternativos**

- **FA01 — Reativação:** a requisição é `PUT /api/insumos/{id}` com `ativo=true`; o sistema executa UC-06.4 e reativa o insumo, **retornando ao passo 5**.

**Exceções**

- **EX01 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.
- **EX02 — Rota ou método não previsto:** o sistema responde com o erro padrão do framework (405) e **encerra** o caso de uso.
- **EX03 — Falha inesperada:** o sistema retorna `500` e **encerra** o caso de uso.

#### UC-06.1 — Criar insumo

| Campo | Descrição |
|---|---|
| **Objetivo** | Cadastrar um insumo com saldo inicial zero e fornecedor ativo. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado; fornecedor existente e ativo. |
| **Pós-condições** | Insumo criado com `quantidadeAtual=0` e `ativo=true`. |
| **Endpoint** | `POST /api/insumos` |
| **RF / RN** | RF 18; RN-01, RN-11, RN-14. |
| **Status HTTP** | Sucesso: 201. Erros: 400, 401, 404, 409, 500. |

**Fluxo principal**

1. O usuário autenticado envia `POST /api/insumos` com `{ "nome", "unidadeMedida", "estoqueMinimo", "fornecedorId" }`.
2. O sistema valida o token e os campos obrigatórios.
3. O sistema valida se `unidadeMedida` é `UN`, `KG` ou `L` e se `estoqueMinimo` é não negativo e compatível com a unidade.
4. O sistema busca o fornecedor informado.
5. O sistema verifica se o fornecedor está ativo.
6. O sistema cria o insumo com `quantidadeAtual=0` e `ativo=true`.
7. O sistema salva e retorna `201` com os dados do insumo, sem aceitar `quantidadeAtual` no corpo.

**Fluxos alternativos**

- Nenhum.

**Exceções**

- **EX01 — Campo obrigatório ausente:** o sistema retorna `400` e **encerra** o caso de uso.
- **EX02 — Unidade inválida:** o sistema retorna `400` com `A unidadeMedida deve ser UN, KG ou L` e **encerra** o caso de uso.
- **EX03 — Estoque mínimo negativo:** o sistema retorna `400` com `O estoqueMinimo não pode ser negativo` e **encerra** o caso de uso.
- **EX04 — Estoque mínimo incompatível:** o sistema retorna `400` quando `UN` recebe valor fracionário ou quando há mais de 3 casas decimais, e **encerra** o caso de uso.
- **EX05 — Fornecedor inexistente:** no passo 4, o sistema retorna `404` com `Fornecedor não encontrado` e **encerra** o caso de uso.
- **EX06 — Fornecedor inativo:** no passo 5, o sistema retorna `409` com `Fornecedor inativo não pode ser atribuído a um insumo` e **encerra** o caso de uso.
- **EX07 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.
- **EX08 — Falha inesperada:** o sistema retorna `500` e **encerra** o caso de uso.

#### UC-06.2 — Listar e pesquisar insumos

| Campo | Descrição |
|---|---|
| **Objetivo** | Listar insumos com busca parcial por nome, sem distinção de maiúsculas, e filtro por situação ativa. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado com JWT válido. |
| **Pós-condições** | Nenhum dado é alterado. |
| **Endpoint** | `GET /api/insumos` |
| **RF / RN** | RF 19; RN-09, RN-14, RN-16. |
| **Status HTTP** | Sucesso: 200. Erros: 400, 401, 500. |

**Fluxo principal**

1. O usuário autenticado envia `GET /api/insumos` com o JWT, opcionalmente com `?nome=...` e `?ativo=...`.
2. O sistema valida o token.
3. O sistema interpreta `ativo` (padrão: somente ativos) e `nome` (busca parcial, sem caixa).
4. O sistema ordena o resultado por nome crescente.
5. O sistema retorna `200` com um array de insumos ou `[]` se vazio.

**Fluxos alternativos**

- **FA01 — Sem `nome`:** o sistema retorna todos os insumos compatíveis com o filtro de ativo e **retorna ao passo 4**.
- **FA02 — `?ativo=false`:** o sistema retorna somente inativos e **retorna ao passo 4**.
- **FA03 — `?ativo=todos`:** o sistema retorna ativos e inativos e **retorna ao passo 4**.

**Exceções**

- **EX01 — Valor inválido de `ativo`:** o sistema retorna `400` e **encerra** o caso de uso.
- **EX02 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.
- **EX03 — Falha inesperada:** o sistema retorna `500` e **encerra** o caso de uso.

#### UC-06.3 — Consultar insumo por ID

| Campo | Descrição |
|---|---|
| **Objetivo** | Retornar um insumo específico, inclusive inativo. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado; `id` informado na URL. |
| **Pós-condições** | Nenhum dado é alterado. |
| **Endpoint** | `GET /api/insumos/{id}` |
| **RF / RN** | RF 20; RN-09, RN-14. |
| **Status HTTP** | Sucesso: 200. Erros: 401, 404, 500. |

**Fluxo principal**

1. O usuário autenticado envia `GET /api/insumos/{id}` com o JWT.
2. O sistema valida o token.
3. O sistema busca o insumo pelo `id`.
4. O sistema retorna `200` com `{ "id", "nome", "unidadeMedida", "quantidadeAtual", "estoqueMinimo", "fornecedorId", "ativo" }`.

**Fluxos alternativos**

- **FA01 — Insumo inativo:** no passo 3, o registro existe com `ativo=false`; o sistema retorna `200` com `ativo=false` e **encerra** o caso de uso.

**Exceções**

- **EX01 — ID inexistente:** o sistema retorna `404` com `Insumo não encontrado` e **encerra** o caso de uso.
- **EX02 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.
- **EX03 — `id` com formato inválido:** o sistema retorna `400` e **encerra** o caso de uso.
- **EX04 — Falha inesperada:** o sistema retorna `500` e **encerra** o caso de uso.

#### UC-06.4 — Atualizar insumo sem alterar saldo

| Campo | Descrição |
|---|---|
| **Objetivo** | Atualizar os dados cadastrais do insumo sem alterar `quantidadeAtual`, permitindo reativação. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado; insumo existente; fornecedor indicado existente e ativo, quando alterado. |
| **Pós-condições** | Cadastro atualizado; `quantidadeAtual` inalterada; `ativo=true` reativa o insumo. |
| **Endpoint** | `PUT /api/insumos/{id}` |
| **RF / RN** | RF 21; RN-01, RN-10, RN-11, RN-14. |
| **Status HTTP** | Sucesso: 200. Erros: 400, 401, 404, 409, 500. |

**Fluxo principal**

1. O usuário autenticado envia `PUT /api/insumos/{id}` com `{ "nome", "unidadeMedida", "estoqueMinimo", "fornecedorId", "ativo" }`.
2. O sistema valida o token.
3. O sistema busca o insumo pelo `id`.
4. O sistema valida os campos obrigatórios e a compatibilidade entre `unidadeMedida` e `estoqueMinimo`.
5. O sistema verifica se a unidade de medida foi alterada; se sim, rejeita a operação.
6. O sistema verifica o fornecedor quando ele for alterado, exigindo fornecedor ativo.
7. O sistema atualiza os dados cadastrais e mantém `quantidadeAtual`.
8. O sistema salva e retorna `200` com os dados atualizados.

**Fluxos alternativos**

- **FA01 — Reativação:** no passo 7, `ativo=true` para um insumo inativo; o sistema reativa o insumo e **retorna ao passo 8**.
- **FA02 — Fornecedor mantido:** no passo 6, o `fornecedorId` é o mesmo já vinculado; o sistema não exige nova validação de fornecedor e **retorna ao passo 7**.

**Exceções**

- **EX01 — Campo obrigatório ausente ou inválido:** o sistema retorna `400` e **encerra** o caso de uso.
- **EX02 — ID inexistente:** o sistema retorna `404` com `Insumo não encontrado` e **encerra** o caso de uso.
- **EX03 — Unidade alterada:** no passo 5, o sistema retorna `409` com `A unidadeMedida é imutável e não pode ser alterada` e **encerra** o caso de uso.
- **EX04 — Fornecedor inexistente:** no passo 6, o sistema retorna `404` com `Fornecedor não encontrado` e **encerra** o caso de uso.
- **EX05 — Fornecedor inativo:** no passo 6, o sistema retorna `409` com `Fornecedor inativo não pode ser atribuído a um insumo` e **encerra** o caso de uso.
- **EX06 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.
- **EX07 — Falha inesperada:** o sistema retorna `500` e **encerra** o caso de uso.

#### UC-06.5 — Excluir ou inativar insumo

| Campo | Descrição |
|---|---|
| **Objetivo** | Excluir definitivamente um insumo sem movimentações ou inativá-lo quando houver histórico. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado; insumo existente. |
| **Pós-condições** | Insumo excluído fisicamente (sem movimentações) ou com `ativo=false` (com histórico), preservando o histórico. |
| **Endpoint** | `DELETE /api/insumos/{id}` |
| **RF / RN** | RF 22; RN-08, RN-14. |
| **Status HTTP** | Sucesso: 204. Erros: 401, 404, 500. |

**Fluxo principal**

1. O usuário autenticado envia `DELETE /api/insumos/{id}` com o JWT.
2. O sistema valida o token.
3. O sistema busca o insumo pelo `id`.
4. O sistema verifica se existem movimentações vinculadas ao insumo.
5. O sistema exclui fisicamente o insumo quando não há movimentações.
6. O sistema retorna `204` sem corpo.

**Fluxos alternativos**

- **FA01 — Insumo com histórico:** no passo 4, existe movimentação; o sistema altera `ativo` para `false` e **retorna ao passo 6**.
- **FA02 — Insumo já inativo sem movimentações:** o sistema exclui fisicamente e **retorna ao passo 6**.

**Exceções**

- **EX01 — ID inexistente:** o sistema retorna `404` com `Insumo não encontrado` e **encerra** o caso de uso.
- **EX02 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.
- **EX03 — Falha inesperada:** o sistema retorna `500` e **encerra** o caso de uso.

---

### UC-07 — Consultar alertas de estoque

| Campo | Descrição |
|---|---|
| **Objetivo** | Listar os insumos ativos cuja `quantidadeAtual` seja menor ou igual ao `estoqueMinimo`. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado com JWT válido. |
| **Pós-condições** | Nenhum dado é alterado. |
| **Endpoint** | `GET /api/alertas/estoque` |
| **RF / RN** | RF 26; RN-12, RN-14. |
| **Status HTTP** | Sucesso: 200. Erros: 401, 500. |

**Fluxo principal**

1. O usuário autenticado envia `GET /api/alertas/estoque` com o JWT.
2. O sistema valida o token.
3. O sistema busca somente os insumos ativos.
4. O sistema compara `quantidadeAtual` com `estoqueMinimo` e seleciona os insumos com `quantidadeAtual <= estoqueMinimo`.
5. O sistema ordena o resultado por nome crescente.
6. O sistema retorna `200` com um array de `{ "insumoId", "nome", "quantidadeAtual", "estoqueMinimo", "situacao": "CRITICO" }`, ou `[]` quando não há críticos.

**Fluxos alternativos**

- **FA01 — Nenhum insumo crítico:** no passo 4, nenhum insumo atende à condição; o sistema retorna `[]` e **encerra** o caso de uso.
- **FA02 — Insumo no limite:** no passo 4, `quantidadeAtual` é igual a `estoqueMinimo`; o insumo é incluído no alerta (regra `<=`, não `<`), e o sistema **retorna ao passo 5**.

**Exceções**

- **EX01 — Token ausente, inválido ou expirado:** o sistema retorna `401` com `Autenticação necessária` e **encerra** o caso de uso.
- **EX02 — Falha inesperada:** o sistema retorna `500` com `Erro interno do servidor` e **encerra** o caso de uso.

---

### UC-08 — Consultar o histórico de movimentações

| Campo | Descrição |
|---|---|
| **Objetivo** | Consultar o histórico imutável de movimentações, com ordenação por data de registro e possibilidade de consulta individual. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado com JWT válido. |
| **Pós-condições** | Nenhum dado é alterado; não existem operações de edição ou exclusão de movimentações. |
| **Endpoints** | `GET /api/movimentacoes`, `GET /api/movimentacoes/{id}`. |
| **RF / RN** | RF 24, RF 25; RN-07, RN-13, RN-14. |
| **Status HTTP** | Sucesso: 200. Erros: 400, 401, 404, 500. |

**Fluxo principal**

1. O usuário autenticado envia `GET /api/movimentacoes` com o JWT, sem filtros.
2. O sistema valida o token.
3. O sistema busca todas as movimentações.
4. O sistema ordena por `dataRegistro` decrescente e, no empate, por `id` decrescente.
5. O sistema retorna `200` com um array de movimentações completas, ou `[]` se não houver registros.

**Fluxos alternativos**

- **FA01 — Filtros informados:** o usuário envia parâmetros de filtro; o sistema executa o caso `Aplicar filtros no histórico` (UC-12) e **retorna ao passo 4**.
- **FA02 — Consulta individual:** o usuário envia `GET /api/movimentacoes/{id}`; o sistema executa UC-08.1 e **encerra** o caso de uso.

**Exceções**

- **EX01 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.
- **EX02 — Falha inesperada:** o sistema retorna `500` e **encerra** o caso de uso.
- **EX03 — Tentativa de alterar ou excluir movimentação:** o contrato não possui `PUT` nem `DELETE` para movimentações; a rota não é exposta (RN-07) e a requisição é encerrada com o erro padrão do framework (405).

#### UC-08.1 — Consultar movimentação por ID

| Campo | Descrição |
|---|---|
| **Objetivo** | Retornar uma movimentação específica do histórico. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado; `id` informado na URL. |
| **Pós-condições** | Nenhum dado é alterado. |
| **Endpoint** | `GET /api/movimentacoes/{id}` |
| **RF / RN** | RF 25; RN-07, RN-14. |
| **Status HTTP** | Sucesso: 200. Erros: 401, 404, 500. |

**Fluxo principal**

1. O usuário autenticado envia `GET /api/movimentacoes/{id}` com o JWT.
2. O sistema valida o token.
3. O sistema busca a movimentação pelo `id`.
4. O sistema retorna `200` com todos os campos da movimentação: `id`, `insumoId`, `tipo`, `quantidade`, `setorId`, `usuarioId`, `dataMovimentacao`, `dataRegistro`, `lote`, `validade`, `saldoAnterior` e `saldoAtual`.

**Fluxos alternativos**

- Nenhum.

**Exceções**

- **EX01 — ID inexistente:** o sistema retorna `404` com `Movimentação não encontrada` e **encerra** o caso de uso.
- **EX02 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.
- **EX03 — `id` com formato inválido:** o sistema retorna `400` e **encerra** o caso de uso.
- **EX04 — Falha inesperada:** o sistema retorna `500` e **encerra** o caso de uso.

---

### UC-09 — Registrar movimentação

| Campo | Descrição |
|---|---|
| **Objetivo** | Registrar uma entrada ou saída de estoque em uma única operação transacional, atualizando o saldo e o histórico. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado; insumo existente e ativo; para saída, setor existente e ativo. |
| **Pós-condições** | Movimentação gravada e saldo do insumo atualizado na mesma transação; usuário obtido do JWT; `dataRegistro` gerada pelo servidor. |
| **Endpoint** | `POST /api/movimentacoes` |
| **RF / RN** | RF 23; RN-01 a RN-07, RN-13, RN-14. |
| **Status HTTP** | Sucesso: 201. Erros: 400, 401, 404, 409, 500. |

**Fluxo principal**

1. O usuário autenticado envia `POST /api/movimentacoes` com `tipo`, `insumoId`, `quantidade`, `dataMovimentacao` e, quando for saída, `setorId`.
2. O sistema valida o token e obtém o `usuarioId` do JWT, sem aceitar esse campo no corpo.
3. O sistema valida os campos obrigatórios, o tipo (`ENTRADA` ou `SAIDA`), a quantidade e a data.
4. O sistema busca o insumo com controle de concorrência (lock pessimista).
5. O sistema verifica se o insumo existe e está ativo.
6. O sistema executa a extensão correspondente: `Registrar entrada (lote/validade)` (UC-10) ou `Registrar saída (setor)` (UC-11).
7. O sistema calcula os saldos anterior e atual, grava a movimentação e atualiza o saldo do insumo na mesma transação.
8. O sistema retorna `201` com os dados completos da movimentação, incluindo `saldoAnterior` e `saldoAtual`.

**Fluxos alternativos**

- **FA01 — Entrada:** no passo 6, `tipo=ENTRADA`; o sistema executa UC-10 e **retorna ao passo 7**.
- **FA02 — Saída:** no passo 6, `tipo=SAIDA`; o sistema executa UC-11 e **retorna ao passo 7**.

**Exceções**

- **EX01 — Campo obrigatório ausente:** no passo 3, o sistema retorna `400` e **encerra** o caso de uso.
- **EX02 — Tipo inválido:** no passo 3, o tipo é diferente de `ENTRADA` ou `SAIDA`; o sistema retorna `400` com `Tipo deve ser ENTRADA ou SAIDA` e **encerra** o caso de uso.
- **EX03 — Quantidade inválida:** no passo 3, a quantidade é zero/negativa ou incompatível com a unidade; o sistema retorna `400` e **encerra** o caso de uso.
- **EX04 — Data futura:** no passo 3, `dataMovimentacao` é posterior à data atual; o sistema retorna `400` com `A data da movimentação não pode ser futura` e **encerra** o caso de uso.
- **EX05 — Insumo inexistente:** no passo 4, o sistema retorna `404` com `Insumo não encontrado` e **encerra** o caso de uso.
- **EX06 — Insumo inativo:** no passo 5, o sistema retorna `409` com `Insumo inativo` e **encerra** o caso de uso.
- **EX07 — Falha transacional:** qualquer falha após o passo 7 provoca rollback integral, sem saldo parcial nem histórico parcial; o sistema retorna `500` e **encerra** o caso de uso.
- **EX08 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.

---

### UC-10 — Registrar entrada (lote/validade) `<<extend>>`

| Campo | Descrição |
|---|---|
| **Objetivo** | Registrar uma entrada de estoque, com lote e validade opcionais, somando a quantidade ao saldo. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | As mesmas de UC-09; `tipo=ENTRADA`. |
| **Pós-condições** | Saldo atualizado para `saldoAnterior + quantidade`; lote e validade preservados no histórico quando informados; `setorId` nulo. |
| **Endpoint** | `POST /api/movimentacoes` |
| **RF / RN** | RF 23; RN-01, RN-02, RN-05, RN-06, RN-13. |
| **Status HTTP** | Sucesso: 201. Erros: 400, 401, 404, 409, 500. |

**Fluxo principal**

1. O usuário autenticado envia `POST /api/movimentacoes` com `tipo=ENTRADA`, `insumoId`, `quantidade`, `dataMovimentacao` e, opcionalmente, `lote` e `validade`.
2. O sistema valida o token e obtém o usuário do JWT.
3. O sistema valida a quantidade positiva e a compatibilidade com a unidade (`UN` inteira; `KG` e `L` com até 3 casas decimais).
4. O sistema valida se `dataMovimentacao` não é futura e se `validade`, quando informada, não é anterior à `dataMovimentacao`.
5. O sistema busca o insumo e confirma que está ativo.
6. O sistema registra `saldoAnterior` e calcula `saldoAtual = saldoAnterior + quantidade`.
7. O sistema grava a movimentação com `setorId=null`, `usuarioId` do JWT e `dataRegistro` gerada pelo servidor.
8. O sistema atualiza o saldo do insumo e retorna `201` com a movimentação completa.

**Fluxos alternativos**

- **FA01 — Sem lote e sem validade:** no passo 1, os campos são omitidos; o sistema grava `lote=null` e `validade=null` e **retorna ao passo 7**.
- **FA02 — Data retroativa:** no passo 4, `dataMovimentacao` é anterior à data atual; o sistema aceita a data, mantém a ordem do histórico e **retorna ao passo 6** (RN-13).
- **FA03 — Validade igual à data:** no passo 4, `validade` é igual a `dataMovimentacao`; o sistema aceita e **retorna ao passo 6**.

**Exceções**

- **EX01 — Quantidade inválida:** no passo 3, o sistema retorna `400` e **encerra** o caso de uso.
- **EX02 — Quantidade fracionária em `UN`:** no passo 3, o sistema retorna `400` com a mensagem de quantidade incompatível e **encerra** o caso de uso.
- **EX03 — Mais de 3 casas decimais em `KG`/`L`:** no passo 3, o sistema retorna `400` e **encerra** o caso de uso.
- **EX04 — Data futura:** no passo 4, o sistema retorna `400` e **encerra** o caso de uso.
- **EX05 — Validade anterior à data:** no passo 4, o sistema retorna `400` com `Validade não pode ser anterior à data da movimentação` e **encerra** o caso de uso.
- **EX06 — Insumo inexistente:** no passo 5, o sistema retorna `404` com `Insumo não encontrado` e **encerra** o caso de uso.
- **EX07 — Insumo inativo:** no passo 5, o sistema retorna `409` com `Insumo inativo` e **encerra** o caso de uso.
- **EX08 — Falha transacional:** o sistema faz rollback integral e retorna `500`, **encerrando** o caso de uso.
- **EX09 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.

---

### UC-11 — Registrar saída (setor) `<<extend>>`

| Campo | Descrição |
|---|---|
| **Objetivo** | Registrar uma saída de estoque para um setor ativo, subtraindo a quantidade do saldo. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | As mesmas de UC-09; `tipo=SAIDA`; setor existente e ativo. |
| **Pós-condições** | Saldo atualizado para `saldoAnterior - quantidade`; histórico gravado; saldo nunca negativo. |
| **Endpoint** | `POST /api/movimentacoes` |
| **RF / RN** | RF 23; RN-02, RN-03, RN-05, RN-06. |
| **Status HTTP** | Sucesso: 201. Erros: 400, 401, 404, 409, 500. |

**Fluxo principal**

1. O usuário autenticado envia `POST /api/movimentacoes` com `tipo=SAIDA`, `insumoId`, `quantidade`, `setorId` e `dataMovimentacao`.
2. O sistema valida o token e obtém o usuário do JWT.
3. O sistema valida os campos obrigatórios e a quantidade positiva e compatível com a unidade.
4. O sistema busca o insumo com lock e confirma que está ativo.
5. O sistema busca o setor e confirma que existe e está ativo.
6. O sistema verifica se `lote` e `validade` não foram enviados.
7. O sistema verifica se o saldo atual comporta a quantidade solicitada.
8. O sistema registra `saldoAnterior` e calcula `saldoAtual = saldoAnterior - quantidade`.
9. O sistema grava a movimentação e atualiza o saldo na mesma transação.
10. O sistema retorna `201` com a movimentação completa.

**Fluxos alternativos**

- **FA01 — Saída com saldo exatamente igual:** no passo 7, `quantidade` é igual ao saldo; a saída é aceita e o saldo fica zero; **retorna ao passo 8**.
- **FA02 — Saída com data retroativa:** no passo 3, a data é anterior à data atual; o sistema aceita e mantém a ordem do histórico; **retorna ao passo 7**.

**Exceções**

- **EX01 — `setorId` ausente:** no passo 3, o sistema retorna `400` com `SAIDA exige setor (RN-06)` e **encerra** o caso de uso.
- **EX02 — Lote ou validade em saída:** no passo 6, o sistema retorna `400` com `SAIDA não recebe lote/validade (RN-06)` e **encerra** o caso de uso.
- **EX03 — Quantidade inválida:** no passo 3, o sistema retorna `400` e **encerra** o caso de uso.
- **EX04 — Data futura:** no passo 3, o sistema retorna `400` e **encerra** o caso de uso.
- **EX05 — Insumo inexistente:** no passo 4, o sistema retorna `404` com `Insumo não encontrado` e **encerra** o caso de uso.
- **EX06 — Insumo inativo:** no passo 4, o sistema retorna `409` com `Insumo inativo` e **encerra** o caso de uso.
- **EX07 — Setor inexistente:** no passo 5, o sistema retorna `404` com `Setor não encontrado` e **encerra** o caso de uso.
- **EX08 — Setor inativo:** no passo 5, o sistema retorna `409` com `Setor inativo não permitido para SAIDA (RN-06)` e **encerra** o caso de uso.
- **EX09 — Estoque insuficiente:** no passo 7, o sistema retorna `409` com `Quantidade solicitada superior ao estoque disponível`, sem gravar nada, e **encerra** o caso de uso.
- **EX10 — Duas saídas simultâneas:** uma é aceita e a outra recebe `409`; o saldo não fica negativo (RN-03), e o caso de uso da operação rejeitada **encerra**.
- **EX11 — Falha transacional:** o sistema faz rollback integral e retorna `500`, **encerrando** o caso de uso.
- **EX12 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.

---

### UC-12 — Aplicar filtros no histórico `<<extend>>`

| Campo | Descrição |
|---|---|
| **Objetivo** | Filtrar o histórico de movimentações pelos campos previstos no contrato, mantendo a ordenação por `dataRegistro` e `id` decrescentes. |
| **Ator principal** | Usuário autenticado. |
| **Atores secundários** | Nenhum. |
| **Pré-condições** | Usuário autenticado; caso base `Consultar o histórico de movimentações` em execução. |
| **Pós-condições** | Nenhum dado é alterado. |
| **Endpoint** | `GET /api/movimentacoes` |
| **RF / RN** | RF 24; RN-07, RN-13, RN-14. |
| **Status HTTP** | Sucesso: 200. Erros: 400, 401, 500. |

**Fluxo principal**

1. O usuário autenticado envia `GET /api/movimentacoes` com um ou mais filtros: `insumoId`, `setorId`, `usuarioId`, `tipo`, `dataInicio` e `dataFim`.
2. O sistema valida o token.
3. O sistema valida o formato dos parâmetros.
4. O sistema verifica se `dataInicio` não é posterior a `dataFim`.
5. O sistema aplica os filtros sobre `dataMovimentacao`.
6. O sistema ordena por `dataRegistro` decrescente e, no empate, por `id` decrescente.
7. O sistema retorna `200` com o array de movimentações correspondentes, ou `[]` se nenhuma atender.

**Fluxos alternativos**

- **FA01 — Apenas um filtro:** no passo 1, somente um parâmetro é enviado; o sistema aplica apenas esse filtro e **retorna ao passo 5**.
- **FA02 — Nenhum resultado:** no passo 5, nenhuma movimentação atende; o sistema retorna `[]` e **encerra** o caso de uso.

**Exceções**

- **EX01 — `tipo` inválido:** no passo 3, o valor é diferente de `ENTRADA` ou `SAIDA`; o sistema retorna `400` e **encerra** o caso de uso.
- **EX02 — ID não inteiro:** no passo 3, um dos IDs tem formato inválido; o sistema retorna `400` e **encerra** o caso de uso.
- **EX03 — Data inválida:** no passo 3, uma data não está em `YYYY-MM-DD`; o sistema retorna `400` e **encerra** o caso de uso.
- **EX04 — `dataInicio` posterior a `dataFim`:** no passo 4, o sistema retorna `400` com `dataInicio não pode ser posterior a dataFim` e **encerra** o caso de uso.
- **EX05 — Token ausente, inválido ou expirado:** o sistema retorna `401` e **encerra** o caso de uso.
- **EX06 — Falha inesperada:** o sistema retorna `500` e **encerra** o caso de uso.

---

## 5. Observações de consistência

- O documento cobre as **26 operações** do Contrato Técnico: as elipses de agrupamento são detalhadas por casos incluídos, sem criar funcionalidade fora do contrato.
- As operações de escrita em rotas protegidas exigem JWT; apenas `POST /api/usuarios` e `POST /api/auth/login` são públicas (RN-14).
- Nenhuma resposta devolve senha ou hash (RN-15).
- As operações de `DELETE` de setores, fornecedores e insumos preservam o histórico quando há vínculos, inativando o registro; o `DELETE` de usuário é sempre inativação lógica (Seção 2 do Contrato Técnico).
- Não existem endpoints de edição ou exclusão de movimentações (RN-07). O histórico é imutável.
- O diagrama deve ser mantido com os mesmos nomes de elipses usados neste documento. Se uma elipse for renomeada, a seção correspondente e a tabela da seção 3.1 devem ser atualizadas.
