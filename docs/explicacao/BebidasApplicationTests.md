# Explicação da classe `BebidasApplicationTests`

**Caminho:** `src/test/java/com/senai/bebidas/BebidasApplicationTests.java`  
**Pacote:** `com.senai.bebidas`  
**O que é:** Classe de teste de integração básica. Verifica se o contexto do Spring Boot sobe corretamente.

## Resumo para quem não sabe nada de código

Este é um teste simples que serve para confirmar que a aplicação inicia sem erros. Ele não testa nenhum endpoint específico, apenas verifica se o Spring consegue carregar todos os beans (controllers, services, repositories, configurações de segurança, etc.) quando a aplicação sobe. Se o contexto não subir, o teste falha, avisando que há um problema de configuração.

## Explicação linha por linha (sem imports)

Linha 7: `@SpringBootTest` — anotação do Spring Boot que carrega o contexto completo da aplicação para teste. É um teste de integração (não unitário isolado).

Linha 8: `@ActiveProfiles("test")` — ativa o perfil de teste ("test"), que pode usar configurações diferentes das de produção.

Linha 9: `class BebidasApplicationTests {` — declara a classe de teste.

Linhas 11-13:
- `@Test void contextLoads() { }` — o método de teste. Por enquanto está vazio. A anotação `@Test` diz ao JUnit que este é um método de teste. O nome `contextLoads` sugere que o objetivo é verificar se o contexto carrega. Se a aplicação subir sem erros, o teste passa.

---

# Índice das explicações

Abaixo está a lista de todos os arquivos explicados na pasta `docs/explicacao/`, agrupados por camada:

## Controllers (recebem requisições HTTP)
1. `AlertaController.md` — `GET /api/alertas/estoque`
2. `AuthController.md` — `POST /api/auth/login` (público)
3. `FornecedorController.md` — CRUD de fornecedores
4. `InsumoController.md` — CRUD de insumos
5. `MovimentacaoController.md` — `POST`, `GET` (lista), `GET` por ID de movimentações
6. `SetorController.md` — CRUD de setores
7. `UsuarioController.md` — CRUD de usuários + `GET /api/usuarios/me` (cadastro é público)

## DTOs (transportam dados entre servidor e cliente)
8. `AlertaDTO.md`
9. `FornecedorDTO.md`
10. `FornecedorRequest.md`
11. `InsumoDTO.md`
12. `InsumoRequest.md`
13. `LoginRequest.md`
14. `LoginResponse.md`
15. `MensagemErroDTO.md`
16. `MovimentacaoDTO.md`
17. `MovimentacaoRequest.md`
18. `SetorDTO.md`
19. `SetorRequest.md`
20. `UsuarioDTO.md`
21. `UsuarioRequest.md`
22. `UsuarioUpdateRequest.md`

## Entidades (mapeiam tabelas do banco)
23. `Fornecedor.md`
24. `Insumo.md`
25. `Movimentacao.md`
26. `Setor.md`
27. `Usuario.md`

## Repositories (acesso ao banco de dados)
28. `FornecedorRepository.md`
29. `InsumoRepository.md`
30. `MovimentacaoRepository.md`
31. `SetorRepository.md`
32. `UsuarioRepository.md`

## Segurança (JWT e Spring Security)
33. `JwtAuthFilter.md`
34. `JwtUtil.md`
35. `RestAuthenticationEntryPoint.md`
36. `SecurityConfig.md`
37. `UserDetailsImpl.md`
38. `UserDetailsServiceImpl.md`

## Services (regras de negócio)
39. `AlertaService.md`
40. `FornecedorService.md`
41. `InsumoService.md`
42. `MovimentacaoService.md`
43. `SetorService.md`
44. `UsuarioService.md`

## Exceções (erros da aplicação)
45. `AlreadyExistsException.md`
46. `BusinessException.md`
47. `EntidadeInativaException.md`
48. `EstoqueInsuficienteException.md`
49. `GlobalExceptionHandler.md`
50. `NotFoundIdException.md`
51. `ValidationException.md`

## Utilitário
52. `FiltroAtivo.md`

## Classe principal e configurações
50. `BebidasApplication.md`
51. `application.properties.md`
52. `pom.xml.md`
53. `BebidasApplicationTests.md`

## Como usar estas explicações na apresentação

Cada arquivo `.md` foi escrito para ser lido por alguém que **não sabe programar**. Você pode:

1. Ler o "Resumo para quem não sabe nada de código" para explicar em palavras simples o que a classe faz.
2. Usar a "Explicação linha por linha" para detalhar o que cada trecho do código executa.
3. Consultar a seção "Relação com o contrato da API" (quando presente) para conectar o código ao documento técnico dos 26 endpoints.
4. Mostrar as regras de negócio (RN-01 a RN-16) refletidas no código, ajudando a banca a entender como cada regra foi implementada.
