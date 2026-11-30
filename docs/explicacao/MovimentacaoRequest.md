# Explicação da classe `MovimentacaoRequest`

**Caminho:** `src/main/java/com/senai/bebidas/dto/MovimentacaoRequest.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO de entrada (Request) — dados que o cliente envia para registrar uma movimentação  
**Usado em:** `POST /api/movimentacoes`

## Resumo para quem não sabe nada de código

Este é o "formulário de lançamento de estoque" que o front-end preenche para registrar uma entrada ou saída de insumo. Ele contém insumo, tipo, quantidade, setor (para saídas), data operacional, lote e validade (para entradas). **Não recebe o ID do usuário** (isso vem do JWT) nem os saldos anterior/atual (são calculados pelo servidor). Os campos têm validações: insumo, tipo, quantidade e data operacional são obrigatórios; a quantidade deve ser maior que zero.

---

## Explicação linha por linha (sem imports)

**Linha 11-17:** `@Getter`, `@Setter`, `@NoArgsConstructor` (Lombok)  
Gera métodos de leitura/escrita e construtor vazio. Comentário no cabeçalho explica que o DTO não recebe `usuarioId` (vem do JWT) nem `saldoAnterior`/`saldoAtual` (calculados pelo servidor).

**Linha 18:** `public class MovimentacaoRequest {`  
Declara a classe.

**Linha 20-21:**  
`@NotNull(message = "O campo insumoId e obrigatorio")`  
`private Long insumoId;`  
O ID do insumo é obrigatório.

**Linha 23-24:**  
`@NotNull(message = "O campo tipo e obrigatorio")`  
`private String tipo;`  
O tipo é obrigatório (deve ser "ENTRADA" ou "SAIDA", validado no serviço).

**Linha 26-28:**  
`@NotNull(message = "O campo quantidade e obrigatorio")`  
`@Positive(message = "A quantidade deve ser maior que zero")`  
`private BigDecimal quantidade;`  
A quantidade é obrigatória e deve ser estritamente positiva (RN-02).

**Linha 30:** `private Long setorId;`  
ID do setor. Obrigatório para saídas (RN-06), opcional para entradas.

**Linha 32-33:**  
`@NotNull(message = "O campo dataMovimentacao e obrigatorio")`  
`private LocalDate dataMovimentacao;`  
A data operacional é obrigatória e não pode ser futura (RN-13, validado no serviço).

**Linha 35:** `private String lote;`  
Lote do insumo (opcional, apenas para entradas — RN-06).

**Linha 37:** `private LocalDate validade;`  
Data de validade do lote (opcional, apenas para entradas — RN-06).

**Linha 38:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Campos JSON de entrada:** `insumoId`, `tipo`, `quantidade`, `setorId`, `dataMovimentacao`, `lote`, `validade`.
- **Não recebe:** `usuarioId` (vem do JWT), `saldoAnterior`, `saldoAtual` (calculados pelo servidor).
- **RN-02:** Quantidade positiva e compatível com a unidade do insumo.
- **RN-06:** SAIDA exige setor ativo; ENTRADA pode ter lote e validade opcionais.
- **RN-13:** Data operacional não pode ser futura.
- **RN-07:** Não há edição ou exclusão de movimentação (apenas registro via POST).
