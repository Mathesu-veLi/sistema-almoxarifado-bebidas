# Explicação da classe `LoginResponse`

**Caminho:** `src/main/java/com/senai/bebidas/dto/LoginResponse.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO de resposta (Response) — dados que o servidor devolve após o login  
**Usado em:** `POST /api/auth/login`

## Resumo para quem não sabe nada de código

Este é o "comprovante de login" que a API devolve quando o usuário se autentica com sucesso. Contém o token JWT (a "chave" de acesso), o tipo do token ("Bearer") e o tempo de expiração em segundos (por padrão 3600 = 1 hora, conforme `app.jwt.expiration`). O front-end deve guardar esse token e enviá-lo em todas as requisições futuras no cabeçalho `Authorization: Bearer <token>`.

---

## Explicação linha por linha (sem imports)

**Linha 3:** `public class LoginResponse {`  
Declara a classe.

**Linha 5:** `private String token;`  
O token JWT assinado que identifica o usuário autenticado.

**Linha 6:** `private String tipo = "Bearer";`  
Tipo do token. Sempre "Bearer". Padrão do contrato.

**Linha 7:** `private Long expiraEm;`  
Tempo de expiração do token em segundos. O valor é preenchido pelo `AuthController` com `jwtUtil.getExpirationSeconds()`, derivado de `app.jwt.expiration` (padrão: 3600 segundos). Depois disso, o cliente precisa fazer login novamente.

**Linha 9-10:** Construtor padrão (sem argumentos), usado pelo Jackson.

**Linha 12-16:** Construtor que recebe token, tipo e tempo de expiração.

**Linha 18-40:** Getters e setters escritos manualmente, sem Lombok.

**Linha 41:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoint:** `POST /api/auth/login` devolve este DTO com status 200.
- **Campos JSON de saída:** `token`, `tipo`, `expiraEm`.
- **Token expira em 3600 segundos por padrão** (`app.jwt.expiration=3600000`). O valor devolvido em `expiraEm` é calculado por `JwtUtil.getExpirationSeconds()`.
- **O token deve ser enviado** em todas as requisições protegidas no cabeçalho `Authorization: Bearer <token>`.
