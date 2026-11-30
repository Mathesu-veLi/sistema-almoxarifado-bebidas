# Explicação da classe `UsuarioService`

**Caminho:** `src/main/java/com/senai/bebidas/service/UsuarioService.java`  
**Pacote:** `com.senai.bebidas.service`  
**Tipo:** Service (regras de negócio) — gerencia cadastro, consulta, atualização e inativação de usuários  
**Camada:** Service

## Resumo para quem não sabe nada de código

Este serviço contém as regras de negócio dos usuários do sistema. Ele:

1. **Cadastra** um usuário (endpoint público), verificando se o login já não está em uso, hasheando a senha com BCrypt e definindo o usuário como ativo (o contrato cria o usuário sempre ativo).
2. **Busca por ID** um usuário (inclui inativos).
3. **Busca por login** um usuário (usado na autenticação JWT e no endpoint `GET /me`).
4. **Lista** usuários, aceitando filtro por situação ativa (`?ativo=true|false|todos`).
5. **Atualiza** um usuário, verificando se o novo login não conflita com outro já cadastrado e exigindo o campo `ativo` (permite reativação).
6. **Inativa** um usuário (DELETE): sempre inativação lógica (`ativo = false`), nunca exclui definitivamente.
7. Converte entidades `Usuario` em DTOs `UsuarioDTO` (que **não** expõem a senha).

---

## Explicação linha por linha (sem imports)

**Linha 21-24:** `@Service`, `@RequiredArgsConstructor`  
Injeta `UsuarioRepository` e `PasswordEncoder` (BCrypt).

**Linha 26-38:** `@Transactional public UsuarioDTO cadastrar(UsuarioRequest request) {`  
- **Linha 28-30:** `if (usuarioRepository.existsByLogin(request.getLogin()))` — Se já existe usuário com este login, lança `BusinessException("Login já cadastrado")` (409).
- **Linha 31-36:** Cria um novo `Usuario`, preenche nome, login, hashea a senha (`passwordEncoder.encode(request.getSenha())`), define `ativo = true` (contrato: usuário criado sempre ativo), salva e devolve o DTO (sem senha).

**Linha 40-45:** `@Transactional(readOnly = true) public UsuarioDTO buscarPorId(Long id) {`  
Busca o usuário pelo ID (404 se não existir). Converte para DTO e devolve. Inativos também são retornados por ID.

**Linha 47-52:** `@Transactional(readOnly = true) public UsuarioDTO buscarPorLogin(String login) {`  
Busca o usuário pelo login no banco. Se não encontrar, lança `EntityNotFoundException("Usuário não encontrado")` (404). Converte para DTO e devolve. Usado pelo `AuthController` (login) e `UsuarioController.me`.

**Linha 54-67:** `@Transactional(readOnly = true) public List<UsuarioDTO> listar(String ativo) {`  
- **Linha 56-57:** `FiltroAtivo.interpretar(ativo);` — Valida o parâmetro `?ativo` (chamada redundante, só valida).
- **Linha 57:** `Boolean filtro = FiltroAtivo.interpretar(ativo);` — Interpreta o filtro.
- **Linha 59-66:** Se null, busca todos; se true, ativos; se false, inativos. Converte para DTOs e devolve.

**Linha 69-84:** `@Transactional public UsuarioDTO atualizar(Long id, UsuarioRequest request) {`  
- Busca o usuário pelo ID (404 se não existir).
- **Linha 73-75:** Se o login mudou e já existe outro usuário com esse login, lança `BusinessException("Login já cadastrado")` (409).
- **Linha 76-78:** Se `ativo` for null, lança `ValidationException("O campo ativo é obrigatório")` (400).
- **Linha 79-83:** Atualiza nome, login e ativo; salva; converte para DTO; devolve. Permite reativação.

**Linha 86-92:** `@Transactional public void inativar(Long id) {`  
- Busca o usuário pelo ID (404 se não existir).
- **Linha 90-91:** Define `ativo = false` e salva. Sempre inativação lógica, nunca exclui definitivamente (contrato).
- Responde 204 sem corpo (tratado no controller).

**Linha 94-106:** `@Transactional public UsuarioDTO atualizar(Long id, UsuarioUpdateRequest request) {`  
- Busca o usuário pelo ID (404 se não existir).
- **Linha 98-100:** Se o login mudou e já existe outro usuário com esse login, lança `BusinessException("Login já cadastrado")` (409).
- **Linha 101-105:** Atualiza nome, login e ativo (via `UsuarioUpdateRequest`); salva; converte para DTO; devolve. Permite reativação.

**Linha 108-110:** `private UsuarioDTO toDTO(Usuario u) {`  
Converte entidade `Usuario` em `UsuarioDTO` (ID, nome, login, ativo). **Não expõe a senha.**

**Linha 111:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoints:** 6 do grupo Usuários (POST cadastrar — público, GET /me, GET lista, GET por ID, PUT, DELETE inativar).
- **RN-14:** Cadastro de usuário é público (`POST /api/usuarios`); todos os demais exigem JWT.
- **RN-09:** Usuários inativos continuam consultáveis por ID; listagens mostram ativos por padrão, aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** Pode ser reativado pelo PUT (campo `ativo` obrigatório).
- **DELETE:** Sempre inativação lógica (nunca exclui definitivamente). Responder 204 sem corpo.
- **Senha nunca é devolvida:** `UsuarioDTO` não tem campo de senha; a senha é hasheada com BCrypt antes de salvar.
- **RN-15:** Todos os usuários autenticados têm as mesmas permissões.
- **Erros:** 400 (ativo obrigatório), 404 (não encontrado), 409 (login duplicado).
