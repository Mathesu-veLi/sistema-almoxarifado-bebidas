# Explicação da classe `InsumoRequest`

**Caminho:** `src/main/java/com/senai/bebidas/dto/InsumoRequest.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO de entrada (Request) — dados que o cliente envia para criar/atualizar um insumo  
**Usado em:** `POST /api/insumos` e `PUT /api/insumos/{id}`

## Resumo para quem não sabe nada de código

Este é o "formulário" que o front-end preenche para criar ou atualizar um insumo. Ele contém nome, unidade de medida, estoque mínimo, ID do fornecedor e se está ativo. Os campos têm validações automáticas (ex: nome é obrigatório, unidade deve ser UN/KG/L, estoque mínimo não pode ser negativo e tem no máximo 3 casas decimais). Se o cliente enviar algo inválido, a API devolve erro 400.

---

## Explicação linha por linha (sem imports)

**Linha 13-15:** **Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 16:** `public class InsumoRequest {`  
Declara a classe.

**Linha 18-19:**  
`@NotBlank(message = "O campo nome é obrigatório")`  
`private String nome;`  
O campo nome é obrigatório e não pode ser branco.

**Linha 21-23:**  
`@NotBlank(message = "O campo unidadeMedida é obrigatório")`  
`@Pattern(regexp = "UN|KG|L", message = "A unidadeMedida deve ser UN, KG ou L")`  
`private String unidadeMedida;`  
A unidade de medida é obrigatória e deve ser exatamente "UN", "KG" ou "L".

**Linha 25-28:**  
`@NotNull(message = "O campo estoqueMinimo é obrigatório")`  
`@DecimalMin(value = "0.0", message = "O estoqueMinimo não pode ser negativo")`  
`@Digits(integer = 12, fraction = 3, message = "O estoqueMinimo deve ter no máximo 3 casas decimais")`  
`private BigDecimal estoqueMinimo;`  
O estoque mínimo é obrigatório, não pode ser negativo e aceita no máximo 3 casas decimais (importante para KG e L).

**Linha 30-31:**  
`@NotNull(message = "O campo fornecedorId é obrigatório")`  
`private Long fornecedorId;`  
O ID do fornecedor principal é obrigatório.

**Linha 34-35:**  
`@NotNull(message = "O campo ativo é obrigatório")`  
`private Boolean ativo;`  
O campo `ativo` é obrigatório (especialmente no PUT, para permitir reativação).

**Linha 36:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Campos JSON de entrada:** `nome`, `unidadeMedida`, `estoqueMinimo`, `fornecedorId`, `ativo`.
- **RN-02:** Quantidades compatíveis com a unidade (UN inteira; KG/L até 3 casas). A validação de escala fica no serviço (`validarEscala`).
- **RN-09:** Insumos inativos consultáveis por ID; listagens mostram ativos por padrão.
- **RN-10:** Campo `ativo` permite reativação.
- **RN-11:** Fornecedor deve existir e estar ativo para ser atribuído ao insumo (validação no serviço).
- **Validação:** Erros de campo devolvem 400 com mensagem clara.
