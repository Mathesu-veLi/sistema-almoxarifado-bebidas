# Demonstração Prática — API Almoxarifado Bebidas

## 1. Como executar localmente

### Pré-requisitos
- Java 21+
- Maven (o wrapper `./mvnw` está incluído no projeto)

### Passos
1. Acesse a pasta: `cd Entregaveis/programacao/bebidas`
2. Execute: `./mvnw spring-boot:run`
3. A API sobe na porta 8085 (H2 em memória, banco e seed carregados automaticamente)
4. Importe a collection Postman: `Entregaveis/programacao/bebidas/AlmoxarifadoBebidas.postman_collection.json`

### Usuários de teste (seed)
| Login | Senha | Papel |
|-------|-------|-------|
| admin | admin123 | administrador |
| operador | operador123 | operador de almoxarifado |

## 2. Fluxo de demonstração (passo a passo)

### Passo 1 — Cadastro público
`POST /api/usuarios`  
Body: `{ "nome": "João Silva", "login": "joao.silva", "senha": "Senha123" }`  
Esperado: HTTP 201, resposta **sem** o campo senha.

### Passo 2 — Login público
`POST /api/auth/login`  
Body: `{ "login": "joao.silva", "senha": "Senha123" }`  
Esperado: HTTP 200 com `{ token, tipo: "Bearer", expiraEm: 3600 }`.

### Passo 3 — Usar o token
Definir `Authorization: Bearer <token>` em todas as requisições seguintes.

### Passo 4 — Cadastros
- `POST /api/setores` → criar setor (ex: Envase)
- `POST /api/fornecedores` → criar fornecedor (ex: Embalagens Brasil Ltda, CNPJ 14 dígitos)
- `POST /api/insumos` → criar insumo com saldo inicial zero (ex: Garrafa PET 2L, UN, estoqueMinimo 500, fornecedorId)

### Passo 5 — Consultas
- `GET /api/insumos` → listar apenas ativos por padrão
- `GET /api/insumos?ativo=todos` → incluir inativos
- `GET /api/insumos?nome=garrafa` → busca parcial, ignora caixa, ordem alfabética

### Passo 6 — Movimentações
- `POST /api/movimentacoes` tipo ENTRADA → saldo aumenta
- `POST /api/movimentacoes` tipo SAIDA (com setorId ativo) → saldo diminui
- `GET /api/movimentacoes` → histórico ordenado por dataRegistro decrescente

### Passo 7 — Saldo insuficiente
Tentar SAIDA maior que o saldo disponível → HTTP 409, sem efeitos parciais.

### Passo 8 — Alertas
`GET /api/alertas/estoque` → insumos ativos com `quantidadeAtual <= estoqueMinimo`, situação CRITICO, ordenado por nome.

### Passo 9 — Inativação
`DELETE /api/insumos/{id}` de insumo com histórico → HTTP 204; insumo fica `ativo=false`; histórico preservado.

### Passo 10 — Reativação
`PUT /api/insumos/{id}` com `ativo: true` → HTTP 200; insumo reativado.

## 3. Decisões técnicas

| Decisão | Justificativa |
|---------|---------------|
| H2 em memória | Execução local rápida; não requer instalação de MySQL; banco resetado a cada reinicialização |
| Lock pessimista (`PESSIMISTIC_WRITE`) no insumo | Evita saldo negativo em saídas concorrentes (RN-03, CT20) |
| `@Transactional` em `registrar()` de movimentação | Garante que saldo e histórico são atualizados juntos; rollback em falha (RN-04, CT19) |
| `findByIdForUpdate` | Bloqueia a linha do insumo durante a transação |
| Inativação lógica (`ativo=false`) | Preserva referências e histórico quando existem vínculos (RN-08) |
| Campo `ativo` opcional no POST, obrigatório no PUT | Conforme contrato técnico: POST não envia, PUT exige |
| `@NotNull` removido do `ativo` nos DTOs de POST | POST não envia o campo; evitar rejeição indevida (400) |

## 4. Regras de negócio principais demonstradas

| Regra | Demonstração |
|-------|--------------|
| RN-01/RN-02 | Saldo começa em zero; muda somente por ENTRADA/SAIDA; quantidade positiva |
| RN-03 | Não permite saldo negativo, mesmo com saídas simultâneas |
| RN-04 | Saldo + histórico são transacionais (rollback integral em falha) |
| RN-05 | Movimentação registra usuário do JWT, data operacional, dataRegistro do servidor e saldos anterior/posterior |
| RN-06 | SAIDA exige setor ativo; sem lote/validade em saída |
| RN-07 | Histórico imutável — não existem endpoints PUT/DELETE de movimentação |
| RN-09 | Listagem padrão mostra ativos; `?ativo=todos` mostra inativos |
| RN-12 | Alerta só para insumos ativos abaixo ou no estoque mínimo |
| RN-13 | Data operacional não pode ser futura |
| RN-14 | Cadastro e login públicos; demais exigem JWT |
| RN-15 | Senha nunca devolvida na API |

## 5. Evidências

- **Collection Postman:** `Entregaveis/programacao/bebidas/AlmoxarifadoBebidas.postman_collection.json` (todas as 26 operações)
- **Relatório de testes:** `Entregaveis/relatorio-testes.md` (CT01 a CT22, com resultado esperado, observado e evidência)
- **Documento técnico:** `Entregaveis/documento-tecnico.md` (tecnologias, banco, configurações, arquitetura, endpoints, regras de negócio)
- **Logs do servidor:** respostas HTTP 200/201/409/400/401 conforme contrato
