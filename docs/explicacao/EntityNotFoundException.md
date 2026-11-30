# Explicação da classe `EntityNotFoundException`

**Caminho:** `src/main/java/com/senai/bebidas/exception/EntityNotFoundException.java`  
**Pacote:** `com.senai.bebidas.exception`  
**Tipo:** Exceção de entidade não encontrada — representa recurso não existente (HTTP 404 Not Found)  
**Camada:** Exceção

## Resumo para quem não sabe nada de código

Esta é uma exceção personalizada usada para indicar que um recurso (insumo, fornecedor, setor, usuário, movimentação) não foi encontrado no banco de dados. Quando o serviço lança essa exceção, o `GlobalExceptionHandler` a captura e devolve uma resposta HTTP 404 Not Found com a mensagem da exceção no formato padrão de erro `{ "status": 404, "mensagem": "...", "timestamp": "..." }`.

---

## Explicação linha por linha (sem imports)

**Linha 3:** `public class EntityNotFoundException extends RuntimeException {`  
Declara a classe estendendo `RuntimeException` (exceção não verificada, capturada automaticamente pelo `GlobalExceptionHandler`).

**Linha 5-7:**  
`public EntityNotFoundException(String message) {`  
`super(message);`  
`}`  
Construtor que recebe a mensagem (ex: "Insumo não encontrado", "Fornecedor não encontrado") e repassa para a classe pai.

**Linha 8:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **HTTP 404:** Recurso não encontrado (ex: "Insumo não encontrado", "Usuário não encontrado").
- **Usada em:** `FornecedorService.buscarPorId`, `InsumoService.buscarPorId`, `MovimentacaoService.registrar` e `buscarPorId`, `SetorService.buscarPorId`, `UsuarioService.buscarPorId` e `buscarPorLogin`, `MovimentacaoService.registrar` (usuário autenticado não encontrado).
- **Tratada por:** `GlobalExceptionHandler.handleEntidadeNaoEncontrada()` → `ResponseEntity` com status `HttpStatus.NOT_FOUND` (404).
- **RN-09:** Cadastros inativos continuam consultáveis por ID — esta exceção só é lançada quando o registro realmente não existe (não confundir com inativo).
