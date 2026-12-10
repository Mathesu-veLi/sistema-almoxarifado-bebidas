# TODO — Roteiro de Execução do Projeto Integrador

**API REST + H2 (execução) / MySQL (modelagem) — Sistema de Almoxarifado para Indústria de Bebidas**

- **Curso:** Técnico em Desenvolvimento de Sistemas — SENAI / FIEB (Módulo 2)
- **Arquitetura:** API REST em Java 21 + Spring Boot; front-end web fornecido por outra empresa
- **Banco da API:** H2 em memória (`jdbc:h2:mem:bebidas_db`), criado por `banco/schema-h2.sql`
- **Banco de modelagem:** MySQL 8 (`Entregaveis/banco/schema.sql`), entregável separado da execução
- **Fontes de verdade:**
  - `Diversos/Enunciado_Projeto_Integrador_Industria_Bebidas.docx` → regras de negócio, tecnologias e escopo
  - `Diversos/Contrato_Tecnico_API_Industria_Bebidas.docx` → rotas, campos, JSON, códigos HTTP, filtros e ordenação

> **Regra de ouro:** o front-end externo já espera as rotas, os campos JSON e os códigos HTTP do contrato. Não altere o contrato para "facilitar" a implementação.

> **Situação em 09/12/2026:** o código da API está implementado e foi compilado e executado localmente; o roteiro abaixo registra o que já existe no repositório e o que ainda depende de evidência formal (Postman/relatório). Este arquivo não é mais a lista de 193 tarefas em aberto das versões anteriores.

---

## 1. Estado atual do repositório

### 1.1 Entregas

| # | Entrega | Onde está | Situação |
|---|---------|-----------|----------|
| 1 | Regras de negócio (RN-01 a RN-16) | `Entregaveis/Modelagem/regras-de-negocio.md` | entregue |
| 2 | Requisitos funcionais (26 operações) | `Entregaveis/Modelagem/requisitos-funcionais.md` | entregue |
| 3 | Requisitos não funcionais | `Entregaveis/Modelagem/requisitos-nao-funcionais.md` | entregue (com itens fora de escopo justificados) |
| 4 | Diagrama de casos de uso | `Entregaveis/Modelagem/diagrama-casos-de-uso.md` + `.png` | entregue |
| 5 | Documento de casos de uso | `Entregaveis/Modelagem/documento-casos-de-uso.md` | entregue |
| 6 | Diagrama de banco de dados | `Entregaveis/banco/` | entregue |
| 7 | Diagrama de classes | `Entregaveis/Modelagem/diagrama-classes.md` + `.png` | entregue |
| 8 | `schema.sql` (MySQL) | `Entregaveis/banco/schema.sql` | entregue |
| 9 | Dados de demonstração | criados via API (sem `seed.sql`) | decisão registrada |
| 10 | Código-fonte Spring Boot | `Entregaveis/programacao/bebidas/` | implementado |
| 11 | Coleção Postman | `Entregaveis/programacao/bebidas/AlmoxarifadoBebidas.postman_collection.json` | 26 operações principais; casos negativos pendentes |
| 12 | Explicações por classe | `docs/explicacao/` + `docs/explicacao-roadmap.md` | entregue |
| 13 | Relatório de testes | `Entregaveis/programacao/relatorio-testes.md` | revisar/atualizar evidências |
| 14 | Documento técnico | `Entregaveis/programacao/documento-tecnico.md` | entregue |
| 15 | Demonstração prática | `Entregaveis/programacao/demonstracao-pratica.md` | entregue |

### 1.2 Definição de pronto

- [x] As **26 operações** do contrato existem no código.
- [x] JWT de 3600 s, BCrypt e rotas públicas restritas a cadastro/login.
- [x] `?ativo=todos` e `?ativo=false` funcionam em usuários, setores, fornecedores e insumos.
- [x] Validação de entrada responde **400**; violação de estado/regra responde **409**; rota inexistente **404**; método **405**; Content-Type **415**.
- [x] `KG`/`L` limitados a 3 casas decimais; `UN` não aceita fração.
- [x] Unidade do insumo só é imutável depois de existir movimentação.
- [x] Reativação de setor valida nome duplicado entre ativos.
- [ ] Executar e registrar os 22 casos CT01 a CT22 com evidência no Postman/relatório.
- [ ] Revisar a coleção Postman com casos negativos e `pm.test`.
- [ ] Confirmar com o professor o formato final de envio.

