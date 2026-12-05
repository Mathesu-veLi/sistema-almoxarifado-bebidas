# Explicação da classe `EntidadeDuplicadaException`

**Caminho:** `src/main/java/com/senai/bebidas/exception/EntidadeDuplicadaException.java`  
**Pacote:** `com.senai.bebidas.exception`  
**Tipo:** Exceção de duplicidade — indica que um campo único já está cadastrado (HTTP 409 Conflict)  
**Camada:** Exceção

## Resumo para quem não sabe nada de código

Esta exceção tem o mesmo papel da `AlreadyExistsException`: sinalizar que um campo que deveria ser único (login, e-mail, CNPJ) já está cadastrado em outro registro. Ela existe como alternativa semântica para o serviço escolher a mensagem mais adequada. Quando lançada, o `GlobalExceptionHandler` devolve HTTP 409 Conflict no formato padrão de erro.

---

## Explicação linha por linha (sem imports)

**Linha 7:** `public class EntidadeDuplicadaException extends RuntimeException {`  
Declara a classe como exceção não verificada (`RuntimeException`), capturada automaticamente pelo `GlobalExceptionHandler`.

**Linha 9-11:**  
`public EntidadeDuplicadaException(String message) {`  
`super(message);`  
`}`  
Construtor que recebe a mensagem de erro e repassa para a classe pai.

**Linha 12:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **HTTP 409:** Duplicidade de campo único.
- **Situação atual:** a classe está mapeada no `GlobalExceptionHandler`, mas os serviços do projeto lançam `AlreadyExistsException` para duplicidade. As duas produzem a mesma resposta HTTP.
- **Tratada por:** `GlobalExceptionHandler.handleEntidadeDuplicada()` → `ResponseEntity` com status `HttpStatus.CONFLICT` (409).
