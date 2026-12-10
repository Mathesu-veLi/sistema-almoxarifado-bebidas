# Explicação da classe `Movimentacao`

**Caminho:** `src/main/java/com/senai/bebidas/entity/Movimentacao.java`  
**Pacote:** `com.senai.bebidas.entity`  
**Tipo:** Entidade JPA — mapeia a tabela `movimentacoes` do banco de dados  
**Camada:** Entidade (persistência)

## Resumo para quem não sabe nada de código

Esta classe representa uma movimentação de estoque (entrada ou saída de um insumo) no banco de dados. Cada atributo corresponde a uma coluna da tabela `movimentacoes`. Ela tem relacionamentos com três outras tabelas: insumo (qual produto), setor (qual área, para saídas) e usuário (quem lançou). É o histórico imutável de estoque: uma vez gravada, nunca é editada nem excluída (RN-07). Esta é a representação "interna" da movimentação no banco.

---

## Explicação linha por linha (sem imports)

**Linha 17:** `@Entity`  
Diz ao Hibernate que esta classe é uma entidade JPA.

**Linha 18:** `@Table(name = "movimentacoes")`  
Define o nome da tabela no banco: `movimentacoes`.

**Linha 19:** `public class Movimentacao {`  
Declara a classe.

**Linha 21-23:** `public enum Tipo {`  
Enumeração interna (declarada em várias linhas) com os dois tipos de movimentação: `ENTRADA` e `SAIDA`.

**Linha 25-28:**  
`@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, `@Column(name = "id")`  
Chave primária auto-incremento.  
`private Long id;` — ID da movimentação.

**Linha 30-32:**  
`@ManyToOne` — Relacionamento com insumo.  
`@JoinColumn(name = "insumo_id", nullable = false)` — FK `insumo_id`, obrigatória.  
`private Insumo insumo;` — Insumo afetado.

**Linha 34-36:**  
`@Column(name = "tipo", nullable = false)`  
`@Enumerated(EnumType.STRING)` — Salva "ENTRADA" ou "SAIDA" como texto.  
`private Tipo tipo;` — Tipo da movimentação.

**Linha 38-39:**  
`@Column(name = "quantidade", nullable = false, precision = 15, scale = 3)`  
`private BigDecimal quantidade;` — Quantidade movimentada (sempre positiva).

**Linha 41-43:**  
`@ManyToOne` — Relacionamento com setor.  
`@JoinColumn(name = "setor_id", nullable = true)` — FK `setor_id`, pode ser nula (entradas não têm setor obrigatório).  
`private Setor setor;` — Setor (obrigatório para saídas — RN-06).

**Linha 45-47:**  
`@ManyToOne` — Relacionamento com usuário.  
`@JoinColumn(name = "usuario_id", nullable = false)` — FK `usuario_id`, obrigatória.  
`private Usuario usuario;` — Usuário que lançou a movimentação.

**Linha 49-50:**  
`@Column(name = "data_movimentacao", nullable = false)`  
`private LocalDate dataMovimentacao;` — Data operacional informada pelo cliente (não pode ser futura — RN-13).

**Linha 52-53:**  
`@Column(name = "data_registro", nullable = false)`  
`private OffsetDateTime dataRegistro;` — Data/hora real do registro pelo servidor, com fuso horário (o H2/MySQL mapeia `OffsetDateTime` nativamente).

**Linha 55-56:**  
`@Column(name = "lote", length = 50)`  
`private String lote;` — Lote do insumo (opcional, apenas entradas — RN-06).

**Linha 58-59:**  
`@Column(name = "validade")`  
`private LocalDate validade;` — Data de validade (opcional, apenas entradas — RN-06).

**Linha 61-62:**  
`@Column(name = "saldo_anterior", nullable = false, precision = 15, scale = 3)`  
`private BigDecimal saldoAnterior;` — Saldo do insumo antes desta movimentação.

**Linha 64-65:**  
`@Column(name = "saldo_atual", nullable = false, precision = 15, scale = 3)`  
`private BigDecimal saldoAtual;` — Saldo do insumo depois desta movimentação.

**Linha 67-84:** Construtor padrão e construtor completo, escritos manualmente (sem Lombok).

**Linha 86-180:** Getters e setters escritos manualmente.

**Linha 181:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Tabela:** `movimentacoes`.
- **Colunas:** `id`, `insumo_id`, `tipo`, `quantidade`, `setor_id`, `usuario_id`, `data_movimentacao`, `data_registro`, `lote`, `validade`, `saldo_anterior`, `saldo_atual`.
- **RN-01:** Saldo começa em zero, muda apenas por ENTRADA ou SAIDA.
- **RN-04:** Histórico e atualização de saldo são uma única operação transacional.
- **RN-05:** Registra usuário autenticado, data operacional, data/hora real do registro, saldos anterior e posterior.
- **RN-06:** SAIDA exige setor ativo; ENTRADA pode ter lote e validade opcionais.
- **RN-07:** Histórico imutável: não existem endpoints de edição ou exclusão.
- **Relacionamentos:** Insumo (obrigatório), Setor (opcional), Usuário (obrigatório).
