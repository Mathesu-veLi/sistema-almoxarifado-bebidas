# Explicação da classe `MovimentacaoRequest`

**Caminho:** `src/main/java/com/senai/bebidas/dto/MovimentacaoRequest.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO de entrada (Request) — dados que o cliente envia para registrar uma movimentação  
**Usado em:** `POST /api/movimentacoes`

## Resumo para quem não sabe nada de código

Este é o "formulário de lançamento de estoque" que o front-end preenche para registrar uma entrada ou saída de insumo. Ele contém insumo, tipo, quantidade, setor (para saídas), data operacional, lote e validade (para entradas). **Não recebe o ID do usuário** (isso vem do JWT) nem os saldos anterior/atual (são calculados pelo servidor). Os campos têm validações: insumo, tipo, quantidade e data operacional são obrigatórios; a quantidade deve ser maior que zero.

---

## Explicação linha por linha (sem imports)

**Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 14:** `public class MovimentacaoRequest {`  
Declara a classe.

**Linha 16-17:**  
`@NotNull(message = "O campo insumoId é obrigatório")`  
`private Long insumoId;`  
O ID do insumo é obrigatório.

**Linha 19-20:**  
`@NotNull(message = "O campo tipo é obrigatório")`  
`private String tipo;`  
O tipo é obrigatório (deve ser "ENTRADA" ou "SAIDA", validado no serviço).

**Linha 22-25:**  
`@NotNull(message = "O campo quantidade é obrigatório")`  
`@Positive(message = "A quantidade deve ser maior que zero")`  
`@Digits(integer = 12, fraction = 3, message = "A quantidade deve ter no máximo 3 casas decimais")`  
`private BigDecimal quantidade;`  
A quantidade é obrigatória, deve ser estritamente positiva (RN-02) e ter no máximo 3 casas decimais.

**Linha 27:** `private Long setorId;`  
ID do setor. Obrigatório para saídas (RN-06), opcional para entradas.

**Linha 29-30:**  
`@NotNull(message = "O campo dataMovimentacao é obrigatório")`  
`private LocalDate dataMovimentacao;`  
A data operacional é obrigatória e não pode ser futura (RN-13, validado no serviço).

**Linha 32-33:**  
`@Size(max = 50, message = "O lote deve ter no máximo 50 caracteres")`  
`private String lote;`  
Lote do insumo (opcional, no máximo 50 caracteres, apenas para entradas — RN-06).

**Linha 35:** `private LocalDate validade;`  
Data de validade do lote (opcional, apenas para entradas — RN-06).

**Linha 95:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Campos JSON de entrada:** `insumoId`, `tipo`, `quantidade`, `setorId`, `dataMovimentacao`, `lote`, `validade`.
- **Não recebe:** `usuarioId` (vem do JWT), `saldoAnterior`, `saldoAtual` (calculados pelo servidor).
- **RN-02:** Quantidade positiva e compatível com a unidade do insumo.
- **RN-06:** SAIDA exige setor ativo; ENTRADA pode ter lote e validade opcionais.
- **RN-13:** Data operacional não pode ser futura.
- **RN-07:** Não há edição ou exclusão de movimentação (apenas registro via POST).
