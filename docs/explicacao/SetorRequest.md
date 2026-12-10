# Explicação da classe `SetorRequest`

**Caminho:** `src/main/java/com/senai/bebidas/dto/SetorRequest.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO de entrada (Request) — dados que o cliente envia para criar/atualizar um setor  
**Usado em:** `POST /api/setores` e `PUT /api/setores/{id}`

## Resumo para quem não sabe nada de código

Este é o "formulário" que o front-end preenche para criar ou atualizar um setor. Ele contém nome, descrição e se está ativo. O nome é obrigatório. A obrigatoriedade do campo `ativo` no PUT é verificada no service, para permitir reativar um setor inativado. Se o cliente enviar algo inválido, a API devolve erro 400.

---

## Explicação linha por linha (sem imports)

**Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 6:** `public class SetorRequest {`  
Declara a classe.

**Linha 8-10:**  
`@NotBlank(message = "O campo nome é obrigatório")`  
`@Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")`  
`private String nome;`  
O campo nome é obrigatório, não pode ser branco e tem no máximo 150 caracteres.

**Linha 12-13:**  
`@Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")`  
`private String descricao;`  
Descrição do setor (opcional), com no máximo 255 caracteres.

**Linha 15:** `private Boolean ativo;`  
Campo `ativo` sem validação no DTO. A obrigatoriedade no PUT é verificada no `SetorService.atualizar` (400 se estiver ausente), permitindo reativação quando `true`.

**Linha 43:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Campos JSON de entrada:** `nome`, `descricao`, `ativo`.
- **RN-09:** Setores inativos consultáveis por ID; listagens mostram ativos por padrão.
- **RN-10:** Campo `ativo` permite reativar um setor inativado.
- **RN-06:** Setores ativos são exigidos para saídas de insumo.
