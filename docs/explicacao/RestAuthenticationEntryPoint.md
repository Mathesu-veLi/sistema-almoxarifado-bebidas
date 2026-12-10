# Explicação da classe `RestAuthenticationEntryPoint`

**Caminho:** `src/main/java/com/senai/bebidas/security/RestAuthenticationEntryPoint.java`  
**Pacote:** `com.senai.bebidas.security`  
**Tipo:** Ponto de entrada de autenticação e tratador de acesso negado — padroniza respostas 401/403 do Spring Security  
**Camada:** Segurança

## Resumo para quem não sabe nada de código

Por padrão, quando o Spring Security bloqueia uma requisição porque não há autenticação (401) ou porque o usuário não tem permissão (403), ele devolve uma resposta sem corpo ou em um formato próprio. Esta classe substitui esse comportamento padrão: sempre que o Spring Security precisa devolver 401 (não autenticado) ou 403 (acesso negado), esta classe escreve uma resposta JSON padronizada no formato do contrato: `{ "status": ..., "mensagem": "...", "timestamp": "..." }`. Isso deixa a API consistente e previsível.

---

## Explicação linha por linha (sem imports)

**Linha 22:** `@Component`  
Marca como componente gerenciado pelo Spring.

**Linha 23:** `public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint, AccessDeniedHandler {`  
Implementa duas interfaces do Spring Security:
- `AuthenticationEntryPoint`: chamado quando a requisição não tem autenticação (401).
- `AccessDeniedHandler`: chamado quando o usuário está autenticado mas não tem permissão (403).

**Linha 25:** `private final ObjectMapper objectMapper = new ObjectMapper();`  
Instância do Jackson para converter objetos Java em JSON.

**Linha 28-31:** `public void commence(...)`  
Implementa `AuthenticationEntryPoint`. Chamado quando há falha de autenticação (token ausente, inválido, expirado). Devolve sempre 401 com a mensagem "Autenticação necessária".

**Linha 34-37:** `public void handle(...)`  
Implementa `AccessDeniedHandler`. Chamado quando há acesso negado (403). Devolve 403 com a mensagem "Acesso negado".

**Linha 39-45:** `private void escrever(...)`  
Método privado auxiliar que:
- Define o status HTTP da resposta.
- Define o content type como `application/json`.
- Define a codificação de caracteres como UTF-8.
- Cria um `MensagemErroDTO` com status, mensagem e timestamp atual.
- Converte para JSON com `ObjectMapper` e escreve no corpo da resposta.

**Linha 46:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **401:** `"Autenticação necessária"` quando token falta, expira ou é inválido.
- **403:** `"Acesso negado"` quando usuário autenticado não tem permissão (não usado ativamente, pois todos os usuários autenticados têm as mesmas permissões — RN-15).
- **Corpo do erro:** segue `{ "status": 401, "mensagem": "...", "timestamp": "..." }` (conforme contrato seção 7.6).
- **RN-14:** Demais endpoints (exceto cadastro e login) exigem JWT. Este ponto de entrada garante que a resposta de falta de JWT siga o contrato.
