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

**Linha 21-22:** `@Service` e construtor escrito manualmente (sem Lombok).
Marca a classe como serviço e gera o construtor com os campos `final`.

**Linha 25-26:**  
`private final UsuarioRepository usuarioRepository;`  
`private final PasswordEncoder passwordEncoder;`  
Injeta o repositório de usuários e o codificador BCrypt (configurado no `SecurityConfig`).

**Linha 28-40:** `@Transactional public UsuarioDTO cadastrar(UsuarioRequest request) {`  
- **Linha 30-32:** `if (usuarioRepository.existsByLogin(request.getLogin()))` — Se já existe usuário com este login, lança `AlreadyExistsException("Login já cadastrado")` (409).
- **Linha 33-37:** Cria um novo `Usuario` pelo construtor da entidade `new Usuario(nome, login, senhaHasheada)`. O construtor já define `ativo = true` (contrato: usuário criado sempre ativo) e o hash vem de `passwordEncoder.encode(request.getSenha())`.
- **Linha 38-39:** Salva no banco e devolve o DTO (sem senha).

**Linha 42-47:** `@Transactional(readOnly = true) public UsuarioDTO buscarPorId(Long id) {`  
Busca o usuário pelo ID com `orElseThrow(() -> new NotFoundIdException("Usuário não encontrado"))` (404). Converte para DTO e devolve. Inativos também são retornados por ID.

**Linha 49-54:** `@Transactional(readOnly = true) public UsuarioDTO buscarPorLogin(String login) {`  
Busca o usuário pelo login no banco. Se não encontrar, lança `NotFoundIdException("Usuário não encontrado")` (404). Converte para DTO e devolve. Usado pelo `AuthController` (login) e `UsuarioController.me`.

**Linha 56-69:** `@Transactional(readOnly = true) public List<UsuarioDTO> listar(String ativo) {`  
- **Linha 58-59:** `FiltroAtivo.interpretar(ativo);` — Valida o parâmetro `?ativo` (chamada redundante, só valida) e depois guarda o resultado em `Boolean filtro`.
- **Linha 61-67:** Se null, busca todos; se true, ativos; se false, inativos. Converte para DTOs e devolve.

**Linha 71-86:** `@Transactional public UsuarioDTO atualizar(Long id, UsuarioRequest request) {`  
- Busca o usuário pelo ID (404 se não existir).
- **Linha 75-77:** Se o login mudou e já existe outro usuário com esse login, lança `AlreadyExistsException("Login já cadastrado")` (409).
- **Linha 78-80:** Se `ativo` for null, lança `ValidationException("O campo ativo é obrigatório")` (400).
- **Linha 81-85:** Atualiza nome, login e ativo; salva; converte para DTO; devolve. Permite reativação.

**Linha 88-94:** `@Transactional public void inativar(Long id) {`  
- Busca o usuário pelo ID (404 se não existir).
- **Linha 92-93:** Define `ativo = false` e salva. Sempre inativação lógica, nunca exclui definitivamente (contrato).
- Responde 204 sem corpo (tratado no controller).

**Linha 96-108:** `@Transactional public UsuarioDTO atualizar(Long id, UsuarioUpdateRequest request) {`  
- Busca o usuário pelo ID (404 se não existir).
- **Linha 100-102:** Se o login mudou e já existe outro usuário com esse login, lança `AlreadyExistsException("Login já cadastrado")` (409).
- **Linha 103-107:** Atualiza nome, login e ativo (via `UsuarioUpdateRequest`); salva; converte para DTO; devolve. Permite reativação.

**Linha 110-112:** `private UsuarioDTO toDTO(Usuario u) {`  
Converte entidade `Usuario` em `UsuarioDTO` (ID, nome, login, ativo). **Não expõe a senha.**

**Linha 113:** `}`  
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
- **Erros:** 400 (ativo obrigatório), 404 (`NotFoundIdException` — não encontrado), 409 (`AlreadyExistsException` — login duplicado).
