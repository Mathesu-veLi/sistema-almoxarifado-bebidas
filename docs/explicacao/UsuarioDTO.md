# Explicação da classe `UsuarioDTO`

**Caminho:** `src/main/java/com/senai/bebidas/dto/UsuarioDTO.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO — transporta dados de usuário entre servidor e cliente  
**Usado em:** Endpoints de usuários (`GET`, `POST`, `PUT`, `GET /me`)

## Resumo para quem não sabe nada de código

Este é um "pacote de dados" que representa um usuário do sistema quando ele é enviado ou recebido pela API. Contém ID, nome, login e se está ativo. **Importante: não contém senha nem hash de senha.** Isso é uma exigência de segurança (a API nunca expõe senhas nem hashes, conforme AGENTS.md seção 7.2).

---

## Explicação linha por linha (sem imports)

**Linha 8-11:** **Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 12:** `public class UsuarioDTO {`  
Declara a classe.

**Linha 14:** `private Long id;`  
Identificador único do usuário no banco.

**Linha 15:** `private String nome;`  
Nome completo do usuário.

**Linha 16:** `private String login;`  
Nome de usuário usado para fazer login (único no sistema).

**Linha 17:** `private boolean ativo;`  
Indica se o usuário está ativo (true) ou inativado logicamente (false). Usuários inativos não podem autenticar.

**Linha 18:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Campos JSON:** `id`, `nome`, `login`, `ativo`.
- **Nunca expõe senha:** o DTO não tem campo de senha ou senha_hash.
- **RN-09:** Usuários inativos continuam consultáveis por ID; listagens mostram ativos por padrão, aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** Pode ser reativado pelo PUT (campo `ativo` obrigatório).
- **RN-14:** Cadastro de usuário é público (`POST /api/usuarios`); os demais exigem JWT.
- **RN-15:** Todos os usuários autenticados têm as mesmas permissões; a senha nunca é devolvida.
