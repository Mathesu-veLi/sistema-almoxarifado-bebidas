# Explicação da classe `InsumoService`

**Caminho:** `src/main/java/com/senai/bebidas/service/InsumoService.java`  
**Pacote:** `com.senai.bebidas.service`  
**Tipo:** Service (regras de negócio) — gerencia cadastro, consulta, atualização e exclusão/inativação de insumos  
**Camada:** Service

## Resumo para quem não sabe nada de código

Este serviço contém as regras de negócio dos insumos (matérias-primas e produtos da indústria de bebidas). Ele:

1. **Cadastra** um insumo, verificando se o fornecedor existe e está ativo, validando a unidade de medida e o estoque mínimo, e definindo o saldo inicial como zero (RN-01).
2. **Busca por ID** um insumo (inclui inativos).
3. **Lista** insumos, aceitando filtro por nome (parcial, ignora maiúsculas/minúsculas — RN-16) e filtro por situação ativa (`?ativo=true|false|todos`). Ordenados por nome (banco).
4. **Atualiza** um insumo, verificando que a unidade de medida não muda (é imutável), que o fornecedor (se alterado) existe e está ativo, e exigindo o campo `ativo` (permite reativação).
5. **Exclui ou inativa**: se o insumo tiver movimentações vinculadas, inativa logicamente; se não tiver, exclui definitivamente (preserva o histórico — RN-08).
6. Contém um método privado `validarEscala` que verifica se o estoque mínimo tem no máximo 3 casas decimais e se insumos UN não aceitam valores fracionários (RN-02).
7. Converte entidades `Insumo` em DTOs `InsumoDTO`.

---

## Explicação linha por linha (sem imports)

**Linha 24-28:** `@Service` e construtor escrito manualmente (sem Lombok).
Injeta `InsumoRepository`, `FornecedorRepository` e `MovimentacaoRepository`.

**Linha 30-51:** `@Transactional public InsumoDTO cadastrar(InsumoRequest request) {`  
- **Linha 34-35:** Busca o fornecedor pelo ID. Se não existir, lança `NotFoundIdException("Fornecedor não encontrado")` (404).  
- **Linha 36-38:** Se o fornecedor estiver inativo, lança `EntidadeInativaException("Fornecedor inativo não pode ser atribuído a um insumo")` (409 — RN-11).  
- **Linha 40:** `validarEscala(...)` — Valida a escala do estoque mínimo (ver método privado abaixo).  
- **Linha 42-47:** Cria um novo `Insumo` pelo construtor da entidade `new Insumo(nome, unidadeMedida, estoqueMinimo, fornecedor)`. Define `quantidadeAtual = BigDecimal.ZERO` (saldo começa em zero — RN-01) e `ativo = true`.  
- **Linha 48-50:** Salva no banco e devolve o DTO.

**Linha 53-59:** `@Transactional(readOnly = true) public InsumoDTO buscarPorId(Long id) {`  
Busca o insumo pelo ID com `NotFoundIdException("Insumo não encontrado")` (404). Converte para DTO e devolve. Inativos também são retornados por ID.

**Linha 56-68:** `@Transactional(readOnly = true) public List<InsumoDTO> listar(String nome, String ativo) {`  
- **Linha 58:** `Boolean filtro = FiltroAtivo.interpretar(ativo);` — Interpreta o parâmetro `?ativo`.
- **Linha 60-67:** Busca insumos usando o repository com filtro de nome (parcial, ignora caixa — RN-16) e filtro de ativo. A consulta já ordena por nome crescente (contrato).
- **Linha 67:** Converte para DTOs e devolve.

**Linha 70-98:** `@Transactional public InsumoDTO atualizar(Long id, InsumoRequest request) {`  
- Busca o insumo pelo ID (404 se não existir).
- **Linha 76-78:** Se a unidade de medida mudou, lança `BusinessException("A unidadeMedida é imutável e não pode ser alterada")` (409). A unidade não pode mudar após a criação.
- **Linha 80-87:** Se o `fornecedorId` foi informado e é diferente do atual, busca o novo fornecedor (404 se não existir) e verifica se está ativo (409 se inativo — RN-11). Atualiza o fornecedor.
- **Linha 88:** Atualiza o nome.
- **Linha 90:** `validarEscala(...)` — Valida a escala do novo estoque mínimo.
- **Linha 91:** Atualiza o estoque mínimo.
- **Linha 92-94:** Se `ativo` for null, lança `ValidationException("O campo ativo é obrigatório")` (400).
- **Linha 95-97:** Atualiza `ativo`, salva, converte para DTO, devolve. Permite reativação.

**Linha 100-113:** `@Transactional public void excluirOuInativar(Long id) {`  
- Busca o insumo pelo ID (404 se não existir).
- **Linha 105:** `boolean temVinculos = movimentacaoRepository.existsByInsumoId(id);` — Verifica se existem movimentações deste insumo.
- **Linha 107-109:** Se há vínculos, inativa logicamente (`setAtivo(false)` e salva). Preserva o histórico (RN-08).
- **Linha 110-112:** Se não há vínculos, exclui definitivamente.
- Responde 204 sem corpo (tratado no controller).

**Linha 115-125:** `private void validarEscala(String unidadeMedida, BigDecimal estoqueMinimo) {`  
Método privado que valida o estoque mínimo:
- Se `estoqueMinimo` não for nulo:
  - Calcula o número de casas decimais (`scale`). Se for maior que 3, lança `BusinessException("O estoqueMinimo não pode ter mais de 3 casas decimais")` (409 — RN-02).
  - Se a unidade for "UN" e houver casas decimais (scale > 0), lança `BusinessException("Insumo UN não aceita valores fracionários no estoqueMinimo")` (409 — RN-02: UN é inteira).

**Linha 127-137:** `private InsumoDTO toDTO(Insumo i) {`  
Converte entidade `Insumo` em `InsumoDTO`, incluindo o ID do fornecedor (`i.getFornecedor().getId()`).

**Linha 138:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoints:** 5 do grupo Insumos (POST, GET lista, GET por ID, PUT, DELETE).
- **RN-01:** `quantidadeAtual` começa em zero (`BigDecimal.ZERO`) e só muda por movimentações.
- **RN-02:** UN inteira; KG/L até 3 casas decimais. Validadas por `validarEscala`.
- **RN-09:** Insumos inativos consultáveis por ID; listagens mostram ativos por padrão, aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** Pode ser reativado pelo PUT.
- **RN-11:** Cada insumo tem um único fornecedor principal; fornecedor deve existir e estar ativo.
- **RN-16:** Pesquisa de insumos por nome é parcial e ignora caixa (`LOWER` + `LIKE` no repository).
- **DELETE:** Exclusão definitiva se não houver movimentações; caso contrário, inativação lógica (RN-08). Responder 204 sem corpo.
- **Erros:** 400 (`ValidationException` — ativo obrigatório), 404 (`NotFoundIdException` — insumo/fornecedor não encontrado), 409 (`BusinessException` — unidade imutável, estoqueMinimo inválido, UN fracionária; `EntidadeInativaException` — fornecedor inativo).