---

## 2. Passo a passo concluído (referência)

As fases abaixo foram cumpridas; servem de histórico do processo.

| Fase | Atividade | Situação |
|------|-----------|----------|
| 0 | Ler documentos-base e preparar ambiente (Java 21, Maven, Postman, Git) | feito |
| 1 | Documento de regras de negócio (RN-01 a RN-16) | feito |
| 2 | Documento de requisitos funcionais (26 operações) | feito |
| 3 | Documento de requisitos não funcionais | feito |
| 4 | Diagrama de casos de uso | feito |
| 5 | Documento de casos de uso | feito |
| 6 | Diagrama de banco de dados | feito |
| 7 | Diagrama de classes | feito |
| 8 | Script `schema.sql` (MySQL) e `schema-h2.sql` (API) | feito |
| 9–15 | Esqueleto, entidades/DTOs/repositórios, JWT/BCrypt, cadastros, insumos/alertas, movimentações, validações/erros | feito |
| 16 | Dados de demonstração via API (sem seed) | feito |
| 17 | Documentos de explicação por classe | feito |
| 18 | Coleção Postman e testes | parcial (faltam casos negativos e evidências) |
| 19 | Documento técnico | feito |
| 20 | Demonstração prática | feito |
| 21 | Conferência final e entrega | pendente |

---

## 3. Controle das 26 operações

| # | Grupo | Método e rota | Código | Postman |
|---|-------|---------------|--------|---------|
| 1 | Usuários/auth | `POST /api/usuarios` | [x] | [ ] |
| 2 | Usuários/auth | `POST /api/auth/login` | [x] | [ ] |
| 3 | Usuários/auth | `GET /api/usuarios/me` | [x] | [ ] |
| 4 | Usuários/auth | `GET /api/usuarios` | [x] | [ ] |
| 5 | Usuários/auth | `GET /api/usuarios/{id}` | [x] | [ ] |
| 6 | Usuários/auth | `PUT /api/usuarios/{id}` | [x] | [ ] |
| 7 | Usuários/auth | `DELETE /api/usuarios/{id}` | [x] | [ ] |
| 8 | Setores | `POST /api/setores` | [x] | [ ] |
| 9 | Setores | `GET /api/setores` | [x] | [ ] |
| 10 | Setores | `GET /api/setores/{id}` | [x] | [ ] |
| 11 | Setores | `PUT /api/setores/{id}` | [x] | [ ] |
| 12 | Setores | `DELETE /api/setores/{id}` | [x] | [ ] |
| 13 | Fornecedores | `POST /api/fornecedores` | [x] | [ ] |
| 14 | Fornecedores | `GET /api/fornecedores` | [x] | [ ] |
| 15 | Fornecedores | `GET /api/fornecedores/{id}` | [x] | [ ] |
| 16 | Fornecedores | `PUT /api/fornecedores/{id}` | [x] | [ ] |
| 17 | Fornecedores | `DELETE /api/fornecedores/{id}` | [x] | [ ] |
| 18 | Insumos | `POST /api/insumos` | [x] | [ ] |
| 19 | Insumos | `GET /api/insumos` | [x] | [ ] |
| 20 | Insumos | `GET /api/insumos/{id}` | [x] | [ ] |
| 21 | Insumos | `PUT /api/insumos/{id}` | [x] | [ ] |
| 22 | Insumos | `DELETE /api/insumos/{id}` | [x] | [ ] |
| 23 | Movimentações | `POST /api/movimentacoes` | [x] | [ ] |
| 24 | Movimentações | `GET /api/movimentacoes` | [x] | [ ] |
| 25 | Movimentações | `GET /api/movimentacoes/{id}` | [x] | [ ] |
| 26 | Alertas | `GET /api/alertas/estoque` | [x] | [ ] |

