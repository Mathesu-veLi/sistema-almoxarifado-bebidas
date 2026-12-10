# Explicação da classe `UserDetailsImpl`

**Caminho:** `src/main/java/com/senai/bebidas/security/UserDetailsImpl.java`  
**Pacote:** `com.senai.bebidas.security`  
**Tipo:** Implementação de `UserDetails` do Spring Security — adapta a entidade `Usuario` para o sistema de autenticação  
**Camada:** Segurança

## Resumo para quem não sabe nada de código

O Spring Security precisa de um objeto que implemente a interface `UserDetails` para saber quem é o usuário autenticado, qual é sua senha (para comparar no login) e se a conta está ativa/expirada/bloqueada. Esta classe é exatamente isso: um adaptador que pega uma entidade `Usuario` do banco e transforma em um `UserDetails` que o Spring Security entende. Ela contém o ID, login, senha (hash), se está ativo e as autoridades (papel) do usuário. Um usuário inativo não pode autenticar (`isEnabled()` retorna `false`).

---

## Explicação linha por linha (sem imports)

**Linha 13-14:** **Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 15:** `public class UserDetailsImpl implements UserDetails {`  
Declara a classe implementando `UserDetails` do Spring Security.

**Linha 17:** `private static final long serialVersionUID = 1L;`  
ID de serialização (padrão Java para classes que podem ser serializadas).

**Linha 19-23:**  
`private Long id;` — ID do usuário.  
`private String login;` — Nome de usuário.  
`private String senha;` — Hash da senha (senha_hash do banco).  
`private boolean ativo;` — Se a conta está ativa.  
`private Collection<? extends GrantedAuthority> authorities;` — Papéis/permissões do usuário (ex: ROLE_USUARIO).

**Linha 25-33:** `public static UserDetailsImpl build(Usuario usuario) {`  
Método factory estático que cria um `UserDetailsImpl` a partir de uma entidade `Usuario`:
- Cria a lista de autoridades com um único papel: `ROLE_USUARIO`.
- Retorna um novo `UserDetailsImpl` com ID, login, senha_hash, status ativo e autoridades do usuário.

**Linha 36-38:** `@Override public String getPassword() { return senha; }`  
Devolve a senha (hash). O Spring Security usa isso para comparar com a senha digitada no login.

**Linha 41-43:** `@Override public String getUsername() { return login; }`  
Devolve o login (usado como identificador principal).

**Linha 46-48:** `@Override public boolean isAccountNonExpired() { return true; }`  
A conta nunca expira (sempre verdadeiro).

**Linha 51-53:** `@Override public boolean isAccountNonLocked() { return true; }`  
A conta nunca é bloqueada (sempre verdadeiro).

**Linha 56-58:** `@Override public boolean isCredentialsNonExpired() { return true; }`  
As credenciais (senha) nunca expiram (sempre verdadeiro).

**Linha 61-64:** `@Override public boolean isEnabled() { return ativo; }`  
**Importante:** Devolve `ativo`. Se o usuário estiver inativo (`ativo = false`), este método retorna `false`, e o Spring Security impede a autenticação. Isso implementa a regra de que usuário inativo não pode logar.

**Linha 65:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **RN-14 / contrato:** Usuário inativo não pode autenticar (`isEnabled()` retorna `ativo`).
- **RN-15:** Todos os usuários autenticados têm as mesmas permissões (apenas `ROLE_USUARIO`).
- **Senha nunca é devolvida:** a senha (hash) é usada internamente pelo Spring Security para validar o login, mas não é exposta em nenhum DTO de resposta.
- **Usado por:** `UserDetailsServiceImpl` (converte `Usuario` para `UserDetails`) e `AuthController` (carrega o usuário pelo login após autenticar).
