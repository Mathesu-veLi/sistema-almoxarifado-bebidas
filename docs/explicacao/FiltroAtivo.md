# Explicação da classe `FiltroAtivo`

**Caminho:** `src/main/java/com/senai/bebidas/util/FiltroAtivo.java`  
**Pacote:** `com.senai.bebidas.util`  
**Tipo:** Utilitário — interpreta o parâmetro `?ativo` das listagens  
**Camada:** Utilitário

## Resumo para quem não sabe nada de código

Esta é uma classe utilitária (não é um controller, service ou repository) que ajuda a interpretar o parâmetro opcional `?ativo` usado nas listagens de cadastros (fornecedores, insumos, setores, usuários). O contrato diz que:

- Sem o parâmetro (`?ativo` ausente): mostra apenas ativos (padrão).
- `?ativo=true`: mostra apenas ativos.
- `?ativo=false`: mostra apenas inativos.
- `?ativo=todos`: mostra todos (ativos e inativos).
- Qualquer outro valor: erro 400.

Esta classe centraliza essa lógica para não repetir código em cada serviço.

---

## Explicação linha por linha (sem imports)

**Linha 11:** `public class FiltroAtivo {`  
Declara a classe utilitária (não tem anotação do Spring, é uma classe comum).

**Linha 13-28:** `public static Boolean interpretar(String ativo) {`  
Método estático que recebe o valor do parâmetro `ativo` (uma string) e retorna um `Boolean`:
- **Linha 14-16:** Se `ativo` for nulo ou em branco, retorna `true` (padrão: apenas ativos).
- **Linha 17:** `String v = ativo.trim().toLowerCase();` — Remove espaços e converte para minúsculas (aceita "TRUE", "True", "TODOS", etc.).
- **Linha 18-19:** Se for "todos", retorna `null`. No serviço, `null` significa "sem filtro" (traz ativos e inativos).
- **Linha 21-23:** Se for "true", retorna `true` (apenas ativos).
- **Linha 24-26:** Se for "false", retorna `false` (apenas inativos).
- **Linha 27:** Se não for nenhum dos valores válidos, lança `ValidationException("Parâmetro ativo deve ser true, false ou todos")` → HTTP 400.

**Linha 29:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **RN-09:** Cadastros inativos continuam consultáveis por ID; listagens mostram ativos por padrão e aceitam `?ativo=todos` ou `?ativo=false`.
- **Usado em:** `FornecedorService.listar`, `InsumoService.listar`, `SetorService.listar`, `UsuarioService.listar`.
- **HTTP 400:** Valor inválido para `?ativo` (ex: `?ativo=qualquercoisa`).
- **Retorna:** `Boolean.TRUE` (apenas ativos), `Boolean.FALSE` (apenas inativos) ou `null` (todos).
