# Explicação da classe `Usuario`

**Caminho:** `src/main/java/com/senai/bebidas/entity/Usuario.java`  
**Pacote:** `com.senai.bebidas.entity`  
**Tipo:** Entidade JPA — mapeia a tabela `usuarios` do banco de dados  
**Camada:** Entidade (persistência)

## Resumo para quem não sabe nada de código

Esta classe representa um usuário do sistema no banco de dados. Cada atributo corresponde a uma coluna da tabela `usuarios`. **Importante: a senha é armazenada como hash (texto irrecuperável), nunca em texto puro.** O campo se chama `senha_hash`. O usuário começa ativo por padrão. Usuários inativos não podem autenticar (RN-14 / UserDetailsImpl).

---

## Explicação linha por linha (sem imports)

**Linha 13:** `@Entity`  
Diz ao Hibernate que esta classe é uma entidade JPA.

**Linha 14:** `@Table(name = "usuarios")`  
Define o nome da tabela no banco: `usuarios`.

**Linha 15-17:** **Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 18:** `public class Usuario {`  
Declara a classe.

**Linha 20-23:**  
`@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, `@Column(name = "id")`  
Chave primária auto-incremento.  
`private Long id;` — ID do usuário.

**Linha 25-26:**  
`@Column(name = "nome", nullable = false, length = 150)`  
`private String nome;` — Nome completo do usuário.

**Linha 28-29:**  
`@Column(name = "login", nullable = false, length = 50, unique = true)`  
`private String login;` — Nome de usuário para login. Único (não pode repetir), máximo 50 caracteres.

**Linha 31-32:**  
`@Column(name = "senha_hash", nullable = false, length = 255)`  
`private String senhaHash;` — Hash da senha (BCrypt). Nunca armazena a senha em texto puro.

**Linha 34-35:**  
`@Column(name = "ativo", nullable = false)`  
`private boolean ativo = true;` — Ativo por padrão. Usuário inativo não pode autenticar.

**Linha 36:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Tabela:** `usuarios`.
- **Colunas:** `id`, `nome`, `login`, `senha_hash`, `ativo`.
- **Login único:** `@Column(unique = true)` impede cadastro de login duplicado.
- **Senha em hash:** o campo `senha_hash` guarda o hash BCrypt, não a senha legível.
- **RN-09:** Usuários inativos continuam consultáveis por ID; listagens mostram ativos por padrão, aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** Pode ser reativado pelo PUT (campo `ativo`).
- **RN-14:** Cadastro e login são públicos; demais endpoints exigem JWT.
- **RN-15:** Todos os usuários autenticados têm as mesmas permissões; a senha nunca é devolvida.
- **DELETE:** Sempre inativação lógica (nunca exclui definitivamente).
