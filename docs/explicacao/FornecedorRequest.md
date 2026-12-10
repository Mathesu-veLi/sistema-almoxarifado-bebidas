# Explicação da classe `FornecedorRequest`

**Caminho:** `src/main/java/com/senai/bebidas/dto/FornecedorRequest.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO de entrada (Request) — dados que o cliente envia para criar/atualizar um fornecedor  
**Usado em:** `POST /api/fornecedores` e `PUT /api/fornecedores/{id}`

## Resumo para quem não sabe nada de código

Este é o "formulário" que o front-end preenche para criar ou atualizar um fornecedor. Ele contém nome, CNPJ, telefone e se está ativo. Os campos têm validações automáticas (ex: nome é obrigatório, CNPJ deve ter 14 dígitos). Se o cliente enviar algo inválido, a API devolve erro 400 com a mensagem de qual campo está errado.

---

## Explicação linha por linha (sem imports)

**Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 7:** `public class FornecedorRequest {`  
Declara a classe.

**Linha 9-11:**  
`@NotBlank(message = "O campo nome é obrigatório")`  
`@Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")`  
`private String nome;`  
O campo nome é obrigatório, não pode ser branco e tem no máximo 150 caracteres.

**Linha 13-15:**  
`@NotBlank(message = "O campo CNPJ é obrigatório")`  
`@Pattern(regexp = "\\d{14}", message = "O CNPJ deve conter 14 dígitos numéricos")`  
`private String cnpj;`  
O CNPJ é obrigatório e deve conter exatamente 14 dígitos numéricos.

**Linha 17-18:**  
`@Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres")`  
`private String telefone;`  
Telefone opcional, com no máximo 20 caracteres.

**Linha 20:** `private Boolean ativo;`  
Campo `ativo` sem validação no DTO. A obrigatoriedade no PUT é verificada no `FornecedorService.atualizar` (400 se estiver ausente), permitindo reativação quando `true`.

**Linha 56:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Campos JSON de entrada:** `nome`, `cnpj`, `telefone`, `ativo`.
- **Validação:** Se qualquer campo obrigatório faltar ou tiver formato errado, a API devolve 400 com mensagem clara (tratado pelo `GlobalExceptionHandler`). O campo `ativo` é validado no service no PUT.
- **RN-10:** O campo `ativo` permite reativar um fornecedor inativado.
- **RN-11:** Vínculo com insumos respeitado (o serviço valida se o fornecedor está ativo antes de atribuir a um insumo).
