# Explicação da classe `GlobalExceptionHandler`

**Caminho:** `src/main/java/com/senai/bebidas/exception/GlobalExceptionHandler.java`  
**Pacote:** `com.senai.bebidas.exception`  
**Tipo:** Tratador global de exceções — converte exceções da aplicação em respostas HTTP padronizadas  
**Camada:** Exceção / Controller Advice

## Resumo para quem não sabe nada de código

Este é o "tratador central de erros" da API. Sempre que algo dá errado em qualquer controlador ou serviço (campo obrigatório faltando, dados com formato errado, recurso não encontrado, regra de negócio violada, erro de integridade do banco, ou qualquer erro inesperado), esta classe captura a exceção e devolve uma resposta HTTP padronizada no formato do contrato: `{ "status": ..., "mensagem": "...", "timestamp": "..." }`. Isso evita que stack traces ou detalhes internos vazem para o cliente (segurança) e deixa a API previsível para o front-end.

---

## Explicação linha por linha (sem imports)

**Linha 18:** `@RestControllerAdvice`  
Marca esta classe como um tratador de exceções global para todos os controllers REST. Os métodos anotados com `@ExceptionHandler` são chamados automaticamente quando a respectiva exceção é lançada em qualquer controller.

**Linha 21-24:** `private ResponseEntity<MensagemErroDTO> erro(HttpStatus status, String mensagem) {`  
Método privado auxiliar que cria um `MensagemErroDTO` com status, mensagem e timestamp atual (`OffsetDateTime.now()`), e devolve como `ResponseEntity` com o status informado. Todos os handlers abaixo usam este método, garantindo o mesmo formato de erro.

**Linha 26-39:** `@ExceptionHandler(MethodArgumentNotValidException.class)`  
Trata erros de validação dos DTOs de entrada (quando `@Valid` falha, ex: nome obrigatório faltando, senha muito curta):
- Extrai todas as mensagens de erro de campos do resultado de validação.
- Junta as mensagens distintas em uma única string separada por "; ".
- Se não houver mensagem legível, usa "Erro de validação de entrada".
- Devolve HTTP 400 Bad Request.

**Linha 41-44:** `@ExceptionHandler(ValidationException.class)`  
Trata exceções de validação de entrada customizadas (ex: parâmetro `ativo` inválido, data de início posterior à data de fim). Devolve HTTP 400 com a mensagem da exceção.

**Linha 46-49:** `@ExceptionHandler(HttpMessageNotReadableException.class)`  
Trata quando o corpo da requisição não pode ser lido (ex: JSON malformado, campo com formato incorreto). Devolve HTTP 400 com mensagem genérica.

**Linha 51-54:** `@ExceptionHandler(MethodArgumentTypeMismatchException.class)`  
Trata quando um parâmetro da URL ou query string tem tipo errado (ex: enviou texto onde deveria ser número). Devolve HTTP 400 com "Parâmetro inválido: <nome>".

**Linha 56-59:** `@ExceptionHandler(MissingServletRequestParameterException.class)`  
Trata quando um parâmetro obrigatório da query string está faltando. Devolve HTTP 400 com "O parâmetro <nome> é obrigatório".

**Linha 61-64:** `@ExceptionHandler(EntityNotFoundException.class)`  
Trata quando um recurso não é encontrado no banco. A exceção permanece mapeada por compatibilidade, mas os serviços atuais lançam `NotFoundIdException`.

**Linha 66-69:** `@ExceptionHandler(NotFoundIdException.class)`  
Trata quando um recurso não é encontrado pelo ID informado (insumo, fornecedor, setor, usuário, movimentação ou usuário autenticado). Devolve HTTP 404 Not Found com a mensagem da exceção.

**Linha 71-74:** `@ExceptionHandler(BusinessException.class)`  
Trata violações genéricas de regra de negócio (ex: tipo inválido, unidade imutável, lote/validade em saída, escala inválida). Devolve HTTP 409 Conflict com a mensagem da exceção.

**Linha 77-80:** `@ExceptionHandler(EstoqueInsuficienteException.class)`  
Trata saídas que deixariam o saldo negativo (RN-03). Devolve HTTP 409 Conflict com a mensagem da exceção.

**Linha 82-85:** `@ExceptionHandler(EntidadeDuplicadaException.class)`  
Trata duplicidade de campo único. Devolve HTTP 409 Conflict com a mensagem da exceção.

**Linha 87-90:** `@ExceptionHandler(AlreadyExistsException.class)`  
Trata duplicidade de login, CNPJ ou nome de setor ativo. Devolve HTTP 409 Conflict com a mensagem da exceção.

**Linha 92-95:** `@ExceptionHandler(EntidadeInativaException.class)`  
Trata uso de cadastro inativo em operação que exige registro ativo (insumo, fornecedor ou setor). Devolve HTTP 409 Conflict com a mensagem da exceção.

**Linha 97-100:** `@ExceptionHandler(DataIntegrityViolationException.class)`  
Trata violações de integridade do banco de dados (ex: violação de chave única, chave estrangeira). Devolve HTTP 409 Conflict com mensagem genérica "Operação viola uma restrição de integridade dos dados".

**Linha 102-105:** `@ExceptionHandler(Exception.class)`  
Trata qualquer exceção inesperada que não foi capturada pelos handlers acima (erro genérico). Devolve HTTP 500 Internal Server Error com mensagem "Erro interno do servidor". **Não exibe stack trace nem detalhes internos** — por segurança.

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
  | `EntityNotFoundException` | 404 | (mantida por compatibilidade) |
  | `NotFoundIdException` | 404 | "Insumo não encontrado" |
  | `BusinessException` | 409 | "A unidadeMedida é imutável e não pode ser alterada" |
  | `EstoqueInsuficienteException` | 409 | "Quantidade solicitada superior ao estoque disponível" |
  | `EntidadeDuplicadaException` | 409 | mensagem da exceção |
  | `AlreadyExistsException` | 409 | "CNPJ já cadastrado" |
  | `EntidadeInativaException` | 409 | "Insumo inativo não pode ser movimentado" |
  | `DataIntegrityViolationException` | 409 | "Operação viola uma restrição de integridade dos dados" |
  | `Exception` (genérico) | 500 | "Erro interno do servidor" |
