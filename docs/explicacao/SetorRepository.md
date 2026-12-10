# Explicação da interface `SetorRepository`

**Caminho:** `src/main/java/com/senai/bebidas/repository/SetorRepository.java`  
**Pacote:** `com.senai.bebidas.repository`  
**Tipo:** Repository (acesso ao banco) — interface Spring Data JPA para a entidade `Setor`  
**Camada:** Repository (persistência)

## Resumo para quem não sabe nada de código

Este é um "acesso ao banco de dados" para setores. Além dos métodos automáticos do Spring Data JPA, declara consultas personalizadas para listar setores apenas ativos ou apenas inativos, e para verificar se já existe um setor ativo com um determinado nome (usado para impedir nomes duplicados entre setores ativos).

---

## Explicação linha por linha (sem imports)

**Linha 11:** `@Repository`  
Marca como componente de acesso a dados do Spring.

**Linha 11:** `public interface SetorRepository extends JpaRepository<Setor, Long> {`  
Interface que estende `JpaRepository<Setor, Long>` (CRUD automático para `Setor` com ID `Long`).

**Linha 14-15:**  
`@Query("SELECT s FROM Setor s WHERE s.ativo = true")`  
`List<Setor> findByAtivoTrue();`  
Consulta JPQL que busca todos os setores ativos. Retorna uma lista.

**Linha 17-18:**  
`@Query("SELECT s FROM Setor s WHERE s.ativo = false")`  
`List<Setor> findByAtivoFalse();`  
Consulta JPQL que busca todos os setores inativos. Retorna uma lista.

**Linha 19-20:**  
`@Query("SELECT COUNT(s) > 0 FROM Setor s WHERE s.nome = :nome AND s.ativo = true")`  
`boolean existsByNomeAndAtivoTrue(@Param("nome") String nome);`  
Consulta JPQL que verifica se já existe um setor **ativo** com o nome informado. Retorna `true` se existir, `false` se não. Usado no `SetorService` para impedir cadastro de nome duplicado entre setores ativos. O `@Param("nome")` liga o parâmetro do método ao parâmetro da consulta.

**Linha 22-23:**  
`@Query("SELECT COUNT(s) > 0 FROM Setor s WHERE s.nome = :nome AND s.ativo = true AND s.id <> :id")`  
`boolean existsByNomeAndAtivoTrueAndIdNot(@Param("nome") String nome, @Param("id") Long id);`  
Mesma verificação, mas ignorando o próprio setor que está sendo atualizado (evita falso duplicado no PUT).

**Linha 24:** `}`  
Fecha a interface.

---

## Relação com o contrato da API e regras de negócio

- **Entidade gerenciada:** `Setor`.
- **RN-06:** SAIDA de insumo exige setor ativo (o serviço valida isso ao buscar o setor por ID).
- **RN-09:** Setores inativos continuam consultáveis por ID; listagens mostram ativos por padrão, aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** Pode ser reativado pelo PUT (campo `ativo`).
- **Nome duplicado:** `existsByNomeAndAtivoTrue` impede que dois setores ativos tenham o mesmo nome.
- **DELETE:** Exclusão definitiva quando não houver vínculos (movimentações); caso contrário, inativação lógica. Responder 204 sem corpo.
