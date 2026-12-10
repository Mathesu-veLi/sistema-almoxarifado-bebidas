# Explicação da classe `UserDetailsServiceImpl`

**Caminho:** `src/main/java/com/senai/bebidas/security/UserDetailsServiceImpl.java`  
**Pacote:** `com.senai.bebidas.security`  
**Tipo:** Serviço de detalhes do usuário — implementa `UserDetailsService` do Spring Security para carregar o usuário pelo login  
**Camada:** Segurança

## Resumo para quem não sabe nada de código

O Spring Security precisa saber como buscar um usuário no banco quando alguém tenta fazer login. Esta classe é a "ponte" entre o Spring Security e o banco de dados: ela implementa a interface `UserDetailsService` e, quando solicitada, busca o usuário pelo login no `UsuarioRepository`. Se encontrar, converte a entidade `Usuario` em um `UserDetailsImpl` (que o Spring Security entende). Se não encontrar, lança uma exceção "Usuário não encontrado". Este serviço é usado durante o processo de login para verificar se o usuário existe.

---

## Explicação linha por linha (sem imports)

**Linha 11:** `@Service`  
Marca como um serviço gerenciado pelo Spring.

**Linha 12:** **Construtor:** injeção de dependência feita por construtor escrito manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 13:** `public class UserDetailsServiceImpl implements UserDetailsService {`  
Declara a classe implementando `UserDetailsService` do Spring Security.

**Linha 15:** `private final UsuarioRepository usuarioRepository;`  
Acesso ao banco para buscar usuários pelo login.

**Linha 17-22:** `@Override public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {`  
Método obrigatório da interface `UserDetailsService`. O Spring Security chama este método durante a autenticação, passando o login informado pelo usuário:
- Busca o usuário no banco pelo login (`usuarioRepository.findByLogin(login)`).
- Se não encontrar, lança `UsernameNotFoundException("Usuário não encontrado: " + login)`.
- Se encontrar, converte para `UserDetailsImpl` via `UserDetailsImpl.build(usuario)` e retorna.

**Linha 23:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **RN-14:** Login é público; este serviço é usado para autenticar o usuário no endpoint `POST /api/auth/login`.
- **RN-15:** Todos os usuários autenticados têm as mesmas permissões (o `UserDetailsImpl` atribui `ROLE_USUARIO` a todos).
- **Usuário inativo não pode autenticar:** o `UserDetailsImpl.build()` preserva o campo `ativo`, e `isEnabled()` retorna `ativo`. Se `ativo = false`, o Spring Security bloqueia o login.
- **Senha nunca é devolvida:** o `UserDetails` contém o hash internamente, mas não é exposto em nenhuma resposta da API.
