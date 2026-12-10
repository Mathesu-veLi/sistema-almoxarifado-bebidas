# Explicação da classe `InsumoDTO`

**Caminho:** `src/main/java/com/senai/bebidas/dto/InsumoDTO.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO — transporta dados de insumo entre servidor e cliente  
**Usado em:** Endpoints de insumos (`GET`, `POST`, `PUT`)

## Resumo para quem não sabe nada de código

Este é um "pacote de dados" que representa um insumo (matéria-prima ou produto usado na fabricação de bebidas) quando ele é enviado ou recebido pela API. Contém ID, nome, unidade de medida, quantidade atual em estoque, estoque mínimo, ID do fornecedor e se está ativo. É usado para devolver dados ao cliente após cadastrar, atualizar ou consultar um insumo.

---

## Explicação linha por linha (sem imports)

**Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 5:** `public class InsumoDTO {`  
Declara a classe.

**Linha 7:** `private Long id;`  
Identificador único do insumo no banco.

**Linha 8:** `private String nome;`  
Nome do insumo (ex: "Açúcar refinado", "Garrafa PET 600ml").

**Linha 9:** `private String unidadeMedida;`  
Unidade de medida: "UN" (unidade), "KG" (quilograma) ou "L" (litro).

**Linha 10:** `private BigDecimal quantidadeAtual;`  
Quantidade atualmente em estoque desse insumo.

**Linha 11:** `private BigDecimal estoqueMinimo;`  
Estoque mínimo abaixo do qual o insumo entra em alerta crítico.

**Linha 12:** `private Long fornecedorId;`  
ID do fornecedor principal desse insumo.

**Linha 13:** `private boolean ativo;`  
Indica se o insumo está ativo (true) ou inativado logicamente (false).

**Linha 83:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Campos JSON:** `id`, `nome`, `unidadeMedida`, `quantidadeAtual`, `estoqueMinimo`, `fornecedorId`, `ativo`.
- **RN-01:** O saldo começa em zero (`quantidadeAtual`) e só muda por movimentações.
- **RN-02:** Quantidades positivas e compatíveis com a unidade (UN inteira; KG/L até 3 casas decimais).
- **RN-09:** Insumos inativos continuam consultáveis por ID; listagens mostram ativos por padrão.
- **RN-10:** Pode ser reativado pelo PUT.
- **RN-11:** Cada insumo tem um único fornecedor principal (`fornecedorId`).
- **RN-12:** Alerta quando `quantidadeAtual <= estoqueMinimo`.
