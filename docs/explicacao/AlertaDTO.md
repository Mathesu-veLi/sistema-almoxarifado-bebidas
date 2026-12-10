# Explicação da classe `AlertaDTO`

**Caminho:** `src/main/java/com/senai/bebidas/dto/AlertaDTO.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO (Data Transfer Object) — transporta dados entre servidor e cliente  
**Usado em:** `GET /api/alertas/estoque`

## Resumo para quem não sabe nada de código

Este é um "pacote de dados" que leva informações de um alerta de estoque crítico para o front-end. Ele contém o ID do insumo, o nome, a quantidade atual, o estoque mínimo e a situação (sempre "CRITICO"). É usado pelo `AlertaController` para devolver a lista de insumos que precisam de atenção.

---

## Explicação linha por linha (sem imports)

**Linha 9-12:** **Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.
- Getter e setter: métodos para ler e escrever cada campo, escritos manualmente.
- Construtor sem argumentos, escrito manualmente (exigido pelo Hibernate/Jackson).
- Construtor que recebe todos os campos como argumento, escrito manualmente.

**Linha 13:** `public class AlertaDTO {`  
Declara a classe.

**Linha 15:** `private Long insumoId;`  
ID do insumo que está em alerta.

**Linha 16:** `private String nome;`  
Nome do insumo (para o usuário saber do que se trata).

**Linha 17:** `private BigDecimal quantidadeAtual;`  
Quantidade atual em estoque desse insumo.

**Linha 18:** `private BigDecimal estoqueMinimo;`  
Estoque mínimo cadastrado para esse insumo.

**Linha 19:** `private String situacao = "CRITICO";`  
Situação do alerta. Sempre tem o valor fixo "CRITICO" (é um alerta de estoque baixo).

**Linha 20:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoint:** `GET /api/alertas/estoque` devolve uma lista (`List<AlertaDTO>`).
- **RN-12:** Alerta quando `quantidadeAtual <= estoqueMinimo`, considerando somente insumos ativos. A lógica de quem entra na lista está no `AlertaService`.
- **Campos JSON:** `insumoId`, `nome`, `quantidadeAtual`, `estoqueMinimo`, `situacao`.
