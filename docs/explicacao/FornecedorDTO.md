# Explicação da classe `FornecedorDTO`

**Caminho:** `src/main/java/com/senai/bebidas/dto/FornecedorDTO.java`  
**Pacote:** `com.senai.bebidas.dto`  
**Tipo:** DTO — transporta dados de fornecedor entre servidor e cliente  
**Usado em:** Endpoints de fornecedores (`GET`, `POST`, `PUT`)

## Resumo para quem não sabe nada de código

Este é um "pacote de dados" que representa um fornecedor quando ele é enviado ou recebido pela API. Contém ID, nome, CNPJ, telefone e se está ativo ou não. É usado para devolver dados ao cliente após cadastrar, atualizar ou consultar um fornecedor. A senha não existe aqui (fornecedor não tem senha).

---

## Explicação linha por linha (sem imports)

**Linha 8-11:** **Java nativo:** getters, setters e construtores escritos manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 12:** `public class FornecedorDTO {`  
Declara a classe.

**Linha 14:** `private Long id;`  
Identificador único do fornecedor no banco.

**Linha 15:** `private String nome;`  
Nome do fornecedor (ex: "Distribuidora de Bebidas Ltda").

**Linha 16:** `private String cnpj;`  
CNPJ do fornecedor (14 dígitos numéricos).

**Linha 17:** `private String telefone;`  
Telefone de contato (opcional).

**Linha 18:** `private boolean ativo;`  
Indica se o fornecedor está ativo (true) ou inativado logicamente (false).

**Linha 19:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Campos JSON:** `id`, `nome`, `cnpj`, `telefone`, `ativo`.
- **RN-09:** Fornecedores inativos continuam consultáveis por ID; listagens mostram ativos por padrão.
- **RN-10:** Pode ser reativado pelo PUT (campo `ativo` obrigatório).
- **RN-11:** Cada insumo tem um único fornecedor principal (vínculo via `fornecedorId` no insumo).
