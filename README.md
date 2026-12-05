# Projeto Integrador — Indústria de Bebidas (API REST)

Sistema de **almoxarifado e controle de estoque** para uma indústria de bebidas. A solução foi dividida entre duas empresas: a primeira já desenvolveu o **front-end web**; a nossa equipe é responsável por implementar **somente a API REST**, as regras de negócio e a integração com o banco de dados.

O front-end vai consumir exatamente as URLs, os métodos HTTP e os formatos JSON definidos no **Contrato Técnico da API**. Por isso, a regra mais importante do projeto é: **não alterar rotas, nomes de campos, formatos JSON ou códigos HTTP para "facilitar" a implementação**.

## O que o projeto é

Uma **API REST** feita em **Java + Spring Boot**, integrada a um banco relacional, que permite:

- cadastrar e autenticar usuários com **JWT**;
- cadastrar setores, fornecedores e insumos;
- registrar **entradas** e **saídas** de estoque;
- manter o **histórico imutável** de movimentações;
- consultar **alertas** de estoque crítico;
- inativar cadastros sem perder o histórico.

O front-end é externo. A equipe **não** desenvolve telas, HTML, CSS, JavaScript, Swing, WindowBuilder ou aplicativo desktop.

## Fontes de verdade

- `Diversos/Enunciado_Projeto_Integrador_Industria_Bebidas.docx` — contexto, tecnologias, módulos, regras de negócio (RN-01 a RN-16) e entregáveis.
- `Diversos/Contrato_Tecnico_API_Industria_Bebidas.docx` — contrato de integração com as **26 operações**, JSON, status HTTP, filtros, ordenação e erros.
- `Diversos/Projeto Integrador Módulo 2 - Industria_Bebidas.pdf.OLD` — PDF antigo, **obsoleto**. Não usar.

## Explicações das classes (`docs/explicacao/`)

O repositório traz, na pasta `docs/explicacao/`, um documento `.md` por classe do código-fonte (entidades, DTOs, repositories, services, controllers, exceções, segurança, configuração e teste). Cada arquivo explica linha por linha, sem imports, e cita a relação com o contrato da API e as regras de negócio.

Para ler tudo na ordem certa, siga o **roadmap**:

👉 [`docs/explicacao-roadmap.md`](docs/explicacao-roadmap.md)

O roadmap organiza a leitura em ciclos:

1. **Base da aplicação** — `BebidasApplication`, `application.properties`, `SecurityConfig`.
2. **Ciclo do Usuário (e login)** — `Usuario`, `UsuarioDTO`, `UsuarioRequest`, `UsuarioRepository`, `UsuarioService`, `UsuarioController`, `AuthController`, `LoginRequest`, `LoginResponse`.
3. **Ciclo do Fornecedor** — `Fornecedor`, `FornecedorDTO`, `FornecedorRequest`, `FornecedorRepository`, `FornecedorService`, `FornecedorController`.
4. **Ciclo do Setor** — `Setor`, `SetorDTO`, `SetorRequest`, `SetorRepository`, `SetorService`, `SetorController`.
5. **Ciclo do Insumo** — `Insumo`, `InsumoDTO`, `InsumoRequest`, `InsumoRepository`, `InsumoService`, `InsumoController`.
6. **Ciclo da Movimentação (estoque)** — `Movimentacao`, `MovimentacaoDTO`, `MovimentacaoRequest`, `MovimentacaoRepository`, `MovimentacaoService`, `MovimentacaoController`.
7. **Ciclo do Alerta de Estoque** — `AlertaDTO`, `AlertaService`, `AlertaController`.
8. **Erros e exceções** — `MensagemErroDTO`, `ValidationException`, `BusinessException`, `AlreadyExistsException`, `EntidadeDuplicadaException`, `EntidadeInativaException`, `EstoqueInsuficienteException`, `NotFoundIdException`, `EntityNotFoundException`, `GlobalExceptionHandler`.
9. **Segurança JWT** — `JwtUtil`, `JwtAuthFilter`, `RestAuthenticationEntryPoint`, `UserDetailsImpl`, `UserDetailsServiceImpl`.
10. **Utilitário e teste** — `FiltroAtivo`, `BebidasApplicationTests`.

Cada arquivo `.md` individual já cita as classes com as quais aquela classe interage, então você não precisa pular de um arquivo para outro para entender as conexões.

## O que a equipe entrega (15 entregas)

A numeração abaixo é a **ordem de execução**, usada nos documentos de entrega:

| # | Entrega | Item do Enunciado |
|---|---|---|
| 1 | Documento de regras de negócio (RN-01 a RN-16) | adicional |
| 2 | Documento de requisitos funcionais (um RF por operação, 26 no total) | adicional |
| 3 | Documento de requisitos não funcionais + matriz de rastreabilidade | adicional |
| 4 | Diagrama de casos de uso | adicional |
| 5 | Documento de casos de uso (descrição textual de cada elipse) | adicional |
| 6 | Diagrama de banco de dados (MySQL) | adicional |
| 7 | Diagrama de classes (UML) | adicional |
| 8 | `schema.sql` — script de estrutura | item 2 |
| 9 | `seed.sql` — dados de demonstração | item 2 |
| 10 | Código-fonte completo do Spring Boot | item 1 |
| 11 | Coleção Postman com as 26 operações | item 3 |
| 12 | Pasta de documentos de explicação (schema, seed e uma por classe do código) | adicional |
| 13 | Relatório curto de testes (CT01 a CT22) | item 4 |
| 14 | Documento técnico | item 5 |
| 15 | Demonstração prática | item 6 |

