# Explicação da classe `AuthController`

**Caminho:** `src/main/java/com/senai/bebidas/controller/AuthController.java`  
**Pacote:** `com.senai.bebidas.controller`  
**Camada:** Controller  
**Endpoint:** `POST /api/auth/login` (público — não precisa de JWT)

## Resumo para quem não sabe nada de código

Este controller é responsável pelo login do usuário. É um dos dois únicos endpoints públicos da API (o outro é o cadastro de usuário, `POST /api/usuarios`). O cliente envia login e senha; o controller verifica se estão corretos. Se sim, gera um token JWT e devolve ao cliente. Se não, devolve erro `401 Unauthorized` com mensagem padronizada. O tempo de expiração vem de `app.jwt.expiration` (padrão: 3600 segundos = 1 hora).

---

## Explicação linha por linha (sem imports)

**Linha 19:** `@RestController`  
Classe controller REST que devolve JSON.

**Linha 20:** `@RequestMapping("/api/auth")`  
Caminho base: `/api/auth`. O endpoint completo fica `/api/auth/login`.

**Linha 21:** `public class AuthController {`  
Declara a classe.

**Linha 23:** `private final AuthenticationManager authenticationManager;`  
Componente do Spring Security que autentica o usuário (verifica login e senha).

**Linha 24:** `private final JwtUtil jwtUtil;`  
Utilitário que gera e valida tokens JWT.

**Linha 25:** `private final UserDetailsServiceImpl userDetailsService;`  
Serviço que carrega os dados do usuário no banco pelo login.

**Linha 27-31:** Construtor escrito manualmente (sem Lombok), que injeta os três campos.

**Linha 33:** `@PostMapping("/login")`  
Mapeia requisições `POST` para `/api/auth/login`.

**Linha 34:** `public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {`  
Recebe o corpo da requisição (login e senha) validado (`@Valid`) e devolve uma resposta genérica (`ResponseEntity<?>`).

**Linha 35:** `try {`  
Inicia um bloco para capturar exceções de autenticação.

**Linha 36-37:** `authenticationManager.authenticate(...)`  
Cria um objeto de autenticação com login e senha e pede ao `AuthenticationManager` para validar. Se login ou senha estiverem errados, lança `AuthenticationException`.

**Linha 38:** `catch (AuthenticationException e) {`  
Se a autenticação falhar, cai aqui.

**Linha 39:** Comentário explicando que credenciais inválidas ou usuário inativo resultam em 401 com corpo do contrato.

**Linha 40-43:**  
Cria um `MensagemErroDTO` com:
- `status`: 401 (`HttpStatus.UNAUTHORIZED.value()`)
- `mensagem`: "Credenciais inválidas"
- `timestamp`: data/hora atual em ISO 8601 (`OffsetDateTime.now().toString()`)

**Linha 44:** `return new ResponseEntity<>(erro, HttpStatus.UNAUTHORIZED);`  
Devolve resposta HTTP 401 com o corpo do erro.

**Linha 46:** `final UserDetails userDetails = userDetailsService.loadUserByUsername(request.getLogin());`  
Se a autenticação deu certo, carrega os dados completos do usuário pelo login.

**Linha 47:** `final String jwt = jwtUtil.generateToken(userDetails);`  
Gera o token JWT assinado, contendo o login do usuário e data de expiração.

**Linha 48:** `return ResponseEntity.ok(new LoginResponse(jwt, "Bearer", jwtUtil.getExpirationSeconds()));`  
Devolve resposta 200 OK com o DTO de resposta de login contendo o token, o tipo ("Bearer") e o tempo de expiração em segundos, obtido da configuração `app.jwt.expiration` (padrão: 3600 segundos).

**Linha 49:** `}`  
Fecha o método.

**Linha 50:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoint:** `POST /api/auth/login` (público, não exige JWT)
- **RN-14:** Cadastro de usuário e login são públicos; todos os demais endpoints exigem JWT.
- **Token expira em 3600 segundos por padrão** (`app.jwt.expiration=3600000`; o contrato usa 1 hora).
- **401:** Credenciais inválidas → `"Credenciais inválidas"`.
- **Corpo de erro:** segue `{ "status": 401, "mensagem": "...", "timestamp": "..." }`.
