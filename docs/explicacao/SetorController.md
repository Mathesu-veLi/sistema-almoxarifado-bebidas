# Explicação da classe `SetorController`

**Caminho:** `src/main/java/com/senai/bebidas/controller/SetorController.java`  
**Pacote:** `com.senai.bebidas.controller`  
**Camada:** Controller  
**Endpoints:** `POST`, `GET` (lista), `GET` por ID, `PUT`, `DELETE` de `/api/setores`

## Resumo para quem não sabe nada de código

Este controller gerencia o cadastro de setores (departamentos ou áreas da empresa, como "Produção", "Estoque", "Expedição"). Setores são usados nas saídas de insumos (RN-06: saída exige setor ativo). Ele expõe 5 endpoints, com a mesma estrutura do controller de fornecedores:

1. `POST /api/setores` — cadastra um novo setor (201 Created).
2. `GET /api/setores` — lista setores, com filtro opcional `?ativo=true|false|todos`.
3. `GET /api/setores/{id}` — busca um setor pelo ID (inclui inativos).
4. `PUT /api/setores/{id}` — atualiza um setor (permite reativação pelo campo `ativo`).
5. `DELETE /api/setores/{id}` — exclui definitivamente se não houver movimentações vinculadas, ou inativa logicamente. Responde 204 sem corpo.

Todos exigem JWT.

---

## Explicação linha por linha (sem imports)

**Linha 13-21:** Classe com `@RestController`, `@RequestMapping("/api/setores")`, campo `private final SetorService setorService;` e construtor escrito manualmente (sem Lombok).

**Linha 23-27:** `cadastrar`  
**Linha 23:** `@PostMapping` — `POST /api/setores`.  
**Linha 25:** Chama `setorService.cadastrar(request)`.  
**Linha 26:** Devolve 201 Created com o DTO do setor.

**Linha 29-33:** `listar`  
**Linha 29:** `@GetMapping` — `GET /api/setores`.  
**Linha 30:** `@RequestParam(required = false) String ativo` — filtro opcional por situação; a validação é feita no `SetorService`.  
**Linha 31:** Chama `setorService.listar(ativo)`.  
**Linha 32:** Devolve 200 OK com a lista.

**Linha 35-39:** `buscarPorId`  
**Linha 35:** `@GetMapping("/{id}")` — `GET /api/setores/{id}`.  
**Linha 38:** Busca no serviço e devolve 200 OK.

**Linha 41-45:** `atualizar`  
**Linha 41:** `@PutMapping("/{id}")` — `PUT /api/setores/{id}`.  
**Linha 43:** Chama `setorService.atualizar(id, request)`.  
**Linha 44:** Devolve 200 OK com dados atualizados.

**Linha 47-51:** `excluirOuInativar`  
**Linha 47:** `@DeleteMapping("/{id}")` — `DELETE /api/setores/{id}`.  
**Linha 49:** Chama `setorService.excluirOuInativar(id)`.  
**Linha 50:** Devolve 204 No Content sem corpo.

**Linha 52:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoints:** 5 dos 26 (grupo Setores).
- **RN-06:** SAIDA de insumo exige setor ativo.
- **RN-09:** Setores inativos continuam consultáveis por ID; listagens mostram ativos por padrão, aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** Setores podem ser reativados pela atualização de `ativo`.
- **DELETE:** Exclusão definitiva quando não houver vínculos (movimentações); caso contrário, inativação lógica. Responder 204 sem corpo.
- **Autenticação:** Exige JWT.
