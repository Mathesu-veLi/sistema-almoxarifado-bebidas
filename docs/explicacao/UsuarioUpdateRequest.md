# Explicação da classe `UsuarioUpdateRequest`

**Caminho:** `src/main/java/com/senai/bebidas/dto/UsuarioUpdateRequest.java`  
**Pacote:** `com.senai.bebidas/dto`  
**Tipo:** DTO de entrada (Request) — dados que o cliente envia para atualizar um usuário  
**Usado em:** `PUT /api/usuarios/{id}`

## Resumo para quem não sabe nada de código

Este é o "formulário de atualização de usuário" que o front-end envia para alterar os dados de um usuário existente. Contém nome, login e se está ativo. Todos os três campos são obrigatórios no PUT (conforme contrato). O campo `ativo` permite reativar um usuário que foi inativado. Não há campo de senha aqui (a senha não pode ser alterada por este endpoint). Se algum campo faltar, a API devolve erro 400.

---

## Explicação linha por linha (sem imports)

**Linha 9-11:** **Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 12:** `public class UsuarioUpdateRequest {`  
Declara a classe.

**Linha 14-15:**  
`@NotBlank(message = "O campo nome é obrigatório")`  
`private String nome;`  
O campo nome é obrigatório e não pode ser branco.

**Linha 17-18:**  
`@NotBlank(message = "O campo login é obrigatório")`  
`private String login;`  
O campo login é obrigatório e não pode ser branco.

**Linha 21-22:**  
`@NotNull(message = "O campo ativo é obrigatório")`  
`private Boolean ativo;`  
O campo `ativo` é obrigatório no PUT. Comentário lembra que ele permite reativação quando true.

**Linha 23:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Campos JSON de entrada:** `nome`, `login`, `ativo`.
- **Endpoint:** `PUT /api/usuarios/{id}` (exige JWT).
- **RN-10:** O campo `ativo` permite reativar um usuário inativado.
- **RN-14:** Todos os endpoints de usuário exceto cadastro exigem JWT.
- **Não há alteração de senha:** este endpoint não recebe senha (a senha não é alterada por aqui).
