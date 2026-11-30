# Explicação da interface `MovimentacaoRepository`

**Caminho:** `src/main/java/com/senai/bebidas/repository/MovimentacaoRepository.java`  
**Pacote:** `com.senai.bebidas/repository`  
**Tipo:** Repository (acesso ao banco) — interface Spring Data JPA para a entidade `Movimentacao`  
**Camada:** Repository (persistência)

## Resumo para quem não sabe nada de código

Este é um "acesso ao banco de dados" para movimentações de estoque. Além dos métodos automáticos do Spring Data JPA (salvar, buscar por ID, listar tudo, etc.), esta interface declara dois métodos personalizados para verificar se existem movimentações vinculadas a um insumo ou a um setor. Essas verificações são usadas pelos serviços de insumo e setor para decidir se podem excluir definitivamente ou apenas inativar logicamente (se já há histórico, não se apaga — inativa).

---

## Explicação linha por linha (sem imports)

**Linha 10:** `@Repository`  
Marca como componente de acesso a dados do Spring.

**Linha 11:** `public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long>, JpaSpecificationExecutor<Movimentacao> {`  
Interface que estende `JpaRepository<Movimentacao, Long>` (CRUD automático para `Movimentacao` com ID `Long`) e `JpaSpecificationExecutor` (consultas complexas com filtros, usadas pelo `MovimentacaoService.listar`).

**Linha 13:** `boolean existsByInsumoId(Long insumoId);`  
Método derivado do Spring Data. Verifica se existe pelo menos uma movimentação vinculada a um determinado insumo. Retorna `true` se existir, `false` se não. Usado no `InsumoService.excluirOuInativar`: se houver movimentações, o insumo não pode ser excluído definitivamente, apenas inativado.

**Linha 15:** `boolean existsBySetorId(Long setorId);`  
Método derivado que verifica se existe pelo menos uma movimentação vinculada a um determinado setor. Usado no `SetorService.excluirOuInativar`: se houver movimentações, o setor não pode ser excluído definitivamente, apenas inativado.

**Linha 16:** `}`  
Fecha a interface.

---

## Relação com o contrato da API e regras de negócio

- **Entidade gerenciada:** `Movimentacao`.
- **RN-07:** Movimentações são imutáveis: não existem endpoints de edição ou exclusão do histórico. O repository só salva e consulta.
- **RN-08:** Insumos com histórico e cadastros relacionados preservam referências e são inativados quando necessário. Os métodos `existsByInsumoId` e `existsBySetorId` apoiam essa regra.
- **DELETE de insumo/setor:** Exclusão definitiva quando não houver vínculos; caso contrário, inativação lógica. Responder 204 sem corpo.
