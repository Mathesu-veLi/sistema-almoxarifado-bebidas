# Explicação da classe `Setor`

**Caminho:** `src/main/java/com/senai/bebidas/entity/Setor.java`  
**Pacote:** `com.senai.bebidas.entity`  
**Tipo:** Entidade JPA — mapeia a tabela `setores` do banco de dados  
**Camada:** Entidade (persistência)

## Resumo para quem não sabe nada de código

Esta classe representa um setor (departamento ou área da empresa) no banco de dados. Cada atributo corresponde a uma coluna da tabela `setores`. Setores são usados nas saídas de insumos: uma saída exige um setor ativo (RN-06). Esta é a representação "interna" do setor no banco.

---

## Explicação linha por linha (sem imports)

**Linha 10:** `@Entity`  
Diz ao Hibernate que esta classe é uma entidade JPA.

**Linha 11:** `@Table(name = "setores")`  
Define o nome da tabela no banco: `setores`.

**Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 12:** `public class Setor {`  
Declara a classe.

**Linha 14-17:**  
`@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, `@Column(name = "id")`  
Chave primária auto-incremento.  
`private Long id;` — ID do setor.

**Linha 19-20:**  
`@Column(name = "nome", nullable = false, length = 150)`  
`private String nome;` — Nome do setor (ex: "Produção", "Estoque").

**Linha 22-23:**  
`@Column(name = "descricao", length = 255)`  
`private String descricao;` — Descrição do setor (opcional, máximo 255 caracteres).

**Linha 25-26:**  
`@Column(name = "ativo", nullable = false)`  
`private boolean ativo = true;` — Ativo por padrão.

**Linha 67:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Tabela:** `setores`.
- **Colunas:** `id`, `nome`, `descricao`, `ativo`.
- **RN-06:** SAIDA de insumo exige setor ativo.
- **RN-09:** Setores inativos continuam consultáveis por ID; listagens mostram ativos por padrão, aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** Pode ser reativado pelo PUT (campo `ativo`).
- **Exclusão:** Definitiva se não houver movimentações vinculadas; caso contrário, inativação lógica.
