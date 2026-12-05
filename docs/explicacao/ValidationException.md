# Explicação da classe `ValidationException`

**Caminho:** `src/main/java/com/senai/bebidas/exception/ValidationException.java`  
**Pacote:** `com.senai.bebidas.exception`  
**Tipo:** Exceção de validação de entrada — representa erro nos dados enviados pelo cliente (HTTP 400 Bad Request)  
**Camada:** Exceção

## Resumo para quem não sabe nada de código

Esta é uma exceção personalizada usada para indicar que o cliente enviou dados inválidos ou inconsistentes com as regras de entrada. Por exemplo: parâmetro `ativo` com valor inválido (não é "true", "false" ou "todos"), data de início posterior à data de fim, etc. Quando o serviço ou controller lança essa exceção, o `GlobalExceptionHandler` a captura e devolve uma resposta HTTP 400 Bad Request com a mensagem no formato padrão de erro.

---

## Explicação linha por linha (sem imports)

**Linha 3:** `public class ValidationException extends RuntimeException {`  
Declara a classe estendendo `RuntimeException` (exceção não verificada, capturada automaticamente pelo `GlobalExceptionHandler`).

**Linha 5-7:**  
`public ValidationException(String message) {`  
`super(message);`  
`}`  
Construtor que recebe a mensagem de erro e repassa para a classe pai.

**Linha 8:** `}`  
Fecha a classe.

---

## Diferença entre ValidationException e BusinessException

| Exceção | HTTP | Quando usar | Exemplo |
|---------|------|-------------|---------|
| `ValidationException` | 400 Bad Request | Erro de validação de entrada | Parâmetro `ativo` inválido, data futura na movimentação (data operacional) |
| `BusinessException` | 409 Conflict | Violação de regra/estado de negócio sem exceção específica | Unidade imutável, tipo inválido, lote/validade em saída, escala inválida |

Note: data operacional futura é tratada como `ValidationException` (400) no `MovimentacaoService`, pois é um erro de entrada de dados do cliente. Casos como estoque insuficiente (`EstoqueInsuficienteException`), CNPJ/login duplicado (`AlreadyExistsException`) e cadastro inativo (`EntidadeInativaException`) têm exceções próprias, todas com HTTP 409.

---

## Relação com o contrato da API e regras de negócio

- **HTTP 400:** Validação de entrada (ex: "Parâmetro ativo deve ser true, false ou todos", "Data operacional não pode ser futura (RN-13)").
- **Usada em:** `MovimentacaoController.listar` (dataInicio > dataFim), `MovimentacaoService.registrar` (data operacional futura), `FiltroAtivo.interpretar` (parâmetro ativo inválido), `FornecedorService.atualizar`, `InsumoService.atualizar`, `SetorService.atualizar`, `UsuarioService.atualizar` (campo ativo obrigatório).
- **Tratada por:** `GlobalExceptionHandler.handleValidacao()` → `ResponseEntity` com status `HttpStatus.BAD_REQUEST` (400).
