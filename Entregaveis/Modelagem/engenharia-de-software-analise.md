# Atividade de Engenharia de Software — Análise do Projeto Integrador

**Curso:** Técnico em Desenvolvimento de Sistemas — SENAI / Sistema FIEB (Módulo 2)  
**Projeto:** API REST de almoxarifado e controle de estoque para indústria de bebidas  
**Disciplina:** Engenharia de Software  
**Entrega:** Análise das práticas, modelos, processos e princípios aplicados no desenvolvimento do projeto, com proposta de melhorias.

> **Nota da equipe:** este documento foi produzido pelos autores com apoio do agente do OpenCode. Ele não altera o contrato da API, nem os diagramas, nem o código do backend. Todas as afirmações abaixo se referem ao que a equipe realmente realizou no repositório (pastas `Entregaveis/`, `docs/`, `Diversos/TODO.md` e `engenharia_de_software.md`).

---

## 1. Contexto do projeto

A equipe desenvolveu **somente o backend REST** de um sistema de almoxarifado para uma indústria de bebidas. O front-end web foi fornecido por outra empresa e consome exatamente as rotas, os campos JSON e os códigos HTTP definidos no **Contrato Técnico da API**. Por isso, a regra de ouro do projeto foi: não alterar rotas, nomes de campos, formatos JSON ou status HTTP para “facilitar” a implementação.

O que a API faz:

- Cadastro e autenticação de usuários com **JWT** (token expira em 3600 segundos) e senha armazenada com hash **BCrypt**.
- Cadastro, consulta, atualização e inativação/reativação de **setores**, **fornecedores** e **insumos**.
- Registro de **entradas** e **saídas** de estoque (`POST /api/movimentacoes`), com histórico imutável.
- Consulta de **alertas de estoque crítico** (`GET /api/alertas/estoque`).
- Inativação lógica de cadastros, preservando o histórico de movimentações.

Tecnologias utilizadas: **Java + Spring Boot**, **Spring Data JPA + Hibernate**, **MySQL**, **Maven**, **Spring Security + JWT**, **Lombok**, **Postman** e **Git/GitHub**.

As 26 operações do contrato estão organizadas em 6 grupos: usuários/auth (7), setores (5), fornecedores (5), insumos (5), movimentações (3) e alertas (1). As regras de negócio vão de **RN-01 a RN-16**, e os testes mínimos são os casos **CT01 a CT22**.

---

## 2. Parte 1 — Problema e solução

### 1. Qual problema a empresa (o cliente) enfrenta?

A indústria de bebidas precisa controlar o estoque de insumos do almoxarifado (garrafas, rótulos, gás CO₂, água, tampinhas etc.). Antes da solução, o controle era feito de forma dispersa, sem um sistema único que garantisse:

- saldo correto dos insumos após entradas e saídas;
- impedimento de saídas que deixem o estoque negativo;
- rastreabilidade de quem lançou cada movimentação e quando;
- alerta automático quando um insumo atinge o estoque mínimo;
- inativação de cadastros sem apagar o histórico.

### 2. Qual será o objetivo do sistema?

Disponibilizar uma **API REST** que o front-end consuma para cadastrar e consultar insumos, lançar movimentações de estoque com validação de regras de negócio, autenticar usuários com JWT e consultar alertas de estoque crítico, tudo com dados persistidos em banco relacional (MySQL) e respeitando o contrato definido com a equipe do front-end.

### 3. Quem serão os usuários do sistema?

- **Visitante (não autenticado):** cadastra usuário (`POST /api/usuarios`) e faz login (`POST /api/auth/login`).
- **Usuário autenticado:** acessa todas as demais rotas protegidas (cadastros, insumos, movimentações, alertas) enviando o token JWT no cabeçalho `Authorization: Bearer`.
Todos os usuários autenticados têm as mesmas permissões (não há perfis no escopo).

### 4. Quais benefícios a solução poderá proporcionar?

- Saldo de estoque sempre atualizado e confiável (somente entradas e saídas alteram o saldo).
- Histórico imutável de movimentações, com usuário, data operacional, data de registro e saldos anterior/posterior.
- Segurança: senhas em hash, rotas protegidas por JWT, nenhuma senha ou hash devolvida nas respostas.
- Prevenção de estoque negativo, inclusive em saídas simultâneas (transação + controle de concorrência).
- Alertas de estoque crítico para reposição oportuna de insumos.
- Cadastros inativos continuam consultáveis por ID; listagens mostram ativos por padrão.

