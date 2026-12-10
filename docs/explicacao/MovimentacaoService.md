# Explicação da classe `MovimentacaoService`

**Caminho:** `src/main/java/com/senai/bebidas/service/MovimentacaoService.java`  
**Pacote:** `com.senai.bebidas.service`  
**Tipo:** Service (regras de negócio) — registra entradas/saídas de estoque e consulta o histórico  
**Camada:** Service

## Resumo para quem não sabe nada de código

Este é o serviço mais importante do sistema: ele registra movimentações de estoque (entradas e saídas de insumos) e consulta o histórico. Ele é o coração das regras de negócio de estoque:

1. **Registrar movimentação (`registrar`):** Valida se o insumo existe e está ativo, se o tipo é válido (ENTRADA/SAIDA), se a data operacional não é futura, se a quantidade é positiva e compatível com a unidade, se saídas têm setor ativo e não têm lote/validade, se a validade não é anterior à data da movimentação. Calcula o saldo anterior e atual, impede saldo negativo (RN-03), atualiza o saldo do insumo no banco e grava a movimentação histórica — tudo dentro de uma única transação (RN-04) com lock pessimista no insumo para evitar saldo negativo com duas saídas simultâneas.
2. **Listar histórico (`listar`):** Busca movimentações com filtros opcionais (insumo, setor, usuário, tipo, data início/fim), ordenado por data de registro decrescente e, no empate, ID decrescente.
3. **Buscar por ID (`buscarPorId`):** Consulta uma movimentação específica.

---

## Explicação linha por linha (sem imports)

**Linha 31-32:** `@Service` e construtor escrito manualmente (sem Lombok).
Injeta `InsumoRepository`, `MovimentacaoRepository`, `SetorRepository` e `UsuarioRepository`.

**Linha 40-56:** `@Transactional public MovimentacaoDTO registrar(MovimentacaoRequest request, Long usuarioIdAutenticado) {`  
Método principal, tudo dentro de uma transação (RN-04):

- **Linha 42:** `Movimentacao.Tipo tipo = parseTipo(request.getTipo());` — Converte a string do tipo para o enum.
- **Linha 44:** `Insumo insumo = buscarInsumoAtivo(request.getInsumoId());` — Busca o insumo pelo ID com **lock pessimista de escrita** (`findByIdForUpdate`). Isso trava o registro no banco enquanto a transação roda, impedindo que outra transação altere o mesmo insumo ao mesmo tempo (evita saldo negativo com saídas simultâneas — RN-03).
- **Linha 45:** `Setor setor = buscarSetorSeNecessario(tipo, request.getSetorId());` — Busca o setor apenas se for SAIDA.
- **Linha 46:** `Usuario usuario = buscarUsuario(usuarioIdAutenticado);` — Busca o usuário autenticado pelo ID (RN-05).
- **Linha 48:** `validarRegistro(request, insumo, setor);` — Executa todas as validações de registro.
- **Linha 50-52:** `BigDecimal saldoAnterior = insumo.getQuantidadeAtual();` e `BigDecimal saldoAtual = insumo.movimentarEstoque(tipo, request.getQuantidade());` — Salva o saldo anterior (RN-05) e calcula o novo saldo (lança `EstoqueInsuficienteException` se ficar negativo — RN-03). Depois salva o insumo atualizado no banco.
- **Linha 54-55:** `Movimentacao mov = criarMovimentacao(...);` e `return toDTO(movimentacaoRepository.save(mov));` — Cria a entidade histórica, salva no banco e converte para DTO (201 Created no controller).

**Linha 58-67:** `private Insumo buscarInsumoAtivo(Long insumoId) {`  
- **Linha 59:** Busca com `findByIdForUpdate` (lock pessimista).  
- **Linha 60-62:** Se não existir, lança `NotFoundIdException("Insumo não encontrado")` (404).  
- **Linha 63-65:** Se estiver inativo, lança `EntidadeInativaException("Insumo inativo não pode ser movimentado")` (409).

**Linha 69-75:** `private Setor buscarSetorSeNecessario(Movimentacao.Tipo tipo, Long setorId) {`  
Se não for SAIDA ou não houver `setorId`, retorna null. Caso contrário, busca o setor pelo ID; se não existir, lança `NotFoundIdException("Setor não encontrado")` (404).

**Linha 77-80:** `private Usuario buscarUsuario(Long usuarioId) {`  
Busca o usuário pelo ID; se não encontrar, lança `NotFoundIdException("Usuário autenticado não encontrado")` (404).

