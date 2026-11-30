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

**Linha 18-24:** Declaração da classe com `@RestController`, `@RequestMapping("/api/usuarios")`, `@RequiredArgsConstructor`.  
Campos injetados: `UsuarioService usuarioService`, `JwtUtil jwtUtil`.

**Linha 26-30:** `cadastrar` (público)  
**Linha 27:** `@PostMapping` — `POST /api/usuarios` (não exige JWT).  
**Linha 28:** Chama `usuarioService.cadastrar(request)`. A senha é hasheada no serviço.  
**Linha 29:** Devolve 201 Created com o DTO do usuário (sem senha).

**Linha 32-38:** `me` (quem sou eu)  
**Linha 33:** `@GetMapping("/me")` — `GET /api/usuarios/me`. Recebe cabeçalho `Authorization`.  
**Linha 34:** `authorization.substring("Bearer ".length())` — extrai o token do cabeçalho.  
**Linha 35:** `jwtUtil.extractUsername(token)` — extrai o login do token.  
**Linha 36:** `usuarioService.buscarPorLogin(login)` — busca os dados do usuário pelo login.  
**Linha 37:** Devolve 200 OK com os dados do usuário autenticado.

**Linha 40-45:** `listar`  
**Linha 41:** `@GetMapping` — `GET /api/usuarios`.  
**Linha 42:** `FiltroAtivo.interpretar(ativo);` — valida o parâmetro opcional `?ativo`.  
**Linha 43:** Chama `usuarioService.listar(ativo)`.  
**Linha 44:** Devolve 200 OK com a lista.

**Linha 47-51:** `buscarPorId`  
**Linha 48:** `@GetMapping("/{id}")` — `GET /api/usuarios/{id}`.  
**Linha 50:** Busca no serviço e devolve 200 OK (inclui inativos).

**Linha 53-57:** `atualizar`  
**Linha 54:** `@PutMapping("/{id}")` — `PUT /api/usuarios/{id}`. Recebe `UsuarioUpdateRequest`.  
**Linha 55:** Chama `usuarioService.atualizar(id, request)`. Permite reativação (`ativo` obrigatório).  
**Linha 56:** Devolve 200 OK com dados atualizados.

**Linha 59-63:** `inativar` (DELETE)  
**Linha 60:** `@DeleteMapping("/{id}")` — `DELETE /api/usuarios/{id}`.  
**Linha 61:** Chama `usuarioService.inativar(id)`. Sempre inativação lógica.  
**Linha 62:** Devolve 204 No Content sem corpo.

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