---

## 3. Parte 2 — Requisitos

### 5. Requisitos funcionais (RF)

A equipe documentou **um RF por operação do contrato** (26 no total), na entrega 2 (`Entregaveis/modelagem/requisitos-funcionais.md`). Exemplos:

| RF | Operação | Rota | Status de sucesso |
|----|----------|------|-------------------|
| RF-01 | Cadastrar usuário | `POST /api/usuarios` | 201 (sem senha na resposta) |
| RF-02 | Autenticar usuário | `POST /api/auth/login` | 200 com JWT (expira em 3600s) |
| RF-03 | Consultar dados do usuário autenticado | `GET /api/usuarios/me` | 200 |
| RF-04 | Listar usuários | `GET /api/usuarios` | 200 |
| RF-05 | Buscar usuário por ID | `GET /api/usuarios/{id}` | 200 (inclui inativos) |
| RF-06 | Atualizar usuário | `PUT /api/usuarios/{id}` | 200 (permite reativação) |
| RF-07 | Inativar usuário | `DELETE /api/usuarios/{id}` | 204 sem corpo |
| RF-08 a RF-12 | Setores | `POST/GET/PUT/DELETE /api/setores` | 201 / 200 / 200 / 204 |
| RF-13 a RF-17 | Fornecedores | `POST/GET/PUT/DELETE /api/fornecedores` | 201 / 200 / 200 / 204 |
| RF-18 a RF-22 | Insumos | `POST/GET/PUT/DELETE /api/insumos` | 201 / 200 / 200 / 204 |
| RF-23 | Registrar movimentação | `POST /api/movimentacoes` | 201 |
| RF-24 | Listar histórico de movimentações | `GET /api/movimentacoes` | 200 |
| RF-25 | Buscar movimentação por ID | `GET /api/movimentacoes/{id}` | 200 |
| RF-26 | Consultar alertas de estoque | `GET /api/alertas/estoque` | 200 |

Cada RF registra: identificador, descrição, ator, método e rota, campos de entrada, JSON de saída, status HTTP, erros previstos e regras de negócio relacionadas. Nenhum RF descreve funcionalidade fora do contrato (sem front-end, sem perfis, sem estorno, sem relatórios PDF/Excel).

### 6. Requisitos não funcionais (RNF)

Documentados na entrega 3 (`Entregaveis/modelagem/requisitos-nao-funcionais.md`), com matriz de rastreabilidade **RN → RF → endpoint → CT01 a CT22**. Exemplos de RNF:

- **Segurança:** autenticação JWT, senha com hash BCrypt, rotas públicas somente cadastro e login, respostas 401 no formato JSON do contrato, nenhuma senha/hash na resposta.
- **Desempenho:** consultas indexadas no banco (índices em `nome`, `ativo`, `data_registro`, etc.), ordenação por nome ou `data_registro desc`.
- **Portabilidade:** execução local com Java 17+, Maven e MySQL 8.x; scripts `schema.sql` e `seed.sql` criam o banco do zero.
- **Manutenibilidade:** arquitetura em camadas (Controller → Service → Repository), DTOs, tratamento padronizado de erros (`{status, mensagem, timestamp}`), documentos de explicação linha a linha de cada classe.
- **Confiabilidade:** transação única para saldo + histórico (RN-04); rollback integral em caso de falha; histórico imutável (RN-07); bloqueio de saldo negativo (RN-03).

### 7. Regras de negócio (RN)

Documentadas na entrega 1 (`Entregaveis/modelagem/regras-de-negocio.md`), as **RN-01 a RN-16** do Enunciado, cada uma com impacto na API, ponto de validação no código e forma de verificação (caso CT ou teste). Destaques:

- **RN-01:** saldo começa em zero; muda somente por `ENTRADA` ou `SAIDA`.
- **RN-03:** não permite saldo negativo, inclusive com retiradas simultâneas.
- **RN-04:** saldo e histórico são uma única operação transacional.
- **RN-05:** toda movimentação registra usuário, data operacional, data de registro e saldos anterior/posterior.
- **RN-06:** saída exige setor ativo; lote/validade apenas em entrada; não há saldo por lote.
- **RN-07:** movimentações são imutáveis (não existem PUT/DELETE do histórico).
- **RN-08:** inativos preservam referências; nada de `ON DELETE CASCADE` no histórico.
- **RN-09/RN-10:** inativos consultáveis por ID; reativação via `ativo` no PUT.
- **RN-12:** alerta quando `quantidadeAtual <= estoqueMinimo`, somente insumos ativos.
- **RN-13:** data operacional não pode ser futura.
- **RN-14/RN-15:** cadastro e login públicos; demais rotas exigem JWT; senha nunca devolvida.
- **RN-16:** pesquisa parcial por nome, ignorando caixa.

