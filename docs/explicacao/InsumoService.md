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
4. **Atualiza** um insumo, impedindo a troca de unidade de medida **apenas se já houver movimentação**, verificando que o fornecedor (se alterado) existe e está ativo, e exigindo o campo `ativo` (permite reativação).
5. **Exclui ou inativa**: se o insumo tiver movimentações vinculadas, inativa logicamente; se não tiver, exclui definitivamente (preserva o histórico — RN-08).
6. Contém um método privado `validarEscala` que verifica se o estoque mínimo tem no máximo 3 casas decimais e se insumos UN não aceitam valores fracionários (RN-02).
7. Converte entidades `Insumo` em DTOs `InsumoDTO`.

---

## Explicação linha por linha (sem imports)

**Linha 21:** `@Service`  
Marca a classe como serviço gerenciado pelo Spring.

**Linha 24-26:**  
`private final InsumoRepository insumoRepository;`  
`private final FornecedorRepository fornecedorRepository;`  
`private final MovimentacaoRepository movimentacaoRepository;`  
Injeta os repositórios de insumo, fornecedor e movimentação.

**Linha 28-32:** Construtor escrito manualmente (sem Lombok), que injeta os três repositórios.

**Linha 34-53:** `cadastrar`  
- **Linha 36-37:** Busca o fornecedor pelo ID. Se não existir, lança `NotFoundIdException("Fornecedor não encontrado")` (404).
- **Linha 38-40:** Se o fornecedor estiver inativo, lança `EntidadeInativaException("Fornecedor inativo não pode ser atribuído a um insumo")` (409 — RN-11).
- **Linha 42:** `validarEscala(...)` — Valida a escala do estoque mínimo (ver método privado abaixo).
- **Linha 44-49:** Cria um novo `Insumo` pelo construtor da entidade `new Insumo(nome, unidadeMedida, estoqueMinimo, fornecedor)`. Define `quantidadeAtual = BigDecimal.ZERO` (saldo começa em zero — RN-01) e `ativo = true`.
- **Linha 50-52:** Salva no banco e devolve o DTO.

**Linha 55-61:** `buscarPorId`  
Busca o insumo pelo ID com `NotFoundIdException("Insumo não encontrado")` (404). Converte para DTO e devolve. Inativos também são retornados por ID.

**Linha 63-70:** `listar`  
- **Linha 65:** `Boolean filtro = FiltroAtivo.interpretar(ativo);` — Interpreta o parâmetro `?ativo` (ausente = apenas ativos; `todos` = sem filtro; valor inválido gera 400).
- **Linha 67:** Busca insumos usando o repository com filtro de nome (parcial, ignora caixa — RN-16) e filtro de ativo. A consulta já ordena por nome crescente (contrato).
- **Linha 69:** Converte para DTOs e devolve.

**Linha 72-106:** `atualizar`  
- **Linha 74-75:** Busca o insumo pelo ID (404 se não existir).
- **Linha 77-80:** Se a unidade mudou **e já existe movimentação** para o insumo, lança `BusinessException("A unidadeMedida é imutável após existir movimentação")` (409). Sem movimentações, a unidade pode ser alterada.
- **Linha 82-90:** Se o `fornecedorId` foi informado e é diferente do atual, busca o novo fornecedor (404 se não existir) e verifica se está ativo (409 se inativo — RN-11). Atualiza o fornecedor.
- **Linha 91:** Atualiza o nome.
- **Linha 93:** `validarEscala(...)` — Valida a escala do novo estoque mínimo.
- **Linha 94-96:** Se a unidade mudou (e não havia movimentação), atualiza a unidade.
- **Linha 97:** Atualiza o estoque mínimo.
- **Linha 98-100:** Se `ativo` for null, lança `ValidationException("O campo ativo é obrigatório")` (400).
- **Linha 102-105:** Atualiza `ativo`, salva, converte para DTO e devolve. Permite reativação.

**Linha 108-121:** `excluirOuInativar`  
- **Linha 110-111:** Busca o insumo pelo ID (404 se não existir).
- **Linha 113:** `boolean temVinculos = movimentacaoRepository.existsByInsumoId(id);` — Verifica se existem movimentações deste insumo.
- **Linha 115-120:** Se há vínculos, inativa logicamente (`setAtivo(false)` e salva). Preserva o histórico (RN-08). Se não há vínculos, exclui definitivamente.
- Responde 204 sem corpo (tratado no controller).

**Linha 123-133:** `private void validarEscala(String unidadeMedida, BigDecimal estoqueMinimo)`  
Método privado que valida o estoque mínimo:
- Se `estoqueMinimo` não for nulo:
  - Calcula o número de casas decimais (`scale`). Se for maior que 3, lança `ValidationException("O estoqueMinimo não pode ter mais de 3 casas decimais")` (400 — RN-02).
  - Se a unidade for "UN" e houver casas decimais (scale > 0), lança `ValidationException("Insumo UN não aceita valores fracionários no estoqueMinimo")` (400 — RN-02: UN é inteira).

**Linha 135-145:** `private InsumoDTO toDTO(Insumo i)`  
Converte entidade `Insumo` em `InsumoDTO`, incluindo o ID do fornecedor (`i.getFornecedor().getId()`).

**Linha 146:** `}`  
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
- **Erros:** 400 (`ValidationException` — ativo obrigatório, estoque mínimo com mais de 3 casas, UN fracionária), 404 (`NotFoundIdException` — insumo/fornecedor não encontrado), 409 (`BusinessException` — unidade imutável após movimentação; `EntidadeInativaException` — fornecedor inativo).
