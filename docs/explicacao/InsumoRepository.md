# Explicação da interface `InsumoRepository`

**Caminho:** `src/main/java/com/senai/bebidas/repository/InsumoRepository.java`  
**Pacote:** `com.senai.bebidas.repository`  
**Tipo:** Repository (acesso ao banco) — interface Spring Data JPA para a entidade `Insumo`  
**Camada:** Repository (persistência)

## Resumo para quem não sabe nada de código

Este é um "acesso ao banco de dados" para insumos. Além dos métodos automáticos do Spring Data JPA (salvar, buscar, deletar, etc.), esta interface declara consultas personalizadas:

1. Buscar insumos por nome (pesquisa parcial, ignora maiúsculas/minúsculas) e filtro de ativo — usado para listar insumos com opção de buscar por nome.
2. Buscar um insumo pelo ID com **lock pessimista** — usado ao registrar movimentações, para impedir que duas saídas simultâneas deixem o saldo negativo (RN-03).
3. Listar insumos ativos ordenados por nome — usado pelo serviço de alertas.
4. Verificar se existe algum insumo vinculado a um fornecedor — usado para decidir se um fornecedor pode ser excluído ou só inativado.

---

## Explicação linha por linha (sem imports)

**Linha 14:** `@Repository`  
Marca como componente de acesso a dados do Spring.

**Linha 15:** `public interface InsumoRepository extends JpaRepository<Insumo, Long>, JpaSpecificationExecutor<Insumo> {`  
Interface que estende `JpaRepository<Insumo, Long>` (CRUD automático para `Insumo` com ID `Long`) e `JpaSpecificationExecutor` (consultas complexas).

**Linha 17-18:**  
`@Query("SELECT i FROM Insumo i WHERE (:nome IS NULL OR LOWER(i.nome) LIKE CONCAT('%', LOWER(:nome), '%')) AND (:ativo IS NULL OR i.ativo = :ativo) ORDER BY i.nome ASC")`  
`List<Insumo> findByNomeAndAtivo(@Param("nome") String nome, @Param("ativo") Boolean ativo);`  
Consulta JPQL personalizada:
- Se `nome` for null, ignora o filtro de nome; senão, busca insumos cujo nome contenha o texto informado, ignorando maiúsculas/minúsculas (`LOWER`).
- Se `ativo` for null, traz todos (ativos e inativos); senão, filtra por ativo ou inativo.
- Ordena por nome crescente (`ORDER BY i.nome ASC`).
- Os `@Param` ligam os parâmetros do método aos parâmetros da consulta JPQL.

**Linha 20-22:**  
`@Lock(LockModeType.PESSIMISTIC_WRITE)`  
`@Query("SELECT i FROM Insumo i WHERE i.id = :id")`  
`Insumo findByIdForUpdate(@Param("id") Long id);`  
Busca um insumo pelo ID com **lock pessimista de escrita**. Isso significa que o banco "trava" o registro enquanto a transação está em andamento, impedindo que outra transação leia ou altere o mesmo insumo simultaneamente. Essencial para evitar saldo negativo com duas saídas ao mesmo tempo (RN-03).

**Linha 24-25:**  
`@Query("SELECT i FROM Insumo i WHERE i.ativo = true")`  
`List<Insumo> findByAtivoTrue(Sort sort);`  
Busca insumos ativos, aceitando um objeto `Sort` para ordenação (usado pelo `AlertaService` para ordenar por nome).

**Linha 27:** `boolean existsByFornecedorId(Long fornecedorId);`  
Método derivado que verifica se existe algum insumo vinculado a um determinado fornecedor. Usado para decidir se o fornecedor pode ser excluído definitivamente ou só inativado.

**Linha 28:** `}`  
Fecha a interface.

---

## Relação com o contrato da API e regras de negócio

- **Entidade gerenciada:** `Insumo`.
- **RN-02:** UN inteira; KG/L até 3 casas (validação no serviço, não no repository).
- **RN-03:** Não permitir saldo negativo, inclusive com duas retiradas simultâneas — resolvido com `findByIdForUpdate` + lock pessimista + transação.
- **RN-09:** Insumos inativos consultáveis por ID; listagens mostram ativos por padrão, aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-11:** Cada insumo tem um único fornecedor principal (`existsByFornecedorId` verifica vínculos antes de excluir fornecedor).
- **RN-16:** Pesquisa de insumos por nome é parcial e ignora caixa (`LOWER` + `LIKE '%...%'`).
- **Ordenação:** Insumos sempre por nome crescente (`ORDER BY i.nome ASC` ou `Sort.by("nome")`).
