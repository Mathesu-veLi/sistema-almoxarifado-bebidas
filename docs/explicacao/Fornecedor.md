# Explicação da classe `Fornecedor`

**Caminho:** `src/main/java/com/senai/bebidas/entity/Fornecedor.java`  
**Pacote:** `com.senai.bebidas.entity`  
**Tipo:** Entidade JPA — mapeia a tabela `fornecedores` do banco de dados  
**Camada:** Entidade (persistência)

## Resumo para quem não sabe nada de código

Esta classe representa um fornecedor no banco de dados. Cada atributo da classe corresponde a uma coluna da tabela `fornecedores`. O Spring Data JPA/Hibernate usa esta classe para salvar, buscar, atualizar e excluir fornecedores no banco (H2 em execução, MySQL apenas no schema de modelagem). É a representação "interna" do fornecedor (diferente do `FornecedorDTO`, que é o que sai para o cliente).

---

## Explicação linha por linha (sem imports)

**Linha 13:** `@Entity`  
Diz ao Hibernate que esta classe é uma entidade JPA, ou seja, corresponde a uma tabela do banco de dados.

**Linha 14:** `@Table(name = "fornecedores")`  
Define o nome da tabela no banco: `fornecedores`.

**Linha 15-16:** **Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 17:** **Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 18:** `public class Fornecedor {`  
Declara a classe.

**Linha 20-23:**  
`@Id` — Define este campo como a chave primária (PK) da tabela.  
`@GeneratedValue(strategy = GenerationType.IDENTITY)` — O banco gera o ID automaticamente (auto-incremento).  
`@Column(name = "id")` — Mapeia para a coluna `id`.  
`private Long id;` — Identificador único do fornecedor.

**Linha 25-26:**  
`@Column(name = "nome", nullable = false, length = 150)` — Coluna `nome`, não pode ser nula, máximo 150 caracteres.  
`private String nome;` — Nome do fornecedor.

**Linha 28-29:**  
`@Column(name = "cnpj", nullable = false, length = 14, unique = true)` — Coluna `cnpj`, não pode ser nula, máximo 14 caracteres, deve ser única (não pode repetir).  
`private String cnpj;` — CNPJ do fornecedor.

**Linha 31-32:**  
`@Column(name = "telefone", length = 20)` — Coluna `telefone`, máximo 20 caracteres, pode ser nula (opcional).  
`private String telefone;` — Telefone do fornecedor.

**Linha 34-35:**  
`@Column(name = "ativo", nullable = false)` — Coluna `ativo`, não pode ser nula.  
`private boolean ativo = true;` — Indica se está ativo (true) ou inativado logicamente (false). Padrão: true.

**Linha 36:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Tabela:** `fornecedores`.
- **Colunas:** `id`, `nome`, `cnpj`, `telefone`, `ativo`.
- **CNPJ único:** `@Column(unique = true)` impede cadastro de CNPJ duplicado.
- **RN-09:** Fornecedores inativos continuam consultáveis por ID.
- **RN-10:** Pode ser reativado pelo PUT (campo `ativo`).
- **RN-11:** Cada insumo tem um único fornecedor principal (relacionamento ManyToOne de `Insumo` para `Fornecedor`).
- **Exclusão:** Definitiva se não houver vínculos; caso contrário, inativação lógica (`ativo = false`).
