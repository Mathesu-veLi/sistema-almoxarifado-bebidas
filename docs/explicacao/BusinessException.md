# Explicação da classe `BusinessException`

**Caminho:** `src/main/java/com/senai/bebidas/exception/BusinessException.java`  
**Pacote:** `com.senai.bebidas.exception`  
**Tipo:** Exceção de negócio — representa violação de regra/estado (HTTP 409 Conflict)  
**Camada:** Exceção

## Resumo para quem não sabe nada de código

Esta é uma exceção personalizada usada para indicar que uma regra de negócio foi violada. Por exemplo: unidade de medida imutável, tipo de movimentação inválido, lote/validade em saída, escala inválida. Quando o serviço lança essa exceção, o `GlobalExceptionHandler` a captura e devolve uma resposta HTTP 409 Conflict com a mensagem da exceção no formato padrão de erro `{ "status": 409, "mensagem": "...", "timestamp": "..." }`. Casos mais específicos têm exceções próprias (`EstoqueInsuficienteException`, `AlreadyExistsException`, `EntidadeInativaException`), todas também 409.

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

## Diferença entre BusinessException e as exceções atômicas

| Exceção | HTTP | Quando usar | Exemplo |
|---------|------|-------------|---------|
| `BusinessException` | 409 Conflict | Regra de negócio genérica que não tem exceção específica | Unidade imutável, tipo inválido, lote/validade em saída, escala inválida |
| `EstoqueInsuficienteException` | 409 Conflict | Saída maior que o saldo | "Quantidade solicitada superior ao estoque disponível" |
| `AlreadyExistsException` | 409 Conflict | Valor único duplicado | "CNPJ já cadastrado", "Login já cadastrado" |
| `EntidadeInativaException` | 409 Conflict | Cadastro inativo usado numa operação | "Insumo inativo não pode ser movimentado" |
| `ValidationException` | 400 Bad Request | Erro de validação de entrada | Parâmetro `ativo` inválido, campo obrigatório faltando |

---

## Relação com o contrato da API e regras de negócio

- **HTTP 409:** Violação de regra/estado.
- **Usada em:** `InsumoService` (unidade imutável, estoqueMinimo inválido, UN fracionária), `MovimentacaoService` (tipo inválido, validade anterior à movimentação, UN fracionária, saída sem setor, lote/validade em saída).
- **Exceções específicas:** duplicidade usa `AlreadyExistsException`; estoque usa `EstoqueInsuficienteException`; cadastro inativo usa `EntidadeInativaException`; ID inexistente usa `NotFoundIdException`.
- **Tratada por:** `GlobalExceptionHandler.handleNegocio()` → `ResponseEntity` com status `HttpStatus.CONFLICT` (409).
