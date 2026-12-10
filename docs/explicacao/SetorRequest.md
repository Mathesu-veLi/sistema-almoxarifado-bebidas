# Explicação da classe `SetorRequest`

**Caminho:** `src/main/java/com/senai/bebidas/dto/SetorRequest.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO de entrada (Request) — dados que o cliente envia para criar/atualizar um setor  
**Usado em:** `POST /api/setores` e `PUT /api/setores/{id}`

## Resumo para quem não sabe nada de código

Este é o "formulário" que o front-end preenche para criar ou atualizar um setor. Ele contém nome, descrição e se está ativo. O nome é obrigatório. O campo `ativo` é obrigatório especialmente no PUT, para permitir reativar um setor inativado. Se o cliente enviar algo inválido, a API devolve erro 400.

---

## Explicação linha por linha (sem imports)

**Linha 9-11:** **Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 12:** `public class SetorRequest {`  
Declara a classe.

**Linha 14-15:**  
`@NotBlank(message = "O campo nome é obrigatório")`  
`private String nome;`  
O campo nome é obrigatório e não pode ser branco.

**Linha 17:** `private String descricao;`  
Descrição do setor (opcional).

**Linha 20-21:**  
`@NotNull(message = "O campo ativo é obrigatório")`  
`private Boolean ativo;`  
O campo `ativo` é obrigatório (comentário lembra que é obrigatório no PUT e permite reativação).

**Linha 22:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Campos JSON de entrada:** `nome`, `descricao`, `ativo`.
- **RN-09:** Setores inativos consultáveis por ID; listagens mostram ativos por padrão.
- **RN-10:** Campo `ativo` permite reativar um setor inativado.
- **RN-06:** Setores ativos são exigidos para saídas de insumo.
