# Explicação da classe `AlertaService`

**Caminho:** `src/main/java/com/senai/bebidas/service/AlertaService.java`  
**Pacote:** `com.senai.bebidas.service`  
**Tipo:** Service (regras de negócio) — gera a lista de alertas de estoque crítico  
**Camada:** Service

## Resumo para quem não sabe nada de código

Este serviço é responsável por verificar quais insumos estão com estoque crítico (quantidade atual menor ou igual ao estoque mínimo) e devolver uma lista de alertas. Ele busca apenas insumos ativos, ordenados por nome, e para cada um verifica se a quantidade atual é menor ou igual ao estoque mínimo. Se sim, cria um `AlertaDTO` com situação "CRITICO". Esta é a regra de negócio RN-12.

---

## Explicação linha por linha (sem imports)

**Linha 15:** `@Service`  
Marca como um serviço de negócio gerenciado pelo Spring.

**Linha 16:** **Construtor:** injeção de dependência feita por construtor escrito manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 17:** `public class AlertaService {`  
Declara a classe.

**Linha 19:** `private final InsumoRepository insumoRepository;`  
Acesso ao banco para buscar insumos.

**Linha 21-37:** `@Transactional(readOnly = true) public List<AlertaDTO> estoqueCritico() {`  
Método que gera a lista de alertas:
- `@Transactional(readOnly = true)` — A operação só lê dados, não altera nada. O banco pode otimizar isso.
- **Linha 24:** `List<Insumo> lista = insumoRepository.findByAtivoTrue(Sort.by("nome").ascending());`  
  Busca todos os insumos ativos, ordenados por nome crescente (RN-16: ordenação alfabética; contrato exige insumos e alertas sempre por nome crescente).
- **Linha 25:** `List<AlertaDTO> alertas = new ArrayList<>();`  
  Cria uma lista vazia para guardar os alertas encontrados.
- **Linha 26-35:** `for (Insumo i : lista) { ... }`  
  Percorre cada insumo:
  - **Linha 27:** `if (i.getQuantidadeAtual().compareTo(i.getEstoqueMinimo()) <= 0) {`  
    Compara a quantidade atual com o estoque mínimo. Se a quantidade atual for menor ou igual ao estoque mínimo, entra em alerta (RN-12).
    - `compareTo` retorna: negativo se o primeiro valor é menor, zero se são iguais, positivo se o primeiro é maior. `<= 0` significa "menor ou igual".
  - **Linha 28-33:** Cria um `AlertaDTO` com ID, nome, quantidade atual, estoque mínimo e situação "CRITICO", e adiciona à lista.
- **Linha 36:** `return alertas;`  
  Devolve a lista de alertas (pode estar vazia se nenhum insumo estiver crítico).

**Linha 38:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoint:** `GET /api/alertas/estoque` (usado pelo `AlertaController`).
- **RN-12:** Alerta quando `quantidadeAtual <= estoqueMinimo`, considerando somente insumos ativos.
- **Ordenação:** Insumos e alertas sempre por nome crescente (`Sort.by("nome").ascending()`).
- **Resposta:** Lista vazia `[]` se não houver alertas (o contrato diz que listas retornam arrays JSON, inclusive vazios).
- **Somente leitura:** `@Transactional(readOnly = true)` — não altera o banco.
