# Roadmap de leitura — explicações das classes

**Pasta dos arquivos:** `docs/explicacao/`  
**Objetivo:** ordem simples para ler os `.md` e entender o sistema inteiro, do início ao fim.

---

## Como ler

Leia na ordem abaixo. Cada ciclo segue a mesma lógica:

1. **Entidade** — como os dados ficam no banco
2. **DTO** — o que entra e sai da API (JSON)
3. **Repository** — como a aplicação acessa o banco
4. **Service** — as regras de negócio
5. **Controller** — os endpoints HTTP expostos

Ao final de cada ciclo, você entende completamente aquele pedaço do sistema.

---

## 1. Base da aplicação

Leia primeiro:

- [`BebidasApplication.md`](explicacao/BebidasApplication.md) — ponto de partida do programa
- [`application.properties.md`](explicacao/application.properties.md) — porta, banco, scripts SQL, chave JWT
- [`SecurityConfig.md`](explicacao/SecurityConfig.md) — rotas públicas, sessão sem estado, filtro JWT

---

## 2. Ciclo do Usuário (e login)

- [`Usuario.md`](explicacao/Usuario.md) — entidade (tabela `usuarios`)
- [`UsuarioDTO.md`](explicacao/UsuarioDTO.md) — dados que saem na resposta (sem senha)
- [`UsuarioRequest.md`](explicacao/UsuarioRequest.md) — dados que entram no cadastro
- [`UsuarioUpdateRequest.md`](explicacao/UsuarioUpdateRequest.md) — dados que entram na atualização
- [`UsuarioRepository.md`](explicacao/UsuarioRepository.md) — acesso ao banco de usuários
- [`UsuarioService.md`](explicacao/UsuarioService.md) — regras: cadastro, hash de senha, inativação, reativação
- [`UsuarioController.md`](explicacao/UsuarioController.md) — endpoints: cadastro, `GET /me`, listar, buscar por ID, atualizar, inativar
- [`AuthController.md`](explicacao/AuthController.md) — endpoint público de login (`POST /api/auth/login`)
- [`LoginRequest.md`](explicacao/LoginRequest.md) — login e senha que entram
- [`LoginResponse.md`](explicacao/LoginResponse.md) — token, tipo e expiração que saem

---

## 3. Ciclo do Fornecedor

- [`Fornecedor.md`](explicacao/Fornecedor.md) — entidade (tabela `fornecedores`)
- [`FornecedorDTO.md`](explicacao/FornecedorDTO.md) — dados que saem na resposta
- [`FornecedorRequest.md`](explicacao/FornecedorRequest.md) — dados que entram
- [`FornecedorRepository.md`](explicacao/FornecedorRepository.md) — acesso ao banco
- [`FornecedorService.md`](explicacao/FornecedorService.md) — regras: CNPJ único, excluir ou inativar se houver insumos
- [`FornecedorController.md`](explicacao/FornecedorController.md) — endpoints: cadastrar, listar, buscar por ID, atualizar, excluir/inativar

---

## 4. Ciclo do Setor

- [`Setor.md`](explicacao/Setor.md) — entidade (tabela `setores`)
- [`SetorDTO.md`](explicacao/SetorDTO.md) — dados que saem na resposta
- [`SetorRequest.md`](explicacao/SetorRequest.md) — dados que entram
- [`SetorRepository.md`](explicacao/SetorRepository.md) — acesso ao banco
- [`SetorService.md`](explicacao/SetorService.md) — regras: nome único entre ativos, excluir ou inativar se houver movimentações
- [`SetorController.md`](explicacao/SetorController.md) — endpoints: cadastrar, listar, buscar por ID, atualizar, excluir/inativar

---

## 5. Ciclo do Insumo

- [`Insumo.md`](explicacao/Insumo.md) — entidade (tabela `insumos`, saldo começa em zero)
- [`InsumoDTO.md`](explicacao/InsumoDTO.md) — dados que saem na resposta
- [`InsumoRequest.md`](explicacao/InsumoRequest.md) — dados que entram
- [`InsumoRepository.md`](explicacao/InsumoRepository.md) — acesso ao banco (busca por nome, lock pessimista)
- [`InsumoService.md`](explicacao/InsumoService.md) — regras: fornecedor ativo, unidade imutável, estoque mínimo, excluir ou inativar se houver movimentações
- [`InsumoController.md`](explicacao/InsumoController.md) — endpoints: cadastrar, listar (com filtro por nome), buscar por ID, atualizar, excluir/inativar

---

## 6. Ciclo da Movimentação (estoque)

