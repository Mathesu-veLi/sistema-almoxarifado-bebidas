# Explicação da classe `JwtUtil`

**Caminho:** `src/main/java/com/senai/bebidas/security/JwtUtil.java`  
**Pacote:** `com.senai.bebidas.security`  
**Tipo:** Utilitário de JWT — gera, valida e extrai informações de tokens JWT  
**Camada:** Segurança

## Resumo para quem não sabe nada de código

Esta classe é a "ferramenta" que cria e valida os tokens JWT (JSON Web Tokens). Um token JWT é uma string assinada que identifica o usuário autenticado e tem data de expiração. Esta classe:

1. Lê a chave secreta da propriedade `app.jwt.secret` (configurada no `application.properties`) — nunca fica hardcodeada com um valor real no código.
2. Gera um token contendo o login do usuário, data de criação e data de expiração (3600 segundos = 1 hora).
3. Extrai o login de um token recebido.
4. Verifica se um token é válido e não expirou.

A chave secreta é obrigatória: se não estiver configurada, a aplicação não sobe (para evitar usar uma chave fraca ou improvisada).

---

## Explicação linha por linha (sem imports)

**Linha 19:** `@Component`  
Marca como componente gerenciado pelo Spring.

**Linha 22-23:**  
`@Value("${app.jwt.secret}")`  
`private String secret;`  
Lê a chave secreta JWT da propriedade `app.jwt.secret` (configurada no `application.properties`).

**Linha 25-26:**  
`@Value("${app.jwt.expiration:3600000}")`  
`private Long expiration;`  
Lê o tempo de expiração em milissegundos. Padrão: 3600000 ms = 3600 segundos = 1 hora.

**Linha 32-39:** `void validarChaveConfigurada() {`  
`@PostConstruct` — Este método roda automaticamente após a criação do bean, antes da aplicação usar.  
Verifica se a chave secreta foi configurada. Se for nula ou em branco, lança exceção impedindo a aplicação de subir, com instrução para gerar uma chave Base64 de no mínimo 32 bytes (ex: `openssl rand -base64 48`).

**Linha 45-51:** `private SecretKey getSignInKey() {`  
Tenta decodificar a chave secreta como Base64 para criar a chave de assinatura. Se a chave não for Base64 válida, usa os bytes UTF-8 da string como fallback (para não derrubar o login). Retorna uma `SecretKey` usada para assinar e verificar tokens.

**Linha 53-60:** `public String generateToken(UserDetails userDetails) {`  
Gera um token JWT contendo:
- `setSubject`: o login do usuário (sujeito do token).
- `setIssuedAt`: data/hora de emissão (agora).
- `setExpiration`: data/hora de expiração (agora + tempo configurado).
- `signWith`: assina com a chave secreta.
- `compact`: gera a string final do token.

**Linha 62-64:** `public String extractUsername(String token) {`  
Extrai o login (subject) de um token usando `extractClaim`.

**Linha 66-68:** `public Date extractExpiration(String token) {`  
Extrai a data de expiração do token.

**Linha 70-73:** `public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {`  
Método genérico que extrai qualquer dado (claim) do token. Extrai todas as reivindicações (`extractAllClaims`) e aplica a função de resolução informada.

**Linha 75-81:** `private Claims extractAllClaims(String token) {`  
Usa o parser JWT para verificar a assinatura com a chave secreta, parsear o token assinado e retornar o payload (reivindicações).

**Linha 83-86:** `public boolean isTokenValid(String token, UserDetails userDetails) {`  
Verifica se o token é válido: o login extraído deve coincidir com o login do `UserDetails` e o token não pode estar expirado.

**Linha 88-90:** `private boolean isTokenExpired(String token) {`  
Retorna `true` se a data de expiração do token for anterior à data/hora atual (ou seja, já expirou).

---

## Relação com o contrato da API e regras de negócio

- **Token expira em 3600 segundos** (conforme contrato e AGENTS.md).
- **Chave secreta:** configurada em `app.jwt.secret` no `application.properties` (valor de exemplo versionado; trocar por uma chave real antes de usar em produção). Nunca versionar uma chave real no Git.
- **RN-14:** Cadastro e login são públicos; demais endpoints exigem JWT (validado por este utilitário via `JwtAuthFilter`).
- **Corpo do erro de token inválido/expirado:** 401 com `"Autenticação necessária"` (tratado pelo `JwtAuthFilter`).