---

## 4. Parte 3 — Processos, modelos e princípios de Engenharia de Software aplicados

Nesta seção, a equipe identifica o que foi usado no projeto, mesmo que de forma intuitiva, relacionando cada prática ao conteúdo estudado em sala (`engenharia_de_software.md`).

### 8. Modelo de processo escolhido (ou intuitivo)

O projeto seguiu uma sequência de fases definidas no `Diversos/TODO.md` (fases 0 a 21), na ordem:

1. Documentação e modelagem (RN → RF → RNF → casos de uso → banco → classes);
2. Banco de dados (`schema.sql`, `seed.sql`);
3. Código da API (Spring Boot) e coleção Postman;
4. Documentos de explicação do código;
5. Testes, evidências e relatório (CT01 a CT22);
6. Documento técnico e demonstração.

**Análise da equipe:** isso se aproxima do **Modelo Cascata (Waterfall)** nas fases iniciais, porque requisitos, modelagem e banco foram definidos antes da implementação, com entregas bem delimitadas e revisadas antes de passar à próxima etapa. Ao mesmo tempo, houve traços do **Modelo Incremental**, porque o backend foi construído por partes (esqueleto → entidades/DTOs/repositórios → segurança → usuários/setores/fornecedores → insumos/alertas → movimentações → validações/erros), cada parte adicionando funcionalidade ao sistema.

Não houve uso formal de Scrum (sem sprints, product backlog, sprint planning, daily scrum ou retrospectivas documentadas), nem de Kanban visual. O controle de tarefas foi feito pelo `TODO.md` com checklists, e não por um quadro de tarefas.

### 9. Justificativa da escolha (mesmo que implícita)

O contrato técnico já definia rotas, campos, JSON e status HTTP fixos, e o front-end externo já esperava esse contrato. Por isso, fazer a modelagem e o banco antes de codificar reduziu o risco de retrabalho: mudar a rota ou um campo depois quebraria a integração com o front-end. Isso justifica a abordagem mais sequencial (cascata) para requisitos e banco, seguida de entregas incrementais de funcionalidades.

Se o projeto fosse refeito, a equipe avaliaria adotar **Scrum ou Kanban** para organizar o trabalho em ciclos curtos, com revisões frequentes e adaptação a mudanças de escopo.

### 10. Princípios de Engenharia de Software utilizados

| Princípio (`engenharia_de_software.md`, seção 3) | Como foi aplicado no projeto |
|---|---|
| **Rigor e formalidade** | Contrato técnico respeitado à risca; checklist de entregas no `TODO.md`; casos de teste CT01-CT22 com evidência; documentos de revisão por entrega. |
| **Separação de interesses** | O problema foi dividido em partes independentes: usuários/auth, setores, fornecedores, insumos, movimentações e alertas. Cada grupo tem seus próprios endpoints e regras. |
| **Modularidade** | Arquitetura em camadas: **Controller → Service → Repository**, com pacotes separados (`controller`, `service`, `repository`, `model`, `dto`, `exception`, `security`, `config`). Cada módulo tem responsabilidade específica. |
| **Alta coesão** | Cada classe concentra responsabilidades relacionadas: `MovimentacaoService` trata as regras de estoque; `InsumoRepository` trata consultas de insumos; `JwtUtil` trata somente geração/validação de token. |
| **Baixo acoplamento** | As camadas dependem umas das outras por interfaces (DTOs, repositórios). O controller não acessa o banco diretamente; chama o service, que chama o repository. |
| **Abstração** | DTOs representam apenas os dados necessários para a API (ex.: resposta de usuário nunca traz senha ou hash). Entidades JPA mapeiam apenas o que interage com o banco. |
| **Antecipação a mudanças** | Inativação lógica permite reativar cadastros sem apagar registros; o banco não usa `ON DELETE CASCADE` no histórico, preservando referências; scripts criam o banco do zero. |
| **Generalidade** | O tratamento de erros é centralizado no `GlobalExceptionHandler`, reutilizável por todos os endpoints. O padrão de erro JSON (`{status, mensagem, timestamp}`) é o mesmo em toda a API. |
| **Incrementação** | O código foi entregue por fases: esqueleto → persistência → segurança → cadastros → insumos → movimentações → erros/testes. |