- [`Movimentacao.md`](explicacao/Movimentacao.md) — entidade (tabela `movimentacoes`, histórico imutável)
- [`MovimentacaoDTO.md`](explicacao/MovimentacaoDTO.md) — dados que saem na resposta (inclui saldos anterior e atual)
- [`MovimentacaoRequest.md`](explicacao/MovimentacaoRequest.md) — dados que entram no lançamento
- [`MovimentacaoRepository.md`](explicacao/MovimentacaoRepository.md) — acesso ao banco (filtros e ordenação)
- [`MovimentacaoService.md`](explicacao/MovimentacaoService.md) — regras: validar insumo ativo, tipo, quantidade, data futura, saldo negativo, setor ativo para saída, lote/validade apenas para entrada, transação única
- [`MovimentacaoController.md`](explicacao/MovimentacaoController.md) — endpoints: registrar (POST), listar histórico com filtros, buscar por ID

---

## 7. Ciclo do Alerta de Estoque

- [`AlertaDTO.md`](explicacao/AlertaDTO.md) — dados do alerta (insumo crítico)
- [`AlertaService.md`](explicacao/AlertaService.md) — regra: alerta quando `quantidadeAtual <= estoqueMinimo`, apenas insumos ativos, ordenados por nome
- [`AlertaController.md`](explicacao/AlertaController.md) — endpoint: `GET /api/alertas/estoque`

---

## 8. Erros e exceções

- [`MensagemErroDTO.md`](explicacao/MensagemErroDTO.md) — padrão de resposta de erro: `{ status, mensagem, timestamp }`
- [`ValidationException.md`](explicacao/ValidationException.md) — erro de entrada (HTTP 400)
- [`BusinessException.md`](explicacao/BusinessException.md) — violação de regra de negócio genérica (HTTP 409)
- [`AlreadyExistsException.md`](explicacao/AlreadyExistsException.md) — valor único duplicado (HTTP 409)
- [`EntidadeDuplicadaException.md`](explicacao/EntidadeDuplicadaException.md) — campo único já cadastrado (HTTP 409)
- [`EntidadeInativaException.md`](explicacao/EntidadeInativaException.md) — cadastro inativo usado em operação (HTTP 409)
- [`EstoqueInsuficienteException.md`](explicacao/EstoqueInsuficienteException.md) — saída maior que o saldo (HTTP 409)
- [`NotFoundIdException.md`](explicacao/NotFoundIdException.md) — recurso não encontrado pelo ID (HTTP 404)
- [`EntityNotFoundException.md`](explicacao/EntityNotFoundException.md) — mantida por compatibilidade (HTTP 404)
- [`GlobalExceptionHandler.md`](explicacao/GlobalExceptionHandler.md) — tratador central que converte exceções em respostas HTTP padronizadas

---

## 9. Segurança JWT

- [`JwtUtil.md`](explicacao/JwtUtil.md) — gera, valida e extrai dados do token (expira em 3600 segundos)
- [`JwtAuthFilter.md`](explicacao/JwtAuthFilter.md) — filtro que valida o token em cada requisição
- [`RestAuthenticationEntryPoint.md`](explicacao/RestAuthenticationEntryPoint.md) — respostas 401/403 no formato JSON do contrato
- [`UserDetailsImpl.md`](explicacao/UserDetailsImpl.md) — adapta o usuário para o Spring Security (usuário inativo não autentica)
- [`UserDetailsServiceImpl.md`](explicacao/UserDetailsServiceImpl.md) — carrega o usuário pelo login durante a autenticação

---

## 10. Utilitário e teste

- [`FiltroAtivo.md`](explicacao/FiltroAtivo.md) — interpreta o parâmetro `?ativo=true|false|todos` nas listagens
- [`BebidasApplicationTests.md`](explicacao/BebidasApplicationTests.md) — teste simples que verifica se a aplicação sobe

---

## Correlações entre classes

Em cada arquivo `.md` individual, na seção **"Relação com o contrato da API e regras de negócio"** ou no corpo da explicação, já estão citadas as classes com as quais aquela classe interage (ex: `UsuarioService` usa `UsuarioRepository` e `PasswordEncoder`; `MovimentacaoController` usa `JwtUtil` e `UsuarioService`). Você não precisa pular de um arquivo para outro para entender — as conexões já estão descritas ali.

---

## Dica rápida para apresentar

- Comece pelos **ciclos 2 a 6** para explicar o que cada entidade faz e seus endpoints.
- Use o **ciclo 7** para mostrar o alerta de estoque (RN-12).
- Use o **ciclo 8** para mostrar que a API trata erros de forma padronizada (sem vazar stack traces).
- Use o **ciclo 9** para explicar JWT, hash de senha e por que rotas são protegidas.
