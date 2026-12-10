# Explicação da classe `MovimentacaoDTO`

**Caminho:** `src/main/java/com/senai/bebidas/dto/MovimentacaoDTO.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO — transporta dados de movimentação entre servidor e cliente  
**Usado em:** `POST`, `GET` (lista), `GET` por ID de `/api/movimentacoes`

## Resumo para quem não sabe nada de código

Este é um "pacote de dados" que representa uma movimentação de estoque (entrada ou saída de um insumo). Ele contém todos os dados importantes: quem fez (usuário), qual insumo, qual tipo (entrada/saída), qual quantidade, qual setor (para saídas), a data operacional, a data/hora real do registro, lote e validade (para entradas), e os saldos antes e depois da movimentação. É usado para devolver ao cliente o resultado de uma movimentação ou o histórico.

---

## Explicação linha por linha (sem imports)

**Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 8:** `public class MovimentacaoDTO {`  
Declara a classe.

**Linha 10:** `private Long id;`  
Identificador único da movimentação no banco.

**Linha 11:** `private Long insumoId;`  
ID do insumo afetado pela movimentação.

**Linha 12:** `private String tipo;`  
Tipo da movimentação: "ENTRADA" ou "SAIDA".

**Linha 13:** `private BigDecimal quantidade;`  
Quantidade movimentada (sempre positiva).

**Linha 14:** `private Long setorId;`  
ID do setor (obrigatório para saídas, opcional/nulo para entradas).

**Linha 15:** `private Long usuarioId;`  
ID do usuário autenticado que fez a movimentação.

**Linha 16:** `private LocalDate dataMovimentacao;`  
Data operacional informada pelo cliente (não pode ser futura — RN-13).

**Linha 18-19:**  
`@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")`  
`private OffsetDateTime dataRegistro;`  
Data e hora real em que o servidor registrou a movimentação, com fuso horário. Formatada como string ISO 8601 no JSON.

**Linha 21:** `private String lote;`  
Lote do insumo (opcional, apenas para entradas — RN-06).

**Linha 22:** `private LocalDate validade;`  
Data de validade do lote (opcional, apenas para entradas — RN-06).

**Linha 23:** `private BigDecimal saldoAnterior;`  
Saldo do insumo antes desta movimentação.

**Linha 24:** `private BigDecimal saldoAtual;`  
Saldo do insumo depois desta movimentação.

**Linha 141:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Campos JSON:** `id`, `insumoId`, `tipo`, `quantidade`, `setorId`, `usuarioId`, `dataMovimentacao`, `dataRegistro`, `lote`, `validade`, `saldoAnterior`, `saldoAtual`.
- **RN-01:** O saldo começa em zero e só muda por ENTRADA ou SAIDA.
- **RN-04:** Histórico e atualização de saldo são uma única operação transacional.
- **RN-05:** Toda movimentação registra usuário autenticado, data operacional, data/hora real do registro e saldos anterior/posterior.
- **RN-06:** SAIDA exige setor ativo; ENTRADA pode ter lote e validade opcionais; não há saldo separado por lote.
- **RN-07:** Movimentações são imutáveis: não existem endpoints de edição ou exclusão.
- **Ordenação do histórico:** `dataRegistro` decrescente e, no empate, `id` decrescente.
- **dataRegistro** tem `@JsonFormat` para garantir o formato ISO 8601 com fuso no JSON.
