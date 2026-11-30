# Explicação da classe `SecurityConfig`

**Caminho:** `src/main/java/com/senai/bebidas/security/SecurityConfig.java`  
**Pacote:** `com.senai.bebidas.security`  
**Tipo:** Configuração de segurança do Spring Security — define quais rotas são públicas, quais exigem JWT, e como a autenticação funciona  
**Camada:** Segurança

## Resumo para quem não sabe nada de código

Esta é a "central de segurança" da aplicação. Ela configura o Spring Security para:

1. Desabilitar CSRF (proteção de requisição cruzada) — não é necessária porque a API é stateless e usa JWT.
2. Usar sessões stateless (sem sessão no servidor) — cada requisição traz seu próprio token JWT.
3. Definir quais rotas são públicas (cadastro de usuário e login) e quais exigem autenticação (todas as demais).
4. Usar o ponto de entrada personalizado (`RestAuthenticationEntryPoint`) para respostas 401/403 no formato JSON do contrato.
5. Adicionar o filtro JWT (`JwtAuthFilter`) antes do filtro de autenticação do Spring Security.
6. Configurar o codificador de senha (BCrypt) e o provedor de autenticação.

---

## Explicação linha por linha (sem imports)

**Linha 18:** `@Configuration`  
Marca como classe de configuração do Spring.

**Linha 19:** `@EnableWebSecurity`  
Habilita a segurança web do Spring Security na aplicação.

**Linha 22-23:**  
`@Autowired private JwtAuthFilter jwtAuthFilter;`  
`@Autowired private RestAuthenticationEntryPoint restAuthenticationEntryPoint;`  
Injeta o filtro JWT e o ponto de entrada de autenticação personalizado.

**Linha 28-33:** `@Bean public DaoAuthenticationProvider authenticationProvider(...) {`  
Cria um provedor de autenticação baseado em `UserDetailsService` (busca o usuário no banco) e `PasswordEncoder` (verifica a senha com BCrypt). Usado para autenticar no login.

**Linha 36-38:** `@Bean public AuthenticationManager authenticationManager(...) {`  
Expõe o `AuthenticationManager` do Spring Security, usado pelo `AuthController` para autenticar login e senha.

**Linha 41-43:** `@Bean public PasswordEncoder passwordEncoder() {`  
`return new BCryptPasswordEncoder();`  
Configura o codificador de senhas como BCrypt. A senha é armazenada como hash irreversível no banco.

**Linha 46-61:** `@Bean public SecurityFilterChain filterChain(HttpSecurity http) {`  
Define a cadeia de filtros de segurança:
- **Linha 47:** `http.csrf(csrf -> csrf.disable())` — Desabilita CSRF (não necessário em API stateless com JWT).
- **Linha 48:** `.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))` — Não cria nem usa sessões HTTP. Cada requisição é independente e traz seu token JWT.
- **Linha 49-54:** `.authorizeHttpRequests(...)` — Define regras de acesso por rota:
  - `POST /api/usuarios` → `permitAll()` (público — cadastro de usuário).
  - `POST /api/auth/login` → `permitAll()` (público — login).
  - `anyRequest().authenticated()` — todas as demais requisições exigem autenticação (JWT).
- **Linha 56-59:** `.exceptionHandling(...)` — Configura o tratamento de exceções de segurança:
  - `authenticationEntryPoint(restAuthenticationEntryPoint)` — 401 com corpo JSON padronizado.
  - `accessDeniedHandler(restAuthenticationEntryPoint)` — 403 com corpo JSON padronizado.
- **Linha 60:** `http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)` — Adiciona o filtro JWT ANTES do filtro de autenticação do Spring, para validar o token antes de qualquer outra coisa.
- **Linha 61:** `return http.build();` — Constrói e retorna a configuração de segurança.

**Linha 62:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **RN-14:** Cadastro de usuário (`POST /api/usuarios`) e login (`POST /api/auth/login`) são públicos; todos os demais endpoints exigem JWT.
- **RN-15:** Todos os usuários autenticados têm as mesmas permissões (não há perfis diferentes).
- **Token expira em 3600 segundos** (configurado em `JwtUtil`, não aqui).
- **Senha com hash seguro:** BCrypt (configurado neste `SecurityConfig`).
- **Corpo do erro 401/403:** segue `{ "status": ..., "mensagem": "...", "timestamp": "..." }` via `RestAuthenticationEntryPoint`.
- **Stateless:** não há sessão no servidor; o estado da autenticação está no token JWT.
