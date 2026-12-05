# Explicação da classe `NotFoundIdException`

**Caminho:** `src/main/java/com/senai/bebidas/exception/NotFoundIdException.java`  
**Pacote:** `com.senai.bebidas.exception`  
**Tipo:** Exceção de recurso não encontrado — busca por ID sem resultado (HTTP 404 Not Found)  
**Camada:** Exceção

## Resumo para quem não sabe nada de código

Esta exceção é lançada quando um recurso não é encontrado pelo ID informado (usuário, insumo, setor, fornecedor, movimentação ou usuário autenticado). Ela substitui a `EntityNotFoundException` nos serviços atuais e deixa o motivo explícito: o ID não existe no banco. O `GlobalExceptionHandler` devolve HTTP 404 Not Found no formato padrão `{ "status": 404, "mensagem": "...", "timestamp": "..." }`.

---

## Explicação linha por linha (sem imports)

**Linha 8:** `public class NotFoundIdException extends RuntimeException {`  
Declara a classe como exceção não verificada (`RuntimeException`), capturada automaticamente pelo `GlobalExceptionHandler`.

**Linha 10-12:**  
`public NotFoundIdException(String message) {`  
`super(message);`  
`}`  
Construtor que recebe a mensagem de erro (ex: "Insumo não encontrado") e repassa para a classe pai.

**Linha 13:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **HTTP 404:** Recurso inexistente.
- **Usada em:** `FornecedorService`, `InsumoService`, `SetorService`, `UsuarioService` e `MovimentacaoService` em todas as buscas por ID (`buscarPorId`, `atualizar`, `excluirOuInativar` e dependências do registro de movimentação).
- **Tratada por:** `GlobalExceptionHandler.handleNaoEncontradoPorId()` → `ResponseEntity` com status `HttpStatus.NOT_FOUND` (404).
- **RN-09:** cadastros inativos continuam consultáveis por ID — esta exceção só é lançada quando o registro realmente não existe (não confundir inativo com inexistente).
