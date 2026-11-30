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

**Linha 30-35:** `@Service`, `@RequiredArgsConstructor`  
Injeta `InsumoRepository`, `MovimentacaoRepository`, `SetorRepository` e `UsuarioRepository`.

**Linha 37-122:** `@Transactional public MovimentacaoDTO registrar(MovimentacaoRequest request, Long usuarioIdAutenticado) {`  
Método principal, tudo dentro de uma transação (RN-04):

- **Linha 39:** `Insumo insumo = insumoRepository.findByIdForUpdate(request.getInsumoId());`  
  Busca o insumo pelo ID com **lock pessimista de escrita**. Isso trava o registro no banco enquanto a transação roda, impedindo que outra transação altere o mesmo insumo ao mesmo tempo (evita saldo negativo com saídas simultâneas — RN-03).
- **Linha 40-42:** Se o insumo não existir, lança `EntityNotFoundException("Insumo não encontrado")` (404).
- **Linha 45-47:** `if (!insumo.isAtivo())` — Se o insumo estiver inativo, não pode ser movimentado (lança `BusinessException` 409).
- **Linha 49-52:** `if (!"ENTRADA".equals(tipo) && !"SAIDA".equals(tipo))` — Valida que o tipo é ENTRADA ou SAIDA (409 se inválido).
- **Linha 54-57:** `if (dataMov != null && dataMov.isAfter(LocalDate.now()))` — Data operacional não pode ser futura (RN-13). Lança `ValidationException` (400).
- **Linha 59-62:** `if (quantidade == null || quantidade.compareTo(BigDecimal.ZERO) <= 0)` — Quantidade deve ser estritamente positiva (RN-02). Lança `ValidationException` (400).
- **Linha 64-68:** `if (insumo.getUnidadeMedida() == UN && quantidade.stripTrailingZeros().scale() > 0)` — Insumo UN não aceita quantidade fracionária (RN-02). Lança `BusinessException` (409).
- **Linha 70-83:** Se for SAIDA:
  - Exige `setorId` (RN-06).
  - Busca o setor (404 se não existir).
  - Verifica se o setor está ativo (RN-06 — 409 se inativo).
  - SAIDA não recebe lote/validade (RN-06 — 409 se informado).
- **Linha 85-88:** Se a validade for anterior à data da movimentação, lança `BusinessException` (409).
- **Linha 90:** `BigDecimal saldoAnterior = insumo.getQuantidadeAtual();` — Salva o saldo antes da movimentação (RN-05).
- **Linha 91-99:** Calcula o saldo atual:
  - ENTRADA: `saldoAtual = saldoAnterior + quantidade`.
  - SAIDA: `saldoAtual = saldoAnterior - quantidade`. Se ficar negativo, lança `BusinessException("Quantidade solicitada superior ao estoque disponível")` (409 — RN-03).
- **Linha 101-102:** `insumo.setQuantidadeAtual(saldoAtual); insumoRepository.save(insumo);` — Atualiza o saldo do insumo no banco.
- **Linha 104-105:** Busca o usuário autenticado pelo ID (404 se não existir — RN-05: registra o usuário).
- **Linha 107-119:** Cria uma entidade `Movimentacao`, preenche todos os campos (insumo, tipo, quantidade, setor, usuário, data operacional, data/hora real do registro com fuso São Paulo, lote, validade, saldos anterior e atual) e salva no banco.
- **Linha 121:** `return toDTO(mov);` — Converte para DTO e devolve (201 Created no controller).

**Linha 124-155:** `@Transactional(readOnly = true) public List<MovimentacaoDTO> listar(...) {`  
- **Linha 127:** `Specification<Movimentacao> spec = (root, query, cb) -> cb.conjunction();` — Cria uma especificação de consulta vazia (filtro sempre verdadeiro no início).
- **Linha 129-146:** Para cada filtro informado (insumoId, setorId, usuarioId, tipo, dataInicio, dataFim), adiciona uma condição à especificação. O tipo é convertido para enum `Movimentacao.Tipo.valueOf(tipo)`.
- **Linha 148-153:** Ordenação: `dataRegistro` decrescente e, no empate, `id` decrescente (contrato).
- **Linha 154:** Converte a lista para DTOs e devolve.

**Linha 157-162:** `@Transactional(readOnly = true) public MovimentacaoDTO buscarPorId(Long id) {`  
Busca a movimentação pelo ID (404 se não existir). Converte para DTO e devolve.

**Linha 164-179:** `private MovimentacaoDTO toDTO(Movimentacao m) {`  
Converte entidade `Movimentacao` em `MovimentacaoDTO`, incluindo ID do setor (null se não houver) e todos os campos de saldo, datas, lote e validade.

**Linha 180:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoints:** 3 do grupo Movimentações (POST registrar, GET lista, GET por ID).
- **RN-01:** Saldo começa em zero, muda apenas por ENTRADA ou SAIDA.
- **RN-02:** Quantidades positivas e compatíveis com a unidade (UN inteira; KG/L até 3 casas).
- **RN-03:** Não permitir saldo negativo, inclusive com duas retiradas simultâneas (lock pessimista + validação dentro da transação).
- **RN-04:** Histórico e atualização de saldo são uma única operação transacional (`@Transactional` no método `registrar`).
- **RN-05:** Registra usuário autenticado (do JWT), data operacional, data/hora real do registro, saldos anterior e posterior.
- **RN-06:** SAIDA exige setor ativo; ENTRADA pode ter lote e validade opcionais; não há saldo separado por lote.
- **RN-07:** Histórico imutável: não existem endpoints de edição ou exclusão.
- **RN-13:** Data operacional não pode ser futura.
- **Ordenação:** Histórico por `dataRegistro` decrescente e, no empate, `id` decrescente.
- **Erros:** 400 (data futura, quantidade inválida, dataInicio > dataFim), 404 (insumo/setor/usuário não encontrado), 409 (insumo inativo, tipo inválido, setor inativo, lote/validade em saída, saldo insuficiente, UN fracionária).
