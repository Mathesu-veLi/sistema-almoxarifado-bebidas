# Explicação da interface `FornecedorRepository`

**Caminho:** `src/main/java/com/senai/bebidas/repository/FornecedorRepository.java`  
**Pacote:** `com.senai.bebidas.repository`  
**Tipo:** Repository (acesso ao banco) — interface Spring Data JPA para a entidade `Fornecedor`  
**Camada:** Repository (persistência)

## Resumo para quem não sabe nada de código

Este é um "acesso ao banco de dados" para fornecedores. Ele é uma interface (não uma classe comum) que estende `JpaRepository`, o que significa que o Spring cria automaticamente os métodos para salvar, buscar, atualizar e excluir fornecedores no banco MySQL, sem que alguém precise escrever SQL. Além desses métodos automáticos, esta interface declara métodos personalizados: verificar se um CNPJ já existe, e listar fornecedores apenas ativos ou apenas inativos.

---

## Explicação linha por linha (sem imports)

**Linha 11:** `@Repository`  
Marca esta interface como um componente de acesso a dados do Spring. O Spring reconhece e gerencia automaticamente.

**Linha 12:** `public interface FornecedorRepository extends JpaRepository<Fornecedor, Long>, JpaSpecificationExecutor<Fornecedor> {`  
Declara a interface. Ela estende:
- `JpaRepository<Fornecedor, Long>`: fornece métodos automáticos de CRUD (salvar, buscar por ID, deletar, etc.) para a entidade `Fornecedor`, usando `Long` como tipo do ID.
- `JpaSpecificationExecutor<Fornecedor>`: permite fazer consultas mais complexas e dinâmicas (usadas pelo serviço de movimentação, por exemplo).

**Linha 14:** `boolean existsByCnpj(String cnpj);`  
Método derivado do Spring Data. O Spring cria automaticamente uma consulta SQL que verifica se já existe um fornecedor com esse CNPJ. Retorna `true` se existir, `false` se não. Usado para impedir CNPJ duplicado.

**Linha 16-17:**  
`@Query("SELECT f FROM Fornecedor f WHERE f.ativo = true")`  
`List<Fornecedor> findByAtivoTrue();`  
Consulta JPQL (Java Persistence Query Language) que busca todos os fornecedores ativos. Retorna uma lista.

**Linha 19-20:**  
`@Query("SELECT f FROM Fornecedor f WHERE f.ativo = false")`  
`List<Fornecedor> findByAtivoFalse();`  
Consulta JPQL que busca todos os fornecedores inativos (inativados logicamente). Retorna uma lista.

**Linha 21:** `}`  
Fecha a interface.

---

## Relação com o contrato da API e regras de negócio

- **Entidade gerenciada:** `Fornecedor`.
- **Métodos automáticos do JpaRepository:** `save`, `findById`, `findAll`, `delete`, `existsById`, etc.
- **existsByCnpj:** Usado no `FornecedorService` para impedir CNPJ duplicado (regra de negócio).
- **findByAtivoTrue / findByAtivoFalse:** Usados para listar fornecedores apenas ativos ou apenas inativos, conforme o filtro `?ativo`.
- **RN-09:** Fornecedores inativos continuam consultáveis por ID (método `findById` do JpaRepository retorna inativos também).
- **RN-10:** Reativação pelo PUT (salva com `ativo = true`).
