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

**Linha 26:** `@Service`  
Marca a classe como serviço gerenciado pelo Spring.

**Linha 29-32:**  
`private final InsumoRepository insumoRepository;`  
`private final MovimentacaoRepository movimentacaoRepository;`  
`private final SetorRepository setorRepository;`  
`private final UsuarioRepository usuarioRepository;`  
Injeta os quatro repositórios usados pelo serviço.

**Linha 34-39:** Construtor escrito manualmente (sem Lombok), que injeta os repositórios.

**Linha 41-57:** `registrar`  
Método principal, tudo dentro de uma transação (`@Transactional` na linha 41 — RN-04):

- **Linha 43:** `Movimentacao.Tipo tipo = parseTipo(request.getTipo());` — Converte a string do tipo para o enum.
- **Linha 45:** `Insumo insumo = buscarInsumoAtivo(request.getInsumoId());` — Busca o insumo pelo ID com **lock pessimista de escrita** (`findByIdForUpdate`). Isso trava o registro no banco enquanto a transação roda, impedindo que outra transação altere o mesmo insumo ao mesmo tempo (evita saldo negativo com saídas simultâneas — RN-03).
- **Linha 46:** `Setor setor = buscarSetorSeNecessario(tipo, request.getSetorId());` — Busca o setor apenas se for SAIDA.
- **Linha 47:** `Usuario usuario = buscarUsuario(usuarioIdAutenticado);` — Busca o usuário autenticado pelo ID (RN-05).
- **Linha 49:** `validarRegistro(request, tipo, insumo, setor);` — Executa todas as validações de registro.
- **Linha 51-53:** `BigDecimal saldoAnterior = insumo.getQuantidadeAtual();` e `BigDecimal saldoAtual = insumo.movimentarEstoque(tipo, request.getQuantidade());` — Salva o saldo anterior (RN-05) e calcula o novo saldo (lança `EstoqueInsuficienteException` se ficar negativo — RN-03). Depois salva o insumo atualizado no banco.
- **Linha 55-56:** `Movimentacao mov = criarMovimentacao(...);` e `return toDTO(movimentacaoRepository.save(mov));` — Cria a entidade histórica, salva no banco e converte para DTO (201 Created no controller).

**Linha 59-68:** `private Insumo buscarInsumoAtivo(Long insumoId)`  
- **Linha 60:** Busca com `findByIdForUpdate` (lock pessimista).
- **Linha 61-63:** Se não existir, lança `NotFoundIdException("Insumo não encontrado")` (404).
- **Linha 64-66:** Se estiver inativo, lança `EntidadeInativaException("Insumo inativo não pode ser movimentado")` (409).

**Linha 70-76:** `private Setor buscarSetorSeNecessario(Movimentacao.Tipo tipo, Long setorId)`  
Se não for SAIDA ou não houver `setorId`, retorna null. Caso contrário, busca o setor pelo ID; se não existir, lança `NotFoundIdException("Setor não encontrado")` (404).

**Linha 78-81:** `private Usuario buscarUsuario(Long usuarioId)`  
Busca o usuário pelo ID; se não encontrar, lança `NotFoundIdException("Usuário autenticado não encontrado")` (404).

**Linha 83-104:** `private Movimentacao criarMovimentacao(...)`  
Cria a entidade `Movimentacao` com insumo, tipo, quantidade, setor, usuário, data operacional, data/hora real do registro com fuso São Paulo (`OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"))`), lote, validade, saldos anterior e atual.

**Linha 106-113:** `private void validarRegistro(MovimentacaoRequest request, Movimentacao.Tipo tipo, Insumo insumo, Setor setor)`  
Chama `validarData`, `validarQuantidade` e, se for SAIDA, `validarSaida`.

**Linha 115-121:** `private Movimentacao.Tipo parseTipo(String tipo)`  
Tenta converter para o enum `Movimentacao.Tipo`. Se falhar, lança `ValidationException("Tipo deve ser ENTRADA ou SAIDA")` (400).

**Linha 123-130:** `private void validarData(LocalDate dataMov, LocalDate validade)`  
- Se a data operacional for futura (comparada com `LocalDate.now` no fuso São Paulo), lança `ValidationException("A data da movimentação não pode ser futura")` (400).
- Se a validade for anterior à data da movimentação, lança `ValidationException("Validade não pode ser anterior à data da movimentação")` (400).

**Linha 132-139:** `private void validarQuantidade(BigDecimal quantidade, Insumo insumo)`  
- A quantidade nula, zero ou negativa já é barrada pelo `@Positive` do `MovimentacaoRequest` (400).
- Se a unidade for UN e houver casas decimais, lança `ValidationException("Insumo UN não aceita quantidade fracionária")` (400).

**Linha 141-151:** `private void validarSaida(MovimentacaoRequest request, Setor setor)`  
- Se `setor` for null, lança `ValidationException("SAIDA exige setor")` (400).
- Se o setor estiver inativo, lança `EntidadeInativaException("Setor inativo não permitido para SAIDA")` (409).
- Se houver lote ou validade, lança `ValidationException("SAIDA não recebe lote/validade")` (400).

**Linha 153-185:** `public List<MovimentacaoDTO> listar(...)`  
- **Linha 156:** Cria uma especificação de consulta vazia.
- **Linha 158-176:** Adiciona condições para cada filtro informado (insumoId, setorId, usuarioId, tipo, dataInicio, dataFim). O tipo é convertido para enum.
- **Linha 178-183:** Ordenação: `dataRegistro` decrescente e, no empate, `id` decrescente (contrato).
- **Linha 184:** Converte para DTOs e devolve.

**Linha 187-192:** `buscarPorId`  
Busca a movimentação pelo ID com `NotFoundIdException("Movimentação não encontrada")` (404). Converte para DTO e devolve.

**Linha 194-209:** `private MovimentacaoDTO toDTO(Movimentacao m)`  
Converte entidade `Movimentacao` em `MovimentacaoDTO`, incluindo ID do setor (null se não houver) e todos os campos de saldo, datas, lote e validade.

**Linha 210:** `}`  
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
- **Erros:** 400 (`ValidationException` — tipo inválido, data futura, validade anterior, quantidade UN fracionária, saída sem setor, lote/validade em saída; `@Positive` — quantidade nula/zero/negativa), 404 (`NotFoundIdException` — insumo/setor/usuário/movimentação não encontrado), 409 (`EntidadeInativaException` — insumo/setor inativo; `EstoqueInsuficienteException` — saldo insuficiente).
