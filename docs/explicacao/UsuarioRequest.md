# Explicação da classe `UsuarioRequest`

**Caminho:** `src/main/java/com/senai/bebidas/dto/UsuarioRequest.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO de entrada (Request) — dados que o cliente envia para criar um usuário  
**Usado em:** `POST /api/usuarios` (público)

## Resumo para quem não sabe nada de código

Este é o "formulário de cadastro de usuário" que o front-end envia quando quer criar um novo usuário no sistema. Contém nome, login e senha. O nome e login são obrigatórios; a senha é obrigatória e deve ter no mínimo 8 caracteres. Se algum campo obrigatório faltar ou a senha for muito curta, a API devolve erro 400. O cadastro não recebe `ativo`: o serviço cria o usuário sempre ativo.

---

## Explicação linha por linha (sem imports)

**Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 6:** `public class UsuarioRequest {`  
Declara a classe.

**Linha 8-10:**  
`@NotBlank(message = "O campo nome é obrigatório")`  
`@Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")`  
`private String nome;`  
O campo nome é obrigatório, não pode ser branco e tem no máximo 150 caracteres.

**Linha 12-14:**  
`@NotBlank(message = "O campo login é obrigatório")`  
`@Size(max = 50, message = "O login deve ter no máximo 50 caracteres")`  
`private String login;`  
O campo login é obrigatório, não pode ser branco e tem no máximo 50 caracteres.

**Linha 16-18:**  
`@NotBlank(message = "O campo senha é obrigatório")`  
`@Size(min = 8, message = "A senha deve ter no mínimo 8 caracteres")`  
`private String senha;`  
A senha é obrigatória e deve ter no mínimo 8 caracteres (segurança básica).

**Linha 20-45:** Construtores, getters e setters escritos manualmente, sem Lombok.

**Linha 46:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Campos JSON de entrada:** `nome`, `login`, `senha`.
- **Endpoint:** `POST /api/usuarios` (público, não exige JWT — RN-14).
- **Validação:** Nome, login e senha obrigatórios; nome até 150 caracteres, login até 50 caracteres e senha mínima de 8 caracteres.
- **Senha hasheada:** o serviço (`UsuarioService`) guarda o hash (BCrypt), nunca a senha em texto puro.
- **Usuário criado sempre ativo:** conforme contrato, o cadastro inicializa `ativo = true`.
