# Explicação da classe `MensagemErroDTO`

**Caminho:** `src/main/java/com/senai/bebidas/dto/MensagemErroDTO.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO de erro — padroniza o formato das respostas de erro da API  
**Usado em:** `GlobalExceptionHandler`, `AuthController`, `JwtAuthFilter`, `RestAuthenticationEntryPoint`

## Resumo para quem não sabe nada de código

Este é o "formulário padrão de erro" que a API devolve sempre que algo dá errado (ex: campo obrigatório faltando, senha errada, recurso não encontrado, estoque insuficiente). Em vez de cada parte do código criar um formato diferente, todos usam este DTO, que contém o código HTTP (status), uma mensagem legível e a data/hora do erro. Isso deixa a API previsível e fácil de consumir pelo front-end.

---

## Explicação linha por linha (sem imports)

**Linha 9-12:** **Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 13:** `public class MensagemErroDTO {`  
Declara a classe.

**Linha 15:** `private Integer status;`  
O código HTTP do erro (ex: 400, 401, 404, 409, 500).

**Linha 16:** `private String mensagem;`  
Uma mensagem legível explicando o que deu errado (ex: "O campo nome é obrigatório", "Credenciais inválidas").

**Linha 17:** `private String timestamp;`  
A data e hora em que o erro ocorreu, no formato ISO 8601 com fuso horário.

**Linha 18:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Formato do corpo de erro:** `{ "status": 400, "mensagem": "...", "timestamp": "..." }` (conforme contrato e AGENTS.md seção 7.6).
- **Nunca expor stack trace nem detalhes internos:** este DTO só tem status, mensagem e timestamp.
- **Usado por:**
  - `GlobalExceptionHandler` — trata exceções de validação, negócio, não encontrado, integridade e genéricas.
  - `AuthController` — erro 401 de credenciais inválidas.
  - `JwtAuthFilter` — erro 401 de token inválido/expirado/usuário inativo.
  - `RestAuthenticationEntryPoint` — erro 401/403 do Spring Security.
