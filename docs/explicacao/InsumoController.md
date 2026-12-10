# Explicação da classe `InsumoController`

**Caminho:** `src/main/java/com/senai/bebidas/controller/InsumoController.java`  
**Pacote:** `com.senai.bebidas.controller`  
**Camada:** Controller  
**Endpoints:** `POST`, `GET` (lista), `GET` por ID, `PUT`, `DELETE` de `/api/insumos`

## Resumo para quem não sabe nada de código

Este controller gerencia o cadastro de insumos (matérias-primas ou produtos usados na indústria de bebidas, como açúcar, garrafas, rótulos). Ele expõe 5 endpoints:

1. `POST /api/insumos` — cadastra um novo insumo (responde 201 Created).
2. `GET /api/insumos` — lista insumos, aceitando filtros opcionais `?nome=...` (pesquisa parcial, ignora maiúsculas/minúsculas) e `?ativo=true|false|todos`.
3. `GET /api/insumos/{id}` — busca um insumo específico pelo ID (inclui inativos).
4. `PUT /api/insumos/{id}` — atualiza um insumo existente (permite reativação pelo campo `ativo`).
5. `DELETE /api/insumos/{id}` — exclui definitivamente se não houver movimentações vinculadas, ou inativa logicamente se houver histórico. Sempre responde 204 sem corpo.

Todos exigem JWT.

---

## Explicação linha por linha (sem imports)

**Linha 15-18:** Classe com `@RestController`, `@RequestMapping("/api/insumos")` e construtor escrito manualmente (sem Lombok).

**Linha 20:** `private final InsumoService insumoService;` — serviço de regras de negócio de insumo.

**Linha 22-26:** `cadastrar`  
**Linha 23:** `@PostMapping` — `POST /api/insumos`.  
**Linha 24:** Recebe `InsumoRequest` validado, chama `insumoService.cadastrar(request)`.  
**Linha 25:** Devolve 201 Created com o DTO do insumo cadastrado.

**Linha 28-34:** `listar`  
**Linha 29:** `@GetMapping` — `GET /api/insumos`.  
**Linha 30:** `@RequestParam(required = false) String nome` — filtro por nome (parcial, ignora caixa).  
**Linha 31:** `@RequestParam(required = false) String ativo` — filtro por situação ativa.  
**Linha 32:** Chama `insumoService.listar(nome, ativo)`.  
**Linha 33:** Devolve 200 OK com a lista.

**Linha 36-40:** `buscarPorId`  
**Linha 37:** `@GetMapping("/{id}")` — `GET /api/insumos/{id}`.  
**Linha 39:** Busca no serviço e devolve 200 OK (inclui inativos).

**Linha 42-46:** `atualizar`  
**Linha 43:** `@PutMapping("/{id}")` — `PUT /api/insumos/{id}`.  
**Linha 44:** Chama `insumoService.atualizar(id, request)`.  
**Linha 45:** Devolve 200 OK com dados atualizados.

**Linha 48-52:** `excluirOuInativar`  
**Linha 49:** `@DeleteMapping("/{id}")` — `DELETE /api/insumos/{id}`.  
**Linha 50:** Chama `insumoService.excluirOuInativar(id)`.  
**Linha 51:** Devolve 204 No Content sem corpo.

**Linha 53:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoints:** 5 dos 26 (grupo Insumos).
- **RN-09:** Inativos consultáveis por ID; listagens mostram ativos por padrão, aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** Insumos podem ser reativados pela atualização de `ativo`.
- **RN-11:** Cada insumo tem um único fornecedor principal; alterações respeitam vínculos e situação ativa.
- **RN-16:** Pesquisa de insumos por nome é parcial e ignora caixa.
- **DELETE:** Exclusão definitiva se não houver vínculos (movimentações); caso contrário, inativação lógica. Responder 204 sem corpo.
- **Autenticação:** Exige JWT.