No repositório, as entregas ficam em `Entregaveis/`, separadas por matéria: `banco/`, `modelagem/` (Modelagem de Sistemas) e a pasta de Programação de Aplicativos.

## Regras de negócio que não podem falhar (RN-01 a RN-16)

- **RN-01** — O saldo começa em zero e só muda por `ENTRADA` ou `SAIDA`; nunca por edição direta do cadastro.
- **RN-02** — Entradas aumentam e saídas diminuem o saldo; quantidades positivas e compatíveis com a unidade (`UN` inteira; `KG`/`L` até 3 casas).
- **RN-03** — Não permitir saldo negativo, inclusive com duas retiradas simultâneas.
- **RN-04** — Histórico e atualização de saldo são uma única operação transacional; falha não pode gerar atualização parcial.
- **RN-05** — Toda movimentação registra usuário autenticado, data operacional, data/hora real do registro e saldos anterior/posterior.
- **RN-06** — `SAIDA` exige setor ativo; `ENTRADA` pode ter lote e validade opcionais; não há saldo separado por lote.
- **RN-07** — Movimentações são imutáveis: não existem endpoints de edição ou exclusão do histórico.
- **RN-08** — Insumos com histórico e cadastros relacionados preservam referências e são inativados quando necessário.
- **RN-09** — Cadastros inativos continuam consultáveis por ID; listagens mostram ativos por padrão e aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10** — Setores, fornecedores, insumos e usuários podem ser reativados pela atualização de `ativo`.
- **RN-11** — Cada insumo tem um único fornecedor principal; alterações respeitam vínculos e situação ativa.
- **RN-12** — Alerta quando `quantidadeAtual <= estoqueMinimo`, considerando somente insumos ativos.
- **RN-13** — A data operacional é informada pelo cliente, não pode ser futura e não altera a ordem contábil dos saldos.
- **RN-14** — Cadastro de usuário e login são públicos; todos os demais endpoints exigem JWT.
- **RN-15** — Todos os usuários autenticados têm as mesmas permissões; a senha nunca é devolvida.
- **RN-16** — Pesquisa de insumos por nome é parcial e ignora caixa; a ordenação alfabética pode usar recursos do banco ou de Java.

O detalhe de cada regra está no **Enunciado**. O detalhe de cada endpoint está no **Contrato Técnico**.

## As 26 operações (mapa rápido)

| Grupo | Operações | Total |
|---|---|---|
| Usuários e autenticação | `POST /api/usuarios`, `POST /api/auth/login`, `GET /api/usuarios/me`, `GET /api/usuarios`, `GET /api/usuarios/{id}`, `PUT /api/usuarios/{id}`, `DELETE /api/usuarios/{id}` | 7 |
| Setores | `POST /api/setores`, `GET /api/setores`, `GET /api/setores/{id}`, `PUT /api/setores/{id}`, `DELETE /api/setores/{id}` | 5 |
| Fornecedores | `POST /api/fornecedores`, `GET /api/fornecedores`, `GET /api/fornecedores/{id}`, `PUT /api/fornecedores/{id}`, `DELETE /api/fornecedores/{id}` | 5 |
| Insumos | `POST /api/insumos`, `GET /api/insumos`, `GET /api/insumos/{id}`, `PUT /api/insumos/{id}`, `DELETE /api/insumos/{id}` | 5 |
| Movimentações | `POST /api/movimentacoes`, `GET /api/movimentacoes`, `GET /api/movimentacoes/{id}` | 3 |
| Alertas | `GET /api/alertas/estoque` | 1 |

Regras gerais do contrato:

- Base URL `/api`; `Content-Type` e `Accept: application/json`.
- IDs inteiros positivos; datas operacionais `YYYY-MM-DD`; timestamps ISO 8601 com fuso.
- Listas retornam arrays JSON, inclusive vazios.
- Todas as rotas exigem `Authorization: Bearer <JWT>`, **exceto** `POST /api/usuarios` e `POST /api/auth/login`.
- O token expira em **3600 segundos**.
- `GET` nunca altera estado.
- A API não expõe senhas nem hashes.

## Erros e códigos HTTP

| HTTP | Situação | Exemplo de mensagem |
|---|---|---|
| 400 | Validação de entrada | `O campo nome é obrigatório` |
| 401 | Credenciais inválidas ou token ausente/inválido/expirado | `Credenciais inválidas` / `Autenticação necessária` |
| 404 | Recurso não encontrado | `Insumo não encontrado` |
| 409 | Violação de regra/estado (duplicidade, estoque insuficiente, insumo inativo) | `Quantidade solicitada superior ao estoque disponível` |
| 500 | Falha inesperada | `Erro interno do servidor` |

