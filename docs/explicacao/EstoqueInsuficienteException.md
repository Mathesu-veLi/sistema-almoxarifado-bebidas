# Explicação da classe `EstoqueInsuficienteException`

**Caminho:** `src/main/java/com/senai/bebidas/exception/EstoqueInsuficienteException.java`  
**Pacote:** `com.senai.bebidas.exception`  
**Tipo:** Exceção de regra de negócio — saída maior que o saldo disponível (HTTP 409 Conflict)  
**Camada:** Exceção

## Resumo para quem não sabe nada de código

Esta exceção é lançada quando uma saída de estoque deixaria o saldo do insumo negativo, ou seja, quando o cliente pede mais do que existe disponível. É a exceção atômica usada pela própria entidade `Insumo` no método `movimentarEstoque`, garantindo que a validação fique junto da regra de saldo (RN-03). O `GlobalExceptionHandler` devolve HTTP 409 Conflict com a mensagem no formato padrão de erro.

---

## Explicação linha por linha (sem imports)

**Linha 7:** `public class EstoqueInsuficienteException extends RuntimeException {`  
Declara a classe como exceção não verificada (`RuntimeException`), capturada automaticamente pelo `GlobalExceptionHandler`.

**Linha 9-11:**  
`public EstoqueInsuficienteException(String message) {`  
`super(message);`  
`}`  
Construtor que recebe a mensagem de erro (ex: "Quantidade solicitada superior ao estoque disponível") e repassa para a classe pai.

**Linha 12:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **HTTP 409:** Estoque insuficiente para a saída.
- **Usada em:** `Insumo.movimentarEstoque` — lançada quando o novo saldo ficaria abaixo de zero (RN-03).
- **Tratada por:** `GlobalExceptionHandler.handleEstoqueInsuficiente()` → `ResponseEntity` com status `HttpStatus.CONFLICT` (409).
- **RN-04:** a verificação ocorre dentro da mesma transação do `MovimentacaoService.registrar`, junto do lock pessimista do insumo.
