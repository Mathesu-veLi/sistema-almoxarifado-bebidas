# Explicação da interface `UsuarioRepository`

**Caminho:** `src/main/java/com/senai/bebidas/repository/UsuarioRepository.java`  
**Pacote:** `com.senai.bebidas.repository`  
**Tipo:** Repository (acesso ao banco) — interface Spring Data JPA para a entidade `Usuario`  
**Camada:** Repository (persistência)

## Resumo para quem não sabe nada de código

Este é um "acesso ao banco de dados" para usuários. Além dos métodos automáticos do Spring Data JPA, declara métodos para buscar um usuário pelo login (usado na autenticação JWT), verificar se um login já existe (impedir cadastro duplicado), e listar usuários apenas ativos ou apenas inativos.

---

## Explicação linha por linha (sem imports)

**Linha 9:** `@Repository`  
Marca como componente de acesso a dados do Spring.

**Linha 10:** `public interface UsuarioRepository extends JpaRepository<Usuario, Long> {`  
Interface que estende `JpaRepository<Usuario, Long>` (CRUD automático para `Usuario` com ID `Long`). Note que não estende `JpaSpecificationExecutor` (não precisa de consultas complexas dinâmicas para usuário).

**Linha 12:** `Optional<Usuario> findByLogin(String login);`  
Método derivado do Spring Data. Busca um usuário pelo login no banco. Retorna `Optional<Usuario>` (pode ou não encontrar). Usado pelo `UserDetailsServiceImpl` para carregar o usuário durante a autenticação e pelo `UsuarioService.buscarPorLogin`.

**Linha 14:** `boolean existsByLogin(String login);`  
Método derivado que verifica se já existe um usuário com o login informado. Retorna `true` se existir, `false` se não. Usado no `UsuarioService` para impedir cadastro de login duplicado.

**Linha 16:** `List<Usuario> findByAtivoTrue();`  
Busca todos os usuários ativos. Retorna uma lista.

**Linha 18:** `List<Usuario> findByAtivoFalse();`  
Busca todos os usuários inativos. Retorna uma lista.

**Linha 19:** `}`  
Fecha a interface.

---

## Relação com o contrato da API e regras de negócio

- **Entidade gerenciada:** `Usuario`.
- **RN-14:** Login é público; demais endpoints exigem JWT. O `findByLogin` é usado para autenticar o usuário no login.
- **RN-09:** Usuários inativos continuam consultáveis por ID (`findById` do JpaRepository); listagens mostram ativos por padrão, aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** Pode ser reativado pelo PUT (campo `ativo`).
- **Login único:** `existsByLogin` impede cadastro de login duplicado.
- **Senha nunca é devolvida:** o repository lida com a entidade `Usuario` (que tem `senhaHash`), mas o `UsuarioDTO` não expõe esse campo.
- **DELETE:** Sempre inativação lógica (nunca exclui definitivamente).