### 11. Manutenção do software após a implantação

Segundo a seção 14 do material de estudo, a manutenção pode ser corretiva, adaptativa, perfectiva e preventiva. No projeto:

- **Corretiva:** correção de erros encontrados nos testes CT01-CT22 (ex.: status HTTP incorreto, campo obrigatório faltando, saldo não atualizado).
- **Adaptativa:** adaptação a mudanças de versão do Java, Spring Boot ou MySQL; atualização da chave JWT por variável de ambiente (não versionada).
- **Perfectiva:** melhorias de desempenho (índices no banco), ordem de leitura dos documentos de explicação para a banca, refinamento de mensagens de erro.
- **Preventiva:** `ddl-auto=validate` (o Hibernate valida o schema sem criar tabelas), CHECK constraints no MySQL (saldo não negativo, quantidade positiva, data não futura, setor ativo para saída, etc.) e triggers que blindam regras de negócio no próprio banco.

---

## 5. Parte 4 — Modelagem

### 12. Diagrama de Casos de Uso

Entrega 4 (`Entregaveis/modelagem/diagrama-casos-de-uso.md`). Atores: **Visitante** (cadastro e login) e **Usuário autenticado** (demais operações). Casos de uso rastreados para os RF e endpoints do contrato. Nenhum caso de uso de front-end, tela ou relatório (fora do escopo).

> Observação: o arquivo atual contém um link para uma ferramenta externa de diagrama. Para ser verificável na entrega, o diagrama deve estar como imagem/PDF ou fonte dentro do próprio repositório (ver proposta de melhorias na seção 7).

### 13. Diagrama de Classes

Entrega 7 (`Entregaveis/modelagem/diagrama-classes.md`). Classes do domínio: `Usuario`, `Setor`, `Fornecedor`, `Insumo`, `Movimentacao`; enums `TipoMovimentacao` (ENTRADA/SAIDA) e `UnidadeMedida` (UN/KG/L). Relacionamentos e multiplicidades compatíveis com o diagrama de banco e com o contrato.

### 14. Diagrama de Atividades

O material de sala sugere um diagrama de atividades para entrada ou saída de veículo (estudo de caso). No nosso projeto, o fluxo equivalente é o **lançamento de movimentação de estoque**:

1. Usuário autenticado envia `POST /api/movimentacoes` com tipo, insumo, quantidade, data operacional e (opcional) setor, lote e validade.
2. Sistema valida: insumo ativo, tipo válido, quantidade positiva, data não futura, unidade compatível (UN inteira), setor ativo se saída, lote/validade apenas se entrada.
3. Sistema abre transação, busca insumo com controle de concorrência, calcula saldos anterior/atual.
4. Se saldo suficiente (saída), grava movimentação e atualiza saldo; senão retorna 409.
5. Retorna 201 com os dados da movimentação.

Esse fluxo pode ser representado em um diagrama de atividades com decisões (insumo ativo? saldo suficiente? tipo entrada ou saída?) e ramificações de exceção (400, 401, 404, 409).

---

## 6. Parte 5 — Gerenciamento

### 15. Atividades necessárias para desenvolver o sistema

Conforme as fases 0 a 21 do `Diversos/TODO.md`:

| Fase | Atividade |
|------|-----------|
| 0 | Ler documentos-base e preparar ambiente (Java, Maven, MySQL, Postman, Git, OpenCode) |
| 1 | Documento de regras de negócio (RN-01 a RN-16) |
| 2 | Documento de requisitos funcionais (26 operações) |
| 3 | Documento de requisitos não funcionais + matriz de rastreabilidade |
| 4 | Diagrama de casos de uso |
| 5 | Descrição textual de cada elipse (casos de uso) |
| 6 | Diagrama de banco de dados (MySQL) |
| 7 | Diagrama de classes (UML) |
| 8 | Script de estrutura `schema.sql` e validação em banco limpo |
| 9–15 | Código do Spring Boot: esqueleto, entidades/DTOs/repositórios, JWT/BCrypt, cadastros, insumos/alertas, movimentações/transação/concorrência, validações/erros |
| 16 | `seed.sql` com dados de demonstração e carga no MySQL |
| 17 | Documentos de explicação (schema, seed e uma por classe do código) |
| 18 | Testes, coleção Postman e evidências (CT01 a CT22) |
| 19 | Documento técnico e instruções de execução |
| 20 | Ensaio da demonstração e da banca |
| 21 | Conferência final e entrega |

