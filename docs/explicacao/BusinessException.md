# Explicação da classe `BusinessException`

**Caminho:** `src/main/java/com/senai/bebidas/exception/BusinessException.java`  
**Pacote:** `com.senai.bebidas.exception`  
**Tipo:** Exceção de negócio — representa violação de regra/estado (HTTP 409 Conflict)  
**Camada:** Exceção

## Resumo para quem não sabe nada de código

Esta é uma exceção personalizada usada para indicar que uma regra de negócio foi violada. Por exemplo: estoque insuficiente para uma saída, CNPJ já cadastrado, insumo inativo, unidade de medida imutável. Quando o serviço lança essa exceção, o `GlobalExceptionHandler` a captura e devolve uma resposta HTTP 409 Conflict com a mensagem da exceção no formato padrão de erro `{ "status": 409, "mensagem": "...", "timestamp": "..." }`.

---

## Explicação linha por linha (sem imports)

**Linha 3:** `public class BusinessException extends RuntimeException {`  
Declara a classe estendendo `RuntimeException`. Isso significa que é uma exceção não verificada (não precisa ser declarada em `throws` nos métodos). Ela pode ser lançada em qualquer ponto do código e será capturada pelo `GlobalExceptionHandler`.

**Linha 5-7:**  
`public BusinessException(String message) {`  
`super(message);`  
`}`  
Construtor que recebe uma mensagem de erro e repassa para a classe pai (`RuntimeException`). A mensagem é o texto que será devolvido ao cliente (ex: "Quantidade solicitada superior ao estoque disponível").

**Linha 8:** `}`  
Fecha a classe.

---

## Diferença entre BusinessException e ValidationException

| Exceção | HTTP | Quando usar | Exemplo |
|---------|------|-------------|---------|
| `BusinessException` | 409 Conflict | Violação de regra/estado de negócio | Estoque insuficiente, CNPJ duplicado, insumo inativo |
| `ValidationException` | 400 Bad Request | Erro de validação de entrada | Parâmetro `ativo` inválido, campo obrigatório faltando |

---

## Relação com o contrato da API e regras de negócio

- **HTTP 409:** Violação de regra/estado (duplicidade, estoque insuficiente, insumo inativo).
- **Usada em:** `FornecedorService` (CNPJ duplicado), `InsumoService` (unidade imutável, fornecedor inativo, estoqueMinimo inválido, UN fracionária), `MovimentacaoService` (insumo inativo, tipo inválido, setor inativo, lote/validade em saída, saldo insuficiente), `SetorService` (nome duplicado), `UsuarioService` (login duplicado).
- **Tratada por:** `GlobalExceptionHandler.handleNegocio()` → `ResponseEntity` com status `HttpStatus.CONFLICT` (409).
