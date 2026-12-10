# Explicação da classe `FornecedorRequest`

**Caminho:** `src/main/java/com/senai/bebidas/dto/FornecedorRequest.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO de entrada (Request) — dados que o cliente envia para criar/atualizar um fornecedor  
**Usado em:** `POST /api/fornecedores` e `PUT /api/fornecedores/{id}`

## Resumo para quem não sabe nada de código

Este é o "formulário" que o front-end preenche para criar ou atualizar um fornecedor. Ele contém nome, CNPJ, telefone e se está ativo. Os campos têm validações automáticas (ex: nome é obrigatório, CNPJ deve ter 14 dígitos). Se o cliente enviar algo inválido, a API devolve erro 400 com a mensagem de qual campo está errado.

---

## Explicação linha por linha (sem imports)

**Linha 10-12:** **Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 13:** `public class FornecedorRequest {`  
Declara a classe.

**Linha 15-16:**  
`@NotBlank(message = "O campo nome é obrigatório")`  
`private String nome;`  
O campo nome é obrigatório e não pode ser branco. Mensagem de erro personalizada.

**Linha 18-20:**  
`@NotBlank(message = "O campo CNPJ é obrigatório")`  
`@Pattern(regexp = "\\d{14}", message = "O CNPJ deve conter 14 dígitos numéricos")`  
`private String cnpj;`  
O CNPJ é obrigatório e deve conter exatamente 14 dígitos numéricos.

**Linha 22-23:**  
`@Pattern(regexp = "\\d{10,11}", message = "O telefone deve conter 10 ou 11 dígitos numéricos")`  
`private String telefone;`  
Telefone opcional, mas se preenchido deve ter 10 ou 11 dígitos numéricos.

**Linha 26-27:**  
`@NotNull(message = "O campo ativo é obrigatório")`  
`private Boolean ativo;`  
O campo `ativo` é obrigatório (especialmente no PUT, para permitir reativação). Comentário no código lembra isso.

**Linha 28:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Campos JSON de entrada:** `nome`, `cnpj`, `telefone`, `ativo`.
- **Validação:** Se qualquer campo obrigatório faltar ou tiver formato errado, a API devolve 400 com mensagem clara (tratado pelo `GlobalExceptionHandler`).
- **RN-10:** O campo `ativo` permite reativar um fornecedor inativado.
- **RN-11:** Vínculo com insumos respeitado (o serviço valida se o fornecedor está ativo antes de atribuir a um insumo).
