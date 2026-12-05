# Explicação da classe `EntidadeInativaException`

**Caminho:** `src/main/java/com/senai/bebidas/exception/EntidadeInativaException.java`  
**Pacote:** `com.senai.bebidas.exception`  
**Tipo:** Exceção de regra de estado — entidade inativa usada numa operação que exige registro ativo (HTTP 409 Conflict)  
**Camada:** Exceção

## Resumo para quem não sabe nada de código

Esta exceção é lançada quando uma operação tenta usar um cadastro que está inativo. Exemplos: movimentar um insumo inativo, atribuir um fornecedor inativo a um insumo ou registrar uma saída para um setor inativo. A mensagem enviada no construtor explica o motivo, e o `GlobalExceptionHandler` devolve HTTP 409 Conflict no formato padrão de erro.

---

## Explicação linha por linha (sem imports)

**Linha 8:** `public class EntidadeInativaException extends RuntimeException {`  
Declara a classe como exceção não verificada (`RuntimeException`), capturada automaticamente pelo `GlobalExceptionHandler`.

**Linha 10-12:**  
`public EntidadeInativaException(String message) {`  
`super(message);`  
`}`  
Construtor que recebe a mensagem de erro (ex: "Insumo inativo não pode ser movimentado") e repassa para a classe pai.

**Linha 13:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **HTTP 409:** Operação não permitida sobre cadastro inativo.
- **Usada em:** `InsumoService.cadastrar` e `atualizar` (fornecedor inativo — RN-11), `MovimentacaoService.buscarInsumoAtivo` (insumo inativo) e `validarSaida` (setor inativo — RN-06).
- **Tratada por:** `GlobalExceptionHandler.handleEntidadeInativa()` → `ResponseEntity` com status `HttpStatus.CONFLICT` (409).
- **RN-09:** Cadastros inativos continuam consultáveis por ID — a exceção só aparece quando o inativo é usado numa operação que exige atividade.