---

## 4. RN-01 a RN-16

| Regra | O que precisa ser verdadeiro | Onde validar | Código |
|-------|------------------------------|--------------|--------|
| **RN-01** | Insumo nasce com `quantidadeAtual = 0`; saldo só muda por `ENTRADA`/`SAIDA` | `InsumoService`, `MovimentacaoService` | [x] |
| **RN-02** | `ENTRADA` soma e `SAIDA` subtrai; quantidade positiva e compatível com `UN`/`KG`/`L` | `MovimentacaoService.validarQuantidade` | [x] |
| **RN-03** | Saldo nunca negativo, inclusive com retiradas simultâneas | lock pessimista + `EstoqueInsuficienteException` | [x] |
| **RN-04** | Saldo e histórico na mesma transação | `@Transactional` em `registrar()` | [x] |
| **RN-05** | Movimentação registra usuário do JWT, data operacional, `dataRegistro` e saldos | `MovimentacaoService` | [x] |
| **RN-06** | `SAIDA` exige setor ativo; lote/validade só em `ENTRADA` | `MovimentacaoService` | [x] |
| **RN-07** | Movimentações imutáveis; sem `PUT`/`DELETE` de histórico | mapa das 26 operações + trigger no schema SQL | [x] |
| **RN-08** | Insumo com histórico é inativado; referências preservadas | `InsumoService.inativar` | [x] |
| **RN-09** | Inativos acessíveis por ID; listagens aceitam `?ativo=todos` e `?ativo=false` | services de listagem | [x] |
| **RN-10** | `PUT` com `ativo=true` reativa cadastros | services de atualização | [x] |
| **RN-11** | Um fornecedor principal por insumo; fornecedor inativo não entra em novo vínculo | `InsumoService` | [x] |
| **RN-12** | Alerta só para insumos ativos com `quantidadeAtual <= estoqueMinimo` | `AlertaService` | [x] |
| **RN-13** | `dataMovimentacao` não pode ser futura | `MovimentacaoService.validarData` | [x] |
| **RN-14** | Só cadastro e login são públicos; o resto exige JWT | `SecurityConfig` | [x] |
| **RN-15** | Todos os autenticados têm as mesmas permissões; senha nunca é devolvida | DTOs de resposta | [x] |
| **RN-16** | Pesquisa de insumos parcial, ignorando caixa; ordem alfabética | `InsumoRepository`/`InsumoService` | [x] |

---

## 5. Casos mínimos de aceitação (CT01 a CT22)

Execute com a API rodando e registre a evidência no relatório. A coluna "Código" indica se o comportamento já está implementado; "Evidência" só deve ser marcada após a execução real.

| Caso | Situação | Resultado esperado | Código | Evidência |
|------|----------|--------------------|--------|-----------|
| **CT01** | Cadastrar usuário válido | 201; senha ausente na resposta | [x] | [ ] |
| **CT02** | Login duplicado | 409 | [x] | [ ] |
| **CT03** | Login correto | 200 e JWT válido por 3600 s | [x] | [ ] |
| **CT04** | Login incorreto ou usuário inativo | 401 | [x] | [ ] |
| **CT05** | GET protegido sem token | 401 | [x] | [ ] |
| **CT06** | Criar setor/fornecedor | 201 e persistência | [x] | [ ] |
| **CT07** | Criar insumo | 201; saldo zero | [x] | [ ] |
| **CT08** | Listar e pesquisar insumos | 200; pesquisa parcial e ordem alfabética | [x] | [ ] |
| **CT09** | Entrada de 100 | saldo +100; histórico criado | [x] | [ ] |
| **CT10** | Saída de 30 | saldo -30; histórico criado | [x] | [ ] |
| **CT11** | Saída maior que saldo | 409; sem efeitos parciais | [x] | [ ] |
| **CT12** | Quantidade zero/negativa | 400 | [x] | [ ] |
| **CT13** | Insumo inativo em movimentação | 409 | [x] | [ ] |
| **CT14** | Filtrar histórico | registros correspondentes aos filtros | [x] | [ ] |
| **CT15** | Alertas de estoque | apenas ativos abaixo ou no mínimo | [x] | [ ] |
| **CT16** | Excluir insumo com histórico | 204; ativo=false; histórico preservado | [x] | [ ] |
| **CT17** | Reativar cadastro por PUT | 200; ativo=true | [x] | [ ] |
| **CT18** | Listagem `?ativo=todos` | inclui registros inativos | [x] | [ ] |
| **CT19** | Falha durante registro de movimentação | rollback integral | [x] | [ ] |
| **CT20** | Duas saídas concorrentes com saldo insuficiente | não gera estoque negativo | [x] | [ ] |
| **CT21** | Data operacional futura | 400 | [x] | [ ] |
| **CT22** | Entrada com lote e validade opcionais | 201; histórico preserva os valores | [x] | [ ] |

