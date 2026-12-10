# Explicação da classe `UsuarioService`

**Caminho:** `src/main/java/com/senai/bebidas/service/UsuarioService.java`  
**Pacote:** `com.senai.bebidas.service`  
**Tipo:** Service (regras de negócio) — gerencia cadastro, consulta, atualização e inativação de usuários  
**Camada:** Service

## Resumo para quem não sabe nada de código

Este serviço contém as regras de negócio dos usuários do sistema. Ele:

1. **Cadastra** um usuário (endpoint público), verificando se o login já não está em uso, hasheando a senha com BCrypt e definindo o usuário como ativo (o contrato cria o usuário sempre ativo).
2. **Busca por ID** um usuário (inclui inativos).
3. **Busca por login** um usuário (método auxiliar de consulta; a autenticação usa `UserDetailsServiceImpl` diretamente).
4. **Lista** usuários, aceitando filtro por situação ativa (`?ativo=true|false|todos`).
5. **Atualiza** um usuário, verificando se o novo login não conflita com outro já cadastrado e exigindo o campo `ativo` (permite reativação).
6. **Inativa** um usuário (DELETE): sempre inativação lógica (`ativo = false`), nunca exclui definitivamente.
7. Converte entidades `Usuario` em DTOs `UsuarioDTO` (que **não** expõem a senha).

---

## Explicação linha por linha (sem imports)

**Linha 18:** `@Service`  
Marca a classe como serviço gerenciado pelo Spring.

**Linha 21-22:**  
`private final UsuarioRepository usuarioRepository;`  
`private final PasswordEncoder passwordEncoder;`  
Injeta o repositório de usuários e o codificador BCrypt (configurado no `SecurityConfig`).

**Linha 24-27:** Construtor escrito manualmente (sem Lombok), que injeta os dois campos.

**Linha 29-41:** `cadastrar`  
- **Linha 31-33:** `if (usuarioRepository.existsByLogin(request.getLogin()))` — Se já existe usuário com este login, lança `AlreadyExistsException("Login já cadastrado")` (409).
- **Linha 34-38:** Cria um novo `Usuario` pelo construtor da entidade `new Usuario(nome, login, senhaHasheada)`. O construtor já define `ativo = true` (contrato: usuário criado sempre ativo) e o hash vem de `passwordEncoder.encode(request.getSenha())`.
- **Linha 39-40:** Salva no banco e devolve o DTO (sem senha).

**Linha 43-48:** `buscarPorId`  
Busca o usuário pelo ID com `orElseThrow(() -> new NotFoundIdException("Usuário não encontrado"))` (404). Converte para DTO e devolve. Inativos também são retornados por ID.

**Linha 50-55:** `buscarPorLogin`  
Busca o usuário pelo login no banco. Se não encontrar, lança `NotFoundIdException("Usuário não encontrado")` (404). Converte para DTO e devolve. É um método auxiliar de consulta; os controllers atuais não o chamam (o login usa `UserDetailsServiceImpl` e o `GET /me` usa `buscarPorId`).

**Linha 57-70:** `listar`  
- **Linha 59:** `Boolean filtro = FiltroAtivo.interpretar(ativo);` — Valida e interpreta o parâmetro `?ativo` (ausente = apenas ativos; `todos` = sem filtro; valor inválido gera 400).
- **Linha 61-67:** Se null, busca todos; se true, ativos; se false, inativos. Converte para DTOs e devolve.
- **Linha 68:** `usuarios.sort(Comparator.comparing(Usuario::getId));` — Ordena por ID crescente.

**Linha 72-78:** `inativar`  
- **Linha 74-75:** Busca o usuário pelo ID (404 se não existir).
- **Linha 76-77:** Define `setAtivo(false)` e salva. Sempre inativação lógica, nunca exclui definitivamente (contrato).
- Responde 204 sem corpo (tratado no controller).

**Linha 80-92:** `atualizar` (recebe `UsuarioUpdateRequest`)  
- **Linha 82-83:** Busca o usuário pelo ID (404 se não existir).
- **Linha 84-86:** Se o login mudou e já existe outro usuário com esse login, lança `AlreadyExistsException("Login já cadastrado")` (409).
- **Linha 87-91:** Atualiza nome, login e ativo (a classe exige o campo ativo); salva; converte para DTO; devolve. Permite reativação.

**Linha 94-96:** `private UsuarioDTO toDTO(Usuario u)`  
Converte entidade `Usuario` em `UsuarioDTO` (ID, nome, login, ativo). **Não expõe a senha.**

**Linha 97:** `}`  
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
