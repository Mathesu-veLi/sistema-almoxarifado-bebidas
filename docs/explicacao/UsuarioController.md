# Explicação da classe `UsuarioController`

**Caminho:** `src/main/java/com/senai/bebidas/controller/UsuarioController.java`  
**Pacote:** `com.senai.bebidas.controller`  
**Camada:** Controller  
**Endpoints:** `POST` (público), `GET /me`, `GET` (lista), `GET` por ID, `PUT`, `DELETE` de `/api/usuarios`

## Resumo para quem não sabe nada de código

Este controller gerencia o cadastro de usuários do sistema (pessoas que podem acessar a API). Ele expõe 6 endpoints, sendo que o cadastro (`POST`) é público (não precisa de JWT), enquanto todos os demais exigem autenticação:

1. `POST /api/usuarios` — cadastra um novo usuário (público, responde 201 Created).
2. `GET /api/usuarios/me` — retorna os dados do usuário autenticado (descobre quem é pelo token JWT).
3. `GET /api/usuarios` — lista usuários, com filtro opcional `?ativo=true|false|todos`.
4. `GET /api/usuarios/{id}` — busca um usuário pelo ID (inclui inativos).
5. `PUT /api/usuarios/{id}` — atualiza um usuário (permite reativação pelo campo `ativo`).
6. `DELETE /api/usuarios/{id}` — sempre inativação lógica (`ativo=false`), nunca exclui definitivamente. Responde 204 sem corpo.

---

## Explicação linha por linha (sem imports)

**Linha 18-24:** Classe com `@RestController`, `@RequestMapping("/api/usuarios")` e construtor escrito manualmente (sem Lombok).
Campo injetado: `UsuarioService usuarioService`.

**Linha 26-30:** `cadastrar` (público)  
**Linha 27:** `@PostMapping` — `POST /api/usuarios` (não exige JWT).  
**Linha 28:** Chama `usuarioService.cadastrar(request)`. A senha é hasheada no serviço.  
**Linha 29:** Devolve 201 Created com o DTO do usuário (sem senha).

**Linha 32-36:** `me` (quem sou eu)  
**Linha 33:** `@GetMapping("/me")` — `GET /api/usuarios/me`.  
**Linha 34:** Recebe o usuário autenticado via `@AuthenticationPrincipal UserDetailsImpl usuario`, montado pelo `JwtAuthFilter` a partir do JWT.  
**Linha 35:** `usuarioService.buscarPorId(usuario.getId())` — busca os dados pelo ID do token, sem reparsear o JWT.  
**Linha 36:** Devolve 200 OK com os dados do usuário autenticado.

**Linha 38-42:** `listar`  
**Linha 39:** `@GetMapping` — `GET /api/usuarios`.  
**Linha 40:** Chama `usuarioService.listar(ativo)`, que valida o parâmetro `?ativo` com `FiltroAtivo`.  
**Linha 41:** Devolve 200 OK com a lista ordenada por ID.

**Linha 44-48:** `buscarPorId`  
**Linha 45:** `@GetMapping("/{id}")` — `GET /api/usuarios/{id}`.  
**Linha 47:** Busca no serviço e devolve 200 OK (inclui inativos).

**Linha 50-54:** `atualizar`  
**Linha 51:** `@PutMapping("/{id}")` — `PUT /api/usuarios/{id}`. Recebe `UsuarioUpdateRequest`.  
**Linha 52:** Chama `usuarioService.atualizar(id, request)`. Permite reativação (`ativo` obrigatório).  
**Linha 53:** Devolve 200 OK com dados atualizados.

**Linha 56-60:** `inativar` (DELETE)  
**Linha 57:** `@DeleteMapping("/{id}")` — `DELETE /api/usuarios/{id}`.  
**Linha 58:** Chama `usuarioService.inativar(id)`. Sempre inativação lógica.  
**Linha 59:** Devolve 204 No Content sem corpo.

**Linha 64:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoints:** 6 dos 7 do grupo Usuários (o 7º é o login, que está em `AuthController`).
- **RN-14:** Cadastro de usuário e login são públicos; todos os demais endpoints exigem JWT.
- **RN-09:** Usuários inativos continuam consultáveis por ID; listagens mostram ativos por padrão, aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** Usuários podem ser reativados pela atualização de `ativo`.
- **DELETE:** Sempre inativação lógica (nunca exclusão definitiva). Responder 204 sem corpo.
- **Corpo de resposta:** nunca expõe senha nem hash (`UsuarioDTO` não tem campo de senha).
- **Autenticação:** `POST /api/usuarios` é público; `GET /me`, `GET`, `GET por ID`, `PUT`, `DELETE` exigem JWT.
