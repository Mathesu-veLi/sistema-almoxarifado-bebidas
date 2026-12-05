# Explicação da classe `AlreadyExistsException`

**Caminho:** `src/main/java/com/senai/bebidas/exception/AlreadyExistsException.java`  
**Pacote:** `com.senai.bebidas.exception`  
**Tipo:** Exceção de duplicidade — indica que um recurso já existe (HTTP 409 Conflict)  
**Camada:** Exceção

## Resumo para quem não sabe nada de código

Esta exceção é lançada quando a aplicação tenta cadastrar (ou atualizar) um registro com um valor que já existe em outro registro e deveria ser único — por exemplo, login de usuário, CNPJ de fornecedor ou nome de setor ativo. Quando o serviço lança essa exceção, o `GlobalExceptionHandler` a captura e devolve HTTP 409 Conflict com a mensagem no formato padrão `{ "status": 409, "mensagem": "...", "timestamp": "..." }`.

---

## Explicação linha por linha (sem imports)

**Linha 7:** `public class AlreadyExistsException extends RuntimeException {`  
Declara a classe como exceção não verificada (`RuntimeException`), capturada automaticamente pelo `GlobalExceptionHandler`.

**Linha 9-11:**  
`public AlreadyExistsException(String message) {`  
`super(message);`  
`}`  
Construtor que recebe a mensagem de erro (ex: "CNPJ já cadastrado") e repassa para a classe pai.

**Linha 12:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **HTTP 409:** Duplicidade de valor único.
- **Usada em:** `FornecedorService.cadastrar` e `atualizar` ("CNPJ já cadastrado"), `SetorService.cadastrar` e `atualizar` ("Nome já cadastrado para um setor ativo"), `UsuarioService.cadastrar` e `atualizar` ("Login já cadastrado").
- **Tratada por:** `GlobalExceptionHandler.handleJaExiste()` → `ResponseEntity` com status `HttpStatus.CONFLICT` (409).
