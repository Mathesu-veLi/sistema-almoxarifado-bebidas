# Explicação da classe `LoginRequest`

**Caminho:** `src/main/java/com/senai/bebidas/dto/LoginRequest.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO de entrada (Request) — dados que o cliente envia para fazer login  
**Usado em:** `POST /api/auth/login`

## Resumo para quem não sabe nada de código

Este é o "formulário de login" que o front-end envia quando o usuário quer se autenticar. Contém apenas dois campos: login (nome de usuário) e senha. Ambos são obrigatórios (não podem ser vazios). Se algum estiver faltando, a API devolve erro 400; se as credenciais estiverem erradas, devolve 401.

---

## Explicação linha por linha (sem imports)

**Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 5:** `public class LoginRequest {`  
Declara a classe.

**Linha 7-8:**  
`@NotBlank(message = "O campo login é obrigatório")`  
`private String login;`  
O campo login (nome de usuário) é obrigatório e não pode ser branco.

**Linha 10-11:**  
`@NotBlank(message = "O campo senha é obrigatório")`  
`private String senha;`  
O campo senha é obrigatório e não pode ser branco.

**Linha 31:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoint:** `POST /api/auth/login` (público, não exige JWT).
- **Campos JSON de entrada:** `login`, `senha`.
- **RN-14:** Login é público.
- **Se login ou senha estiverem errados:** `AuthController` devolve 401 com "Credenciais inválidas".
- **A senha nunca é devolvida** em nenhuma resposta da API (não há campo de senha nos DTOs de resposta).