O corpo de erro deve seguir:

```json
{
  "status": 409,
  "mensagem": "Quantidade solicitada superior ao estoque disponível",
  "timestamp": "2026-11-05T15:20:00-03:00"
}
```

Nunca devolva stack trace ou detalhes internos ao cliente.

## Tecnologias obrigatórias

| Área | Tecnologia / responsabilidade |
|---|---|
| Linguagem e framework | Java + Spring Boot |
| Camada HTTP | Spring Web; endpoints REST; JSON |
| Persistência | Spring Data JPA + Hibernate; banco relacional |
| Organização | Camadas Controller, Service e Repository |
| Segurança | Autenticação **JWT** implementada com **Spring Security**; senha armazenada com hash **BCrypt** |
| Validação | Regras de negócio e tratamento padronizado de erros |
| Produtividade | **Lombok** para reduzir código repetitivo nas entidades, DTOs e classes de domínio |
| Verificação | Postman ou ferramenta equivalente; evidências de testes |

Ferramentas sugeridas: **IntelliJ IDEA** (ou outra IDE Java), **MySQL** (ou o banco relacional definido na disciplina de Modelagem), **Maven** e **Postman**.

## Arquitetura esperada

```text
Front-end externo
       │  HTTP/JSON + Bearer <JWT>
       ▼
Controller  →  Service  →  Repository  →  Banco relacional
       │             │
       │             └─ regras de negócio, transações, concorrência
       └─ recebe a requisição, valida o DTO e devolve o status HTTP
```

- **Controller:** expõe a rota, recebe o JSON, usa `@Valid` e devolve a resposta com o status correto.
- **Service:** aplica as regras de negócio, controla transações e converte entidades em DTOs.
- **Repository:** consulta e grava no banco com Spring Data JPA.
- **DTO:** objeto de entrada/saída; nunca devolva a entidade com senha ou hash.
- **Exception Handler:** centraliza os erros no formato `{status, mensagem, timestamp}`.
- **Security:** `SecurityFilterChain` e o filtro JWT do **Spring Security** validam o token antes de liberar os endpoints protegidos; apenas cadastro de usuário e login são públicos.

## Glossário rápido

| Palavra | O que significa na prática |
|---|---|
| **API REST** | Conjunto de endpoints HTTP que o front-end usa para ler e gravar dados. |
| **Endpoint** | Rota HTTP exposta pela API (ex.: `POST /api/auth/login`). |
| **JWT** | Token assinado que identifica o usuário autenticado e expira em 3600 segundos. |
| **Bearer** | Formato do cabeçalho `Authorization: Bearer <token>`. |
| **Hash** | Transformação irreversível usada para guardar a senha com segurança (ex.: BCrypt). |
| **DTO** | Objeto simples de transporte de dados entre camadas ou pela API. |
| **Controller** | Camada que recebe a requisição HTTP e devolve a resposta. |
| **Service** | Camada que aplica as regras de negócio e controla transações. |
| **Repository** | Interface Spring Data usada para consultar e gravar no banco. |
| **Entidade JPA** | Classe Java anotada com `@Entity` que representa uma tabela. |
| **Transação** | Conjunto de operações que só é confirmado se tudo der certo; em falha, há rollback. |
| **Lock** | Mecanismo para evitar que duas operações concorrentes deixem o saldo negativo. |
| **Inativação lógica** | Marcar `ativo=false` sem apagar o registro nem quebrar o histórico. |
| **Saldo** | `quantidadeAtual` do insumo, alterada somente por movimentações. |
| **Data operacional** | `dataMovimentacao` informada pelo cliente; não pode ser futura. |
| **Data de registro** | `dataRegistro` gerada pelo servidor no momento do lançamento. |
| **Alerta crítico** | Insumo ativo com `quantidadeAtual <= estoqueMinimo`. |
| **Postman** | Ferramenta para enviar requisições à API e guardar as evidências de teste. |
| **Spring Security** | Framework que aplica os filtros de autenticação: libera as rotas públicas, exige o JWT nas demais e padroniza o 401. |
| **Lombok** | Biblioteca que gera getters, setters e construtores em tempo de compilação, evitando código repetitivo. |
| **Contrato** | O documento `Contrato_Tecnico_API_Industria_Bebidas.docx`, que define as 26 operações. |

## Como começar a contribuir

1. Leia o **Enunciado** e o **Contrato Técnico** (fontes de verdade).
2. Siga o [`docs/explicacao-roadmap.md`](docs/explicacao-roadmap.md) para entender o código.
3. Toda alteração entra no projeto com um commit que registra quem fez (lista oficial em `docs/colaboradores.md`).
4. Nunca cole senhas, chaves JWT ou dados pessoais no chat nem em arquivos do projeto.

Dica para a banca: não cole código que você não sabe explicar. Se precisar de ajuda, peça o "porquê" antes de usar.