### 16. Cronograma de desenvolvimento

A equipe seguiu a ordem de execução das 15 entregas do `TODO.md` (seção 1.2), com checklist de “Feito?” por entrega. Um cronograma semanal sugerido (com base na seção 12 do material de estudo) seria:

| Atividade | Semana sugerida |
|-----------|-----------------|
| Levantamento de requisitos e leitura do contrato | 1 |
| Documentos de RN, RF e RNF + casos de uso | 2 |
| Diagramas de banco e classes | 3 |
| Script `schema.sql` e validação no MySQL | 4 |
| Esqueleto e entidades do backend | 5 |
| Segurança (JWT/BCrypt) e cadastros | 6 |
| Insumos, alertas e movimentações | 7 |
| Transação, concorrência e tratamento de erros | 8 |
| `seed.sql` e carga de demonstração | 9 |
| Documentos de explicação do código | 10 |
| Testes, Postman e evidências CT01-CT22 | 11 |
| Documento técnico e README | 12 |
| Ensaio da demonstração e entrega final | 13 |

### 17. Riscos do projeto

| Risco | Impacto | Mitigação adotada |
|-------|---------|-------------------|
| Alterar o contrato (rotas/campos/status) | Quebra a integração com o front-end externo | Regra de ouro do README; contrato como fonte de verdade |
| Saldo negativo em saídas simultâneas | Inconsistência de estoque | Transação + controle de concorrência + CHECK no banco |
| Versão de senha/token no Git | Vazamento de credenciais | Variáveis de ambiente; `.gitignore`; nenhuma senha real versionada |
| Erro parcial ao registrar movimentação | Histórico sem saldo ou saldo sem histórico | Transação única (RN-04) com rollback integral |
| Inativação que apaga histórico | Perda de rastreabilidade | Inativação lógica; FKs com `ON DELETE RESTRICT`; nenhum `CASCADE` |
| Documentação desatualizada em relação ao código | Banca não consegue explicar alteração ao vivo | Documentos de explicação linha a linha (entrega 12) e revisão antes de entregar |

### 18. Ferramentas utilizadas

| Categoria | Ferramenta | Finalidade |
|-----------|------------|------------|
| IDE | IntelliJ IDEA / VS Code | Desenvolver e editar código Java |
| Linguagem/Framework | Java 17+ + Spring Boot | API REST |
| Persistência | Spring Data JPA + Hibernate + MySQL 8.x | Banco relacional |
| Segurança | Spring Security + JWT + BCrypt | Autenticação e hash de senha |
| Build | Maven | Gerenciar dependências e build |
| Testes | Postman | Testar as 26 operações e os CT01-CT22 |
| Controle de versão | Git + GitHub | Versionar código, branches, Pull Requests, commits |
| Modelagem | Draw.io / MySQL Workbench (sugerido) | Diagramas de banco, classes e casos de uso |
| Documentação | Markdown | README, TODO, documentos de explicação, entregas |
| Gerência | TODO.md (checklists) | Organizar atividades e entregas |

### 19. Como a equipe realizou os testes

- **Testes manuais no Postman:** coleção com as 26 operações, ambiente com `baseUrl` e `token`; login primeiro, depois uso do Bearer nas rotas protegidas.
- **Casos CT01 a CT22:** cada caso executado com registro de resultado esperado, resultado observado e evidência (print/log/export da coleção).
- **Testes de erro:** sem token, token inválido, estoque insuficiente, data futura, cadastro duplicado, insumo inativo, quantidade negativa/zero.
- **Teste de concorrência (CT20):** duas saídas simultâneas com saldo insuficiente — uma deve falhar com 409, saldo nunca negativo.
- **Teste de rollback (CT19):** falha durante registro de movimentação deve fazer rollback integral.
- **Testes automatizados:** `mvn test` com `BUILD SUCCESS` (testes de aplicação e persistência).
- **Carga do zero:** executar `schema.sql` + `seed.sql` em banco limpo, subir a API e repetir fluxos principais.

### 20. Funcionalidades entregues primeiro