**Linha 82-103:** `private Movimentacao criarMovimentacao(...) {`  
Cria a entidade `Movimentacao` com insumo, tipo, quantidade, setor, usuário, data operacional, data/hora real do registro com fuso São Paulo (`OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"))`), lote, validade, saldos anterior e atual.

**Linha 105-114:** `private void validarRegistro(MovimentacaoRequest request, Insumo insumo, Setor setor) {`  
Chama `validarData`, `validarQuantidade` e, se for SAIDA, `validarSaida`.

**Linha 116-122:** `private Movimentacao.Tipo parseTipo(String tipo) {`  
Tenta converter para o enum `Movimentacao.Tipo`. Se falhar, lança `BusinessException("Tipo deve ser ENTRADA ou SAIDA")` (409).

**Linha 124-131:** `private void validarData(LocalDate dataMov, LocalDate validade) {`  
- Se a data operacional for futura, lança `ValidationException("Data operacional não pode ser futura (RN-13)")` (400).  
- Se a validade for anterior à data da movimentação, lança `BusinessException("Validade não pode ser anterior à data da movimentação")` (409).

**Linha 133-144:** `private void validarQuantidade(BigDecimal quantidade, Insumo insumo) {`  
- Se a quantidade for nula ou menor/igual a zero, lança `ValidationException("Quantidade deve ser estritamente positiva (RN-02)")` (400).  
- Se a unidade for UN e houver casas decimais, lança `BusinessException("Insumo UN não aceita quantidade fracionária (RN-02)")` (409).

**Linha 146-156:** `private void validarSaida(MovimentacaoRequest request, Setor setor) {`  
- Se `setor` for null, lança `BusinessException("SAIDA exige setor (RN-06)")` (409).  
- Se o setor estiver inativo, lança `EntidadeInativaException("Setor inativo não permitido para SAIDA (RN-06)")` (409).  
- Se houver lote ou validade, lança `BusinessException("SAIDA não recebe lote/validade (RN-06)")` (409).

**Linha 158-189:** `@Transactional(readOnly = true) public List<MovimentacaoDTO> listar(...) {`  
- **Linha 161:** Cria uma especificação de consulta vazia.  
- **Linha 163-180:** Adiciona condições para cada filtro informado (insumoId, setorId, usuarioId, tipo, dataInicio, dataFim). O tipo é convertido para enum.  
- **Linha 183-187:** Ordenação: `dataRegistro` decrescente e, no empate, `id` decrescente (contrato).  
- **Linha 188:** Converte para DTOs e devolve.

**Linha 191-196:** `@Transactional(readOnly = true) public MovimentacaoDTO buscarPorId(Long id) {`  
Busca a movimentação pelo ID com `NotFoundIdException("Movimentação não encontrada")` (404). Converte para DTO e devolve.

**Linha 198-213:** `private MovimentacaoDTO toDTO(Movimentacao m) {`  
Converte entidade `Movimentacao` em `MovimentacaoDTO`, incluindo ID do setor (null se não houver) e todos os campos de saldo, datas, lote e validade.

**Linha 214:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoints:** 3 do grupo Movimentações (POST registrar, GET lista, GET por ID).
- **RN-01:** Saldo começa em zero, muda apenas por ENTRADA ou SAIDA.
- **RN-02:** Quantidades positivas e compatíveis com a unidade (UN inteira; KG/L até 3 casas).
- **RN-03:** Não permitir saldo negativo, inclusive com duas retiradas simultâneas (lock pessimista + `movimentarEstoque` na entidade + validação dentro da transação).
- **RN-04:** Histórico e atualização de saldo são uma única operação transacional (`@Transactional` no método `registrar`).
- **RN-05:** Registra usuário autenticado (do JWT), data operacional, data/hora real do registro, saldos anterior e posterior.
- **RN-06:** SAIDA exige setor ativo; ENTRADA pode ter lote e validade opcionais; não há saldo separado por lote.
- **RN-07:** Histórico imutável: não existem endpoints de edição ou exclusão.
- **RN-13:** Data operacional não pode ser futura.
- **Ordenação:** Histórico por `dataRegistro` decrescente e, no empate, `id` decrescente.
- **Erros:** 400 (`ValidationException` — data futura, quantidade inválida, dataInicio > dataFim), 404 (`NotFoundIdException` — insumo/setor/usuário/movimentação não encontrado), 409 (`BusinessException` — tipo inválido, unidade fracionária, saída sem setor, lote/validade em saída, validade anterior; `EntidadeInativaException` — insumo/setor inativo; `EstoqueInsuficienteException` — saldo insuficiente).
