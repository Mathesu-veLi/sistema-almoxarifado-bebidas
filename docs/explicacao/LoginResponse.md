# Explicação da classe `LoginResponse`

**Caminho:** `src/main/java/com/senai/bebidas/dto/LoginResponse.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO de resposta (Response) — dados que o servidor devolve após o login  
**Usado em:** `POST /api/auth/login`

## Resumo para quem não sabe nada de código

Este é o "comprovante de login" que a API devolve quando o usuário se autentica com sucesso. Contém o token JWT (a "chave" de acesso), o tipo do token ("Bearer") e o tempo de expiração em segundos (3600 = 1 hora). O front-end deve guardar esse token e enviá-lo em todas as requisições futuras no cabeçalho `Authorization: Bearer <token>`.

---

## Explicação linha por linha (sem imports)

**Linha 8-11:** **Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 12:** `public class LoginResponse {`  
Declara a classe.

**Linha 14:** `private String token;`  
O token JWT assinado que identifica o usuário autenticado.

**Linha 15:** `private String tipo = "Bearer";`  
Tipo do token. Sempre "Bearer". Padrão do contrato.

**Linha 16:** `private Long expiraEm = 3600L;`  
Tempo de expiração do token em segundos. 3600 segundos = 1 hora. Depois disso, o cliente precisa fazer login novamente.

**Linha 17:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoint:** `POST /api/auth/login` devolve este DTO com status 200.
- **Campos JSON de saída:** `token`, `tipo`, `expiraEm`.
- **Token expira em 3600 segundos** (conforme contrato e AGENTS.md).
- **O token deve ser enviado** em todas as requisições protegidas no cabeçalho `Authorization: Bearer <token>`.
