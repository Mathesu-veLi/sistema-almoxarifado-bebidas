# Explicação da classe `Insumo`

**Caminho:** `src/main/java/com/senai/bebidas/entity/Insumo.java`  
**Pacote:** `com.senai.bebidas.entity`  
**Tipo:** Entidade JPA — mapeia a tabela `insumos` do banco de dados  
**Camada:** Entidade (persistência)

## Resumo para quem não sabe nada de código

Esta classe representa um insumo (matéria-prima ou produto usado na fabricação de bebidas) no banco de dados. Cada atributo corresponde a uma coluna da tabela `insumos`. Ela tem um relacionamento com a tabela de fornecedores (um insumo tem um fornecedor principal). O saldo (`quantidadeAtual`) começa em zero e só muda por movimentações (RN-01). Esta é a representação "interna" do insumo no banco.

---

## Explicação linha por linha (sem imports)

**Linha 16:** `@Entity`  
Diz ao Hibernate que esta classe é uma entidade JPA (corresponde a uma tabela do banco).

**Linha 17:** `@Table(name = "insumos")`  
Define o nome da tabela no banco: `insumos`.

**Linha 18:** `public class Insumo {`  
Declara a classe.

**Linha 20-22:** `public enum UnidadeMedida {`  
Enumeração interna (declarada em várias linhas) que define as unidades de medida permitidas: UN (unidade), KG (quilograma), L (litro).

**Linha 24-27:**  
`@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, `@Column(name = "id")`  
Chave primária auto-incremento.  
`private Long id;` — ID do insumo.

**Linha 29-30:**  
`@Column(name = "nome", nullable = false, length = 150)`  
`private String nome;` — Nome do insumo (ex: "Açúcar refinado").

**Linha 32-34:**  
`@Column(name = "unidade_medida", nullable = false)`  
`@Enumerated(EnumType.STRING)` — Salva o enum como texto ("UN", "KG" ou "L") no banco, não como número.  
`private UnidadeMedida unidadeMedida;` — Unidade de medida.

**Linha 36-37:**  
`@Column(name = "quantidade_atual", nullable = false, precision = 15, scale = 3)` — Coluna com precisão 15 e 3 casas decimais.  
`private BigDecimal quantidadeAtual = BigDecimal.ZERO;` — Saldo atual, começa em zero (RN-01).

**Linha 39-40:**  
`@Column(name = "estoque_minimo", nullable = false, precision = 15, scale = 3)`  
`private BigDecimal estoqueMinimo;` — Estoque mínimo para alerta.

**Linha 42-44:**  
`@ManyToOne` — Relacionamento "muitos para um": muitos insumos podem ter o mesmo fornecedor.  
`@JoinColumn(name = "fornecedor_id", nullable = false)` — Coluna FK `fornecedor_id`, não pode ser nula (todo insumo tem fornecedor).  
`private Fornecedor fornecedor;` — Objeto fornecedor relacionado.

**Linha 46-47:**  
`@Column(name = "ativo", nullable = false)`  
`private boolean ativo = true;` — Ativo por padrão.

**Linha 49-123:** Construtores e getters/setters escritos manualmente, sem Lombok.

**Linha 125-137:** `public BigDecimal movimentarEstoque(Movimentacao.Tipo tipo, BigDecimal quantidade)`  
Aplica a entrada (soma) ou a saída (subtração) ao saldo. Na saída, se o novo saldo ficar negativo, lança `EstoqueInsuficienteException` e não altera o saldo.

**Linha 138:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Tabela:** `insumos`.
- **Colunas:** `id`, `nome`, `unidade_medida`, `quantidade_atual`, `estoque_minimo`, `fornecedor_id`, `ativo`.
- **RN-01:** `quantidadeAtual` começa em zero (`BigDecimal.ZERO`) e só muda por movimentações.
- **RN-02:** UN inteira; KG/L até 3 casas decimais (`scale = 3`).
- **RN-09:** Insumos inativos consultáveis por ID; listagens mostram ativos por padrão.
- **RN-10:** Pode ser reativado pelo PUT.
- **RN-11:** Cada insumo tem um único fornecedor principal (`@ManyToOne` + `@JoinColumn`).
- **RN-12:** Alerta quando `quantidadeAtual <= estoqueMinimo`.
