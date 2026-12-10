# Explicação da classe `FornecedorController`

**Caminho:** `src/main/java/com/senai/bebidas/controller/FornecedorController.java`  
**Pacote:** `com.senai.bebidas.controller`  
**Camada:** Controller  
**Endpoints:** `POST`, `GET` (lista), `GET` por ID, `PUT`, `DELETE` de `/api/fornecedores`

## Resumo para quem não sabe nada de código

Este controller gerencia o cadastro de fornecedores (empresas que vendem insumos para a indústria de bebidas). Ele expõe 5 endpoints:

1. `POST /api/fornecedores` — cadastra um novo fornecedor (responde 201 Created).
2. `GET /api/fornecedores` — lista fornecedores, aceitando filtro opcional `?ativo=true|false|todos`.
3. `GET /api/fornecedores/{id}` — busca um fornecedor específico pelo ID (inclui inativos).
4. `PUT /api/fornecedores/{id}` — atualiza um fornecedor existente (permite reativação pelo campo `ativo`).
5. `DELETE /api/fornecedores/{id}` — exclui definitivamente se não houver vínculos, ou inativa logicamente (`ativo=false`) se houver insumos vinculados. Sempre responde 204 sem corpo.

Todos esses endpoints exigem JWT (não são públicos).

---

## Explicação linha por linha (sem imports)

**Linha 16:** `@RestController`  
Classe controller REST.

**Linha 17:** `@RequestMapping("/api/fornecedores")`  
Caminho base dos endpoints de fornecedor.

**Linha 18:** **Construtor:** injeção de dependência feita por construtor escrito manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 19:** `public class FornecedorController {`  
Declara a classe.

**Linha 21:** `private final FornecedorService fornecedorService;`  
Serviço que contém as regras de negócio de fornecedor.

**Linha 23:** `@PostMapping`  
Mapeia `POST /api/fornecedores` (sem sufixo, usa o caminho base).

**Linha 24:** `public ResponseEntity<FornecedorDTO> cadastrar(@Valid @RequestBody FornecedorRequest request) {`  
Recebe os dados do novo fornecedor no corpo da requisição (`@RequestBody`), validados (`@Valid`). Chama o serviço para cadastrar.

**Linha 25:** `FornecedorDTO dto = fornecedorService.cadastrar(request);`  
Executa o cadastro no serviço.

**Linha 26:** `return new ResponseEntity<>(dto, HttpStatus.CREATED);`  
Devolve resposta 201 Created com os dados do fornecedor cadastrado.

**Linha 28-34:** `listar`  
**Linha 29:** `@GetMapping` — mapeia `GET /api/fornecedores`.  
**Linha 30:** `@RequestParam(required = false) String ativo` — parâmetro opcional da query string (`?ativo=true`, `?ativo=false`, `?ativo=todos`).  
**Linha 31:** `FiltroAtivo.interpretar(ativo);` — valida o parâmetro. Se for inválido, lança `ValidationException` (400).  
**Linha 32:** `List<FornecedorDTO> lista = fornecedorService.listar(ativo);` — busca a lista no serviço.  
**Linha 33:** `return ResponseEntity.ok(lista);` — devolve 200 OK com a lista.

**Linha 36-40:** `buscarPorId`  
**Linha 37:** `@GetMapping("/{id}")` — mapeia `GET /api/fornecedores/{id}`.  
**Linha 38:** `@PathVariable Long id` — captura o ID da URL.  
**Linha 39:** Busca no serviço e devolve 200 OK. (Inativos também são retornados por ID.)

**Linha 42-46:** `atualizar`  
**Linha 43:** `@PutMapping("/{id}")` — mapeia `PUT /api/fornecedores/{id}`. Recebe ID da URL e dados no corpo.  
**Linha 44:** Chama `fornecedorService.atualizar(id, request)`. Permite reativação (campo `ativo` obrigatório no PUT).  
**Linha 45:** Devolve 200 OK com os dados atualizados.

**Linha 48-52:** `excluirOuInativar`  
**Linha 49:** `@DeleteMapping("/{id}")` — mapeia `DELETE /api/fornecedores/{id}`.  
**Linha 50:** Chama `fornecedorService.excluirOuInativar(id)`.  
**Linha 51:** `return ResponseEntity.noContent().build();` — devolve 204 No Content sem corpo (conforme contrato).

**Linha 53:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoints:** 5 dos 26 (grupo Fornecedores).
- **RN-09:** Cadastros inativos continuam consultáveis por ID; listagens mostram ativos por padrão e aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** Fornecedores podem ser reativados pela atualização de `ativo`.
- **DELETE:** Exclusão definitiva quando não houver vínculos; caso contrário, inativação lógica. Responder 204 sem corpo.
- **Autenticação:** Exige JWT.
