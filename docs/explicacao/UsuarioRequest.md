# Explicação da classe `UsuarioRequest`

**Caminho:** `src/main/java/com/senai/bebidas/dto/UsuarioRequest.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO de entrada (Request) — dados que o cliente envia para criar um usuário  
**Usado em:** `POST /api/usuarios` (público)

## Resumo para quem não sabe nada de código

Este é o "formulário de cadastro de usuário" que o front-end envia quando quer criar um novo usuário no sistema. Contém nome, login e senha. O nome e login são obrigatórios; a senha é obrigatória e deve ter no mínimo 8 caracteres. Há também um campo `ativo`, mas ele é ignorado no cadastro (o contrato cria o usuário sempre ativo). Se algum campo obrigatório faltar ou a senha for muito curta, a API devolve erro 400.

---

## Explicação linha por linha (sem imports)

**Linha 9-11:** **Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 12:** `public class UsuarioRequest {`  
Declara a classe.

**Linha 14-15:**  
`@NotBlank(message = "O campo nome é obrigatório")`  
`private String nome;`  
O campo nome é obrigatório e não pode ser branco.

**Linha 17-18:**  
`@NotBlank(message = "O campo login é obrigatório")`  
`private String login;`  
O campo login é obrigatório e não pode ser branco.

**Linha 20-22:**  
`@NotBlank(message = "O campo senha é obrigatório")`  
`@Size(min = 8, message = "A senha deve ter no mínimo 8 caracteres")`  
`private String senha;`  
A senha é obrigatória e deve ter no mínimo 8 caracteres (segurança básica).

**Linha 24-25:**  
`private Boolean ativo;`  
Campo ignorado no cadastro: o contrato cria o usuário sempre ativo. O serviço define `ativo = true` independentemente do que vier aqui.

**Linha 26:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Campos JSON de entrada:** `nome`, `login`, `senha` (e `ativo`, ignorado).
- **Endpoint:** `POST /api/usuarios` (público, não exige JWT — RN-14).
- **Validação:** Nome, login e senha obrigatórios; senha mínima 8 caracteres.
- **Senha hasheada:** o serviço (`UsuarioService`) guarda o hash (BCrypt), nunca a senha em texto puro.
- **Usuário criado sempre ativo:** conforme contrato, o cadastro inicializa `ativo = true`.
