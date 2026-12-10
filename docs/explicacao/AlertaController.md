# Explicação da classe `AlertaController`

**Caminho:** `src/main/java/com/senai/bebidas/controller/AlertaController.java`  
**Pacote:** `com.senai.bebidas.controller`  
**Camada:** Controller (recebe requisições HTTP)  
**Endpoint:** `GET /api/alertas/estoque`

## Resumo para quem não sabe nada de código

Este é o "recepção" da API para alertas de estoque. Ele expõe apenas um endpoint: `GET /api/alertas/estoque`. Quando o front-end (ou o Postman) chama esse endpoint, o controller pede ao serviço (`AlertaService`) a lista de insumos com estoque crítico (quantidade atual menor ou igual ao estoque mínimo) e devolve essa lista ao cliente no formato JSON. Não muda nada no banco de dados, apenas lê informações (é um `GET`, que por contrato nunca altera estado).

---

## Explicação linha por linha (sem imports)

**Linha 12:** `@RestController`  
Diz ao Spring que esta classe é um controller REST. Os métodos dela respondem a requisições HTTP e devolvem dados (JSON), não páginas HTML.

**Linha 13:** `@RequestMapping("/api/alertas")`  
Define o caminho base de todos os endpoints desta classe. Qualquer requisição que comece com `/api/alertas` será direcionada para cá.

**Linha 18-20:** **Construtor:** injeção de dependência feita por construtor escrito manualmente, sem Lombok.
O projeto usa Java nativo: esses membros são declarados no próprio arquivo, sem geração automática.

**Linha 14:** `public class AlertaController {`  
Declara a classe.

**Linha 16:** `private final AlertaService alertaService;`  
Declara um campo que guarda a referência ao serviço de alertas. É `final` porque não muda depois de inicializado. O Spring preenche esse campo via injeção de dependência pelo construtor escrito manualmente.

**Linha 22:** `@GetMapping("/estoque")`  
Mapeia requisições `GET` para o caminho completo `/api/alertas/estoque` (base + `/estoque`).

**Linha 23:** `public ResponseEntity<List<AlertaDTO>> estoqueCritico() {`  
Declara o método que trata o endpoint. Retorna uma `ResponseEntity` (resposta HTTP) contendo uma lista de `AlertaDTO`.

**Linha 24:** `List<AlertaDTO> alertas = alertaService.estoqueCritico();`  
Chama o serviço para obter a lista de alertas de estoque crítico. A lista fica guardada na variável `alertas`.

**Linha 25:** `return ResponseEntity.ok(alertas);`  
Devolve a resposta HTTP com status `200 OK` e a lista de alertas no corpo.

**Linha 26:** `}`  
Fecha o método.

**Linha 27:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoint:** `GET /api/alertas/estoque` (um dos 26 endpoints do contrato)
- **RN-12:** Alerta quando `quantidadeAtual <= estoqueMinimo`, considerando somente insumos ativos. Essa regra é implementada no `AlertaService`, não aqui.
- **Autenticação:** Exige JWT (token no cabeçalho `Authorization: Bearer <token>`). Não é público.
