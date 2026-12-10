# Explicação da classe `MovimentacaoController`

**Caminho:** `src/main/java/com/senai/bebidas/controller/MovimentacaoController.java`  
**Pacote:** `com.senai.bebidas.controller`  
**Camada:** Controller  
**Endpoints:** `POST`, `GET` (lista com filtros), `GET` por ID de `/api/movimentacoes`

## Resumo para quem não sabe nada de código

Este controller gerencia o lançamento de movimentações de estoque (entradas e saídas de insumos) e a consulta do histórico. Ele expõe 3 endpoints:

1. `POST /api/movimentacoes` — registra uma nova movimentação (entrada ou saída). O ID do usuário vem do JWT (não é enviado pelo cliente). Responde 201 com os dados da movimentação, incluindo saldos anterior e atual.
2. `GET /api/movimentacoes` — lista o histórico com filtros opcionais (insumo, setor, usuário, tipo, data início/fim). Ordenado por data de registro decrescente e, em caso de empate, ID decrescente.
3. `GET /api/movimentacoes/{id}` — consulta uma movimentação específica pelo ID.

**Importante:** Não existem endpoints de edição ou exclusão de movimentação. O histórico é imutável (RN-07).

---

## Explicação linha por linha (sem imports)

**Linha 18-30:** Classe com `@RestController`, `@RequestMapping("/api/movimentacoes")` e construtor escrito manualmente (sem Lombok).
Campo injetado: `MovimentacaoService movimentacaoService`.

**Linha 32-40:** `registrar` (POST)  
**Linha 32:** `@PostMapping` — `POST /api/movimentacoes`.  
**Linha 33:** Recebe `MovimentacaoRequest` validado e o usuário autenticado via `@AuthenticationPrincipal UserDetailsImpl usuario`.  
**Linha 35:** `movimentacaoService.registrar(request, usuario.getId())` — executa o lançamento usando o ID que veio do JWT, sem reparsear o token.  
**Linha 36:** Devolve 201 Created com o DTO da movimentação.

**Linha 43-57:** `listar` (GET lista)  
**Linha 43:** `@GetMapping` — `GET /api/movimentacoes`.  
**Linha 44-50:** Parâmetros opcionais de filtro: `insumoId`, `setorId`, `usuarioId`, `tipo`, `dataInicio`, `dataFim`.  
**Linha 51-53:** Valida que `dataInicio` não seja posterior a `dataFim` (se ambos informados). Se for, lança `ValidationException` (400).  
**Linha 54-56:** Chama `movimentacaoService.listar(...)` e devolve 200 OK com a lista.

**Linha 59-63:** `buscarPorId`  
**Linha 60:** `@GetMapping("/{id}")` — `GET /api/movimentacoes/{id}`.  
**Linha 61:** Busca no serviço e devolve 200 OK.

---

## Relação com o contrato da API e regras de negócio

- **Endpoints:** 3 dos 26 (grupo Movimentações).
- **RN-01:** O saldo começa em zero e só muda por ENTRADA ou SAIDA.
- **RN-02:** Entradas aumentam e saídas diminuem o saldo; quantidades positivas e compatíveis com a unidade.
- **RN-03:** Não permitir saldo negativo (inclusive com retiradas simultâneas).
- **RN-04:** Histórico e atualização de saldo são uma única operação transacional.
- **RN-05:** Toda movimentação registra usuário autenticado, data operacional, data/hora real do registro e saldos anterior/posterior.
- **RN-06:** SAIDA exige setor ativo; ENTRADA pode ter lote e validade opcionais; não há saldo separado por lote.
- **RN-07:** Movimentações são imutáveis: não existem endpoints de edição ou exclusão.
- **RN-13:** Data operacional não pode ser futura.
- **Ordenação:** Histórico por `dataRegistro` decrescente e, no empate, `id` decrescente.
- **Autenticação:** Exige JWT (usuário vem do token, não do corpo da requisição).
