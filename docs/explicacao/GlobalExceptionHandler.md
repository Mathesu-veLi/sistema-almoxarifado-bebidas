# Explicação da classe `GlobalExceptionHandler`

**Caminho:** `src/main/java/com/senai/bebidas/exception/GlobalExceptionHandler.java`  
**Pacote:** `com.senai.bebidas.exception`  
**Tipo:** Tratador global de exceções — converte exceções da aplicação em respostas HTTP padronizadas  
**Camada:** Exceção / Controller Advice

## Resumo para quem não sabe nada de código

Este é o "tratador central de erros" da API. Sempre que algo dá errado em qualquer controlador ou serviço (campo obrigatório faltando, dados com formato errado, recurso não encontrado, regra de negócio violada, erro de integridade do banco, ou qualquer erro inesperado), esta classe captura a exceção e devolve uma resposta HTTP padronizada no formato do contrato: `{ "status": ..., "mensagem": "...", "timestamp": "..." }`. Isso evita que stack traces ou detalhes internos vazem para o cliente (segurança) e deixa a API previsível para o front-end.

---

## Explicação linha por linha (sem imports)

**Linha 24:** `@RestControllerAdvice`  
Marca esta classe como um tratador de exceções global para todos os controllers REST. Os métodos anotados com `@ExceptionHandler` são chamados automaticamente quando a respectiva exceção é lançada em qualquer controller.

**Linha 29-32:** `private ResponseEntity<MensagemErroDTO> erro(HttpStatus status, String mensagem) {`  
Método privado auxiliar que cria um `MensagemErroDTO` com status, mensagem e timestamp atual (`OffsetDateTime.now()`), e devolve como `ResponseEntity` com o status informado. Todos os handlers abaixo usam este método, garantindo o mesmo formato de erro.

**Linha 34-47:** `@ExceptionHandler(MethodArgumentNotValidException.class)`  
Trata erros de validação dos DTOs de entrada (quando `@Valid` falha, ex: nome obrigatório faltando, senha muito curta):
- Extrai todas as mensagens de erro de campos do resultado de validação.
- Junta as mensagens distintas em uma única string separada por "; ".
- Se não houver mensagem legível, usa "Erro de validação de entrada".
- Devolve HTTP 400 Bad Request.

**Linha 48-51:** `@ExceptionHandler(ValidationException.class)`  
Trata exceções de validação de entrada customizadas (ex: parâmetro `ativo` inválido, data de início posterior à data de fim). Devolve HTTP 400 com a mensagem da exceção.

**Linha 53-56:** `@ExceptionHandler(HttpMessageNotReadableException.class)`  
Trata quando o corpo da requisição não pode ser lido (ex: JSON malformado, campo com formato incorreto). Devolve HTTP 400 com mensagem genérica.

**Linha 58-61:** `@ExceptionHandler(MethodArgumentTypeMismatchException.class)`  
Trata quando um parâmetro da URL ou query string tem tipo errado (ex: enviou texto onde deveria ser número). Devolve HTTP 400 com "Parâmetro inválido: <nome>".

**Linha 63-66:** `@ExceptionHandler(MissingServletRequestParameterException.class)`  
Trata quando um parâmetro obrigatório da query string está faltando. Devolve HTTP 400 com "O parâmetro <nome> é obrigatório".

**Linha 68-71:** `@ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})`  
Trata rota inexistente. Devolve HTTP 404 Not Found com "Recurso não encontrado" (antes caía no handler genérico e devolvia 500).

**Linha 73-76:** `@ExceptionHandler(HttpRequestMethodNotSupportedException.class)`  
Trata método HTTP errado para a rota (ex: `PUT /api/usuarios` sem ID). Devolve HTTP 405 com mensagem padronizada.

**Linha 78-81:** `@ExceptionHandler(HttpMediaTypeNotSupportedException.class)`  
Trata `Content-Type` não suportado (ex: `text/plain` em vez de `application/json`). Devolve HTTP 415.

**Linha 83-86:** `@ExceptionHandler(NotFoundIdException.class)`  
Trata quando um recurso não é encontrado pelo ID informado (insumo, fornecedor, setor, usuário, movimentação ou usuário autenticado). Devolve HTTP 404 Not Found com a mensagem da exceção.

**Linha 88-91:** `@ExceptionHandler(BusinessException.class)`  
Trata violações de regra/estado, como unidade imutável após existir movimentação. Devolve HTTP 409 Conflict com a mensagem da exceção.

**Linha 93-96:** `@ExceptionHandler(EstoqueInsuficienteException.class)`  
Trata saídas que deixariam o saldo negativo (RN-03). Devolve HTTP 409 Conflict com a mensagem da exceção.

**Linha 98-101:** `@ExceptionHandler(AlreadyExistsException.class)`  
Trata duplicidade de login, CNPJ ou nome de setor ativo. Devolve HTTP 409 Conflict com a mensagem da exceção.

**Linha 103-106:** `@ExceptionHandler(EntidadeInativaException.class)`  
Trata uso de cadastro inativo em operação que exige registro ativo (insumo, fornecedor ou setor). Devolve HTTP 409 Conflict com a mensagem da exceção.

**Linha 108-112:** `@ExceptionHandler(DataIntegrityViolationException.class)`  
Trata violações de integridade do banco de dados (ex: violação de chave única, chave estrangeira). Registra um aviso no log e devolve HTTP 409 Conflict com mensagem genérica "Operação viola uma restrição de integridade dos dados".

**Linha 114-117:** `@ExceptionHandler(Exception.class)`  
Trata qualquer exceção inesperada que não foi capturada pelos handlers acima. Registra a exceção no log (`log.error`) e devolve HTTP 500 Internal Server Error com mensagem "Erro interno do servidor". **Não exibe stack trace nem detalhes internos ao cliente** — por segurança.

---

## Relação com o contrato da API e regras de negócio

- **Formato do erro:** `{ "status": 400, "mensagem": "...", "timestamp": "..." }` (conforme contrato seção 7.6).
- **Nunca expor stack trace:** o handler genérico (500) devolve apenas "Erro interno do servidor".
- **Mapeamento de exceções para HTTP:**
  | Exceção | HTTP | Exemplo de mensagem |
  |---------|------|---------------------|
  | `MethodArgumentNotValidException` | 400 | "O campo nome é obrigatório" |
  | `ValidationException` | 400 | mensagem da exceção |
  | `HttpMessageNotReadableException` | 400 | "Corpo da requisição inválido..." |
  | `MethodArgumentTypeMismatchException` | 400 | "Parâmetro inválido: id" |
  | `MissingServletRequestParameterException` | 400 | "O parâmetro X é obrigatório" |
  | `NoResourceFoundException` / `NoHandlerFoundException` | 404 | "Recurso não encontrado" |
  | `HttpRequestMethodNotSupportedException` | 405 | "Método HTTP não suportado para este recurso" |
  | `HttpMediaTypeNotSupportedException` | 415 | "Content-Type não suportado; use application/json" |
  | `NotFoundIdException` | 404 | "Insumo não encontrado" |
  | `BusinessException` | 409 | "A unidadeMedida é imutável após existir movimentação" |
  | `EstoqueInsuficienteException` | 409 | "Quantidade solicitada superior ao estoque disponível" |
  | `AlreadyExistsException` | 409 | "CNPJ já cadastrado" |
  | `EntidadeInativaException` | 409 | "Insumo inativo não pode ser movimentado" |
  | `DataIntegrityViolationException` | 409 | "Operação viola uma restrição de integridade dos dados" |
  | `Exception` (genérico) | 500 | "Erro interno do servidor" |