---

## 6. Perguntas prováveis da banca

1. **Por que a API segue o contrato?** Porque o front-end é de outra empresa e já consome as rotas, os campos e os status definidos.
2. **Como o JWT funciona?** O login valida `login` + senha (BCrypt) e gera um token assinado com expiração de 3600 segundos; o filtro valida a assinatura e libera a rota.
3. **Por que BCrypt?** O hash é irreversível e protege as senhas em caso de vazamento. A API nunca devolve senha nem hash.
4. **Como impedem saldo negativo com duas saídas simultâneas?** Com transação e lock pessimista; se o saldo não comportar, a operação falha com 409 e não gera histórico parcial.
5. **Por que 409 e não 400 em estoque insuficiente?** Porque o JSON está válido; o problema é de estado/regra de negócio.
6. **Como funciona a inativação?** `ativo=false` preserva o registro e o histórico; consultas por ID mostram inativos; listagens mostram ativos por padrão.
7. **Por que não há saldo por lote?** Porque o contrato define lote e validade como informações da movimentação.
8. **Diferença entre `dataMovimentacao` e `dataRegistro`?** A primeira é a data operacional informada; a segunda é o instante real em que o servidor gravou.
9. **Como o projeto está organizado?** Em camadas Controller → Service → Repository, com DTOs, tratamento centralizado de erros e segurança JWT.
10. **Como vocês testaram?** Coleção Postman, casos CT01 a CT22 e teste de contexto automatizado com `mvn test`; as evidências formais devem ser preenchidas no relatório.
11. **Por que não há front-end?** Porque a solução foi dividida entre duas empresas; a outra já fez o front-end.
12. **Como garantem pesquisa e ordenação?** Pesquisa parcial e `IgnoreCase`; insumos/alertas por nome e histórico por `dataRegistro` desc + `id` desc.
13. **Se eu pedir para mudar uma linha agora, vocês conseguem?** Sim: `docs/explicacao/` explica cada classe, o efeito da alteração e como reverter.

---

## 7. Critérios de avaliação

| Critério | Peso |
|----------|------|
| Fidelidade ao contrato REST e funcionalidades | 35% |
| Regras de negócio, validações e concorrência | 25% |
| Arquitetura Controller/Service/Repository | 15% |
| Integração com banco e JPA | 10% |
| JWT e tratamento de erros | 10% |
| Testes, documentação e demonstração | 5% |

---

## 8. O que não faz parte do escopo

- Front-end, interfaces desktop, tela de login, HTML, CSS, JavaScript.
- Notificações por e-mail ou push.
- Compras e pedidos de fornecedores.
- Autorização por perfis (todos os autenticados têm as mesmas permissões).
- Troca/renovação de JWT, estornos e integrações externas.
- Controle de saldo por lote, vencimento automático e bloqueio de uso por lote.
- Relatórios PDF ou Excel.
- Backup automático, multi-tenant, `/health`, Docker/PM2, LGPD e monitoramento APM (ver RNF).

---

> Em caso de dúvida, vale o **Contrato Técnico** para rotas, campos, JSON, status, filtros e ordenação; e o **Enunciado** para regras de negócio, tecnologias e escopo.
