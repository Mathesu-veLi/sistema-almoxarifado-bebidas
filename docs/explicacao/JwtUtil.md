# Explicação da classe `JwtUtil`

**Caminho:** `src/main/java/com/senai/bebidas/security/JwtUtil.java`  
**Pacote:** `com.senai.bebidas.security`  
**Tipo:** Utilitário de JWT — gera e interpreta tokens JWT  
**Camada:** Segurança

## Resumo para quem não sabe nada de código

Esta classe é a "ferramenta" que cria e interpreta os tokens JWT (JSON Web Tokens). Um token JWT é uma string assinada que identifica o usuário autenticado e tem data de expiração. Esta classe:

1. Lê a chave secreta da variável de ambiente `APP_JWT_SECRET` (exposta como `app.jwt.secret`) — nenhuma chave real fica versionada no repositório.
2. Gera um token contendo o login do usuário, data de criação e data de expiração.
3. Extrai o login de um token recebido.
4. Informa quantos segundos dura o token, para o `LoginResponse` devolver `expiraEm` de acordo com a configuração.

A chave secreta é obrigatória: se não estiver configurada, a aplicação não sobe (para evitar usar uma chave fraca ou improvisada).

---

## Explicação linha por linha (sem imports)

**Linha 19:** `@Component`  
Marca como componente gerenciado pelo Spring.

**Linha 22-23:**  
`@Value("${app.jwt.secret}")`  
`private String secret;`  
Lê a chave secreta JWT da propriedade `app.jwt.secret`, que é alimentada pela variável de ambiente `APP_JWT_SECRET`.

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

**Linha 66-68:** `public long getExpirationSeconds() {`  
Converte `app.jwt.expiration` de milissegundos para segundos. O `AuthController` usa esse valor no `expiraEm` da resposta de login, em vez de um número fixo.

**Linha 70-73:** `public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {`  
Método genérico que extrai qualquer dado (claim) do token. Extrai todas as reivindicações (`extractAllClaims`) e aplica a função de resolução informada.

**Linha 75-81:** `private Claims extractAllClaims(String token) {`  
Usa o parser JWT para verificar a assinatura com a chave secreta, parsear o token assinado e retornar o payload (reivindicações). Token inválido ou expirado lança exceção, capturada pelo `JwtAuthFilter`.

---

## Relação com o contrato da API e regras de negócio

- **Token expira em 3600 segundos** (conforme contrato), configurado em `app.jwt.expiration`.
- **Chave secreta:** vem de `APP_JWT_SECRET`, sem valor padrão versionado. O `application.properties` só define `app.jwt.secret=${APP_JWT_SECRET:}`; sem a variável, o `@PostConstruct` impede a inicialização.
- **RN-14:** Cadastro e login são públicos; demais endpoints exigem JWT (validado por este utilitário via `JwtAuthFilter`).
- **Corpo do erro de token inválido/expirado:** 401 com `"Autenticação necessária"` (tratado pelo `JwtAuthFilter`).
