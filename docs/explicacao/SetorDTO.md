# Explicação da classe `SetorDTO`

**Caminho:** `src/main/java/com/senai/bebidas/dto/SetorDTO.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO — transporta dados de setor entre servidor e cliente  
**Usado em:** Endpoints de setores (`GET`, `POST`, `PUT`)

## Resumo para quem não sabe nada de código

Este é um "pacote de dados" que representa um setor (departamento ou área da empresa) quando ele é enviado ou recebido pela API. Contém ID, nome, descrição e se está ativo. É usado para devolver dados ao cliente após cadastrar, atualizar ou consultar um setor. Setores são usados nas saídas de insumos (RN-06: saída exige setor ativo).

---

## Explicação linha por linha (sem imports)

**Linha 8-11:** **Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 12:** `public class SetorDTO {`  
Declara a classe.

**Linha 14:** `private Long id;`  
Identificador único do setor no banco.

**Linha 15:** `private String nome;`  
Nome do setor (ex: "Produção", "Estoque", "Expedição").

**Linha 16:** `private String descricao;`  
Descrição detalhada do setor (opcional).

**Linha 17:** `private boolean ativo;`  
Indica se o setor está ativo (true) ou inativado logicamente (false).

**Linha 18:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Campos JSON:** `id`, `nome`, `descricao`, `ativo`.
- **RN-06:** SAIDA de insumo exige setor ativo.
- **RN-09:** Setores inativos continuam consultáveis por ID; listagens mostram ativos por padrão, aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** Pode ser reativado pelo PUT (campo `ativo` obrigatório).