Seguindo a lógica de incrementação, a ordem de entrega foi:

1. Segurança (JWT/BCrypt) + cadastro e login de usuários (rotas públicas).
2. Cadastros de setores, fornecedores e insumos (ativos/inativos).
3. Movimentações de estoque (entrada/saída) com transação, saldo e histórico.
4. Alertas de estoque crítico.
5. Testes, evidências, documentação e demonstração.

---

## 7. Proposta de melhorias para futuras versões ou novos projetos

Com base na reflexão sobre os conceitos de Engenharia de Software, a equipe propõe as seguintes melhorias:

### Metodologia e gestão

- **Adotar uma metodologia ágil estruturada** (Scrum ou Kanban), com sprints definidos, product backlog, sprint planning, daily scrum e retrospectivas. Isso traz maior controle de prazos, rastreabilidade de tarefas e espaço para adaptação a mudanças.
- **Definir uma “Definição de Pronto” (DoD)** clara para cada entrega (ex.: código revisado, teste aprovado, documentação atualizada, evidência no Postman).
- **Usar um quadro de tarefas** (GitHub Projects, Trello ou Jira) com issues vinculadas a cada RF/RN e a cada caso de teste CT.
- **Registrar retrospectivas** após cada ciclo, listando o que deu certo, o que deu errado e ações de melhoria.

### Qualidade e testes

- **Ampliar testes automatizados:** testes de unidade para services e repositories, testes de integração para controllers com `MockMvc`, e testes de contrato para garantir que o JSON respeite o Contrato Técnico.
- **Automatizar a execução dos CT01-CT22** (ex.: com Newman ou scripts) para evitar testes apenas manuais.
- **Adicionar CI/CD** (ex.: GitHub Actions) para rodar testes automaticamente a cada push/pull request.

### Documentação e modelagem

- **Substituir links externos de diagramas** (Lucidchart/Lucidspark) por arquivos verificáveis dentro do repositório (imagem, PDF ou fonte do diagrama), como exigido pelos critérios de entrega.
- **Manter os documentos de explicação (entrega 12) atualizados** sempre que o código mudar, para que a banca consiga explicar e alterar ao vivo com segurança.
- **Adicionar documentação da API** (Swagger/OpenAPI) para facilitar o consumo pelo front-end e a consulta de endpoints.

### Segurança e operações

- **Centralizar segredos** com variáveis de ambiente e `.env.example` (somente nomes de variáveis, nunca valores reais).
- **Adicionar logs estruturados** para auditoria de quem fez o que e quando (além do já registrado na movimentação).
- **Implementar paginação** nas listagens de cadastros e histórico, para evitar consultas pesadas quando o volume de dados crescer.

### Banco de dados

- **Avaliar restrições adicionais no banco** (ex.: índice parcial ou trigger para unicidade de `nome` apenas entre registros ativos de setores/fornecedores/insumos), já que hoje parte dessa validação fica no service Java.
- **Documentar a decisão de concorrência** (lock pessimista, atualização atômica ou lock otimista) no documento técnico, já que é um ponto de peso na avaliação.

---

## 8. Conclusão

Mesmo sem ter utilizado formalmente uma metodologia de desenvolvimento, a equipe aplicou, de maneira intuitiva, diversos conceitos de Engenharia de Software: separação de interesses, modularidade, alta coesão, baixo acoplamento, abstração, antecipação a mudanças, generalidade e incrementação. O processo seguiu uma sequência próxima ao modelo cascata nas fases de requisitos, modelagem e banco, com entregas incrementais no código. Houve preocupação com qualidade (tratamento padronizado de erros, testes CT01-CT22, transação e concorrência), segurança (JWT, BCrypt, rotas protegidas) e documentação (entregas 1 a 15 do `TODO.md`).

Os principais pontos de melhoria para futuros projetos são a adoção de uma metodologia ágil com cerimônias definidas, a automação de testes e de integração contínua, e a manutenção rigorosa da documentação alinhada ao código. Isso tornará o desenvolvimento mais previsível, rastreável e preparado para manutenção e evolução.

---

**Autores:** equipe do Projeto Integrador — Indústria de Bebidas (lista oficial em `docs/colaboradores.md`).  
**Fontes consultas:** `engenharia_de_software.md`, `Diversos/TODO.md`, `README.md`, `Entregaveis/modelagem/`, `Entregaveis/Banco de Dados/`, `docs/explicacao/`.
