# Explicação da classe `JwtAuthFilter`

**Caminho:** `src/main/java/com/senai/bebidas/security/JwtAuthFilter.java`  
**Pacote:** `com.senai.bebidas.security`  
**Tipo:** Filtro de segurança (Servlet Filter) — intercepta requisições HTTP para validar tokens JWT  
**Camada:** Segurança

## Resumo para quem não sabe nada de código

Este é um "filtro" que fica entre o cliente e os controladores da API. Toda requisição que chega passa por aqui. Se a requisição tiver um cabeçalho `Authorization: Bearer <token>`, o filtro tenta validar o token JWT. Se o token for válido e o usuário existir e estiver ativo, o filtro define o usuário como "autenticado" no contexto de segurança do Spring, permitindo que a requisição prossiga. Se o token for inválido, expirado, ou o usuário estiver inativo, o filtro responde diretamente com erro 401 e uma mensagem padronizada, sem nem deixar a requisição chegar ao controlador. Se não houver cabeçalho de autorização, a requisição segue normalmente (para endpoints públicos, o Spring Security libera; para endpoints protegidos, outro mecanismo devolve 401).

---

## Explicação linha por linha (sem imports)

**Linha 27:** `@Component`  
Marca a classe como um componente gerenciado pelo Spring.

**Linha 28:** `public class JwtAuthFilter extends OncePerRequestFilter {`  
Estende `OncePerRequestFilter`, um filtro do Spring que garante que a lógica seja executada uma vez por requisição (evita duplicação).

**Linha 30-31:**  
`private final JwtUtil jwtUtil;` — Utilitário que gera e valida tokens JWT.  
`private final UsuarioRepository usuarioRepository;` — Acesso ao banco para buscar o usuário pelo login.

**Linha 33-36:** Construtor escrito manualmente (sem Lombok), que injeta as duas dependências.

**Linha 38-77:** `protected void doFilterInternal(...) {`  
Método principal do filtro. Recebe a requisição HTTP, a resposta e a cadeia de filtros. É chamado para cada requisição.

**Linha 44:** `String header = request.getHeader("Authorization");`  
Pega o cabeçalho `Authorization` da requisição (ex: `Authorization: Bearer abc123`).

**Linha 46:** `if (header != null && header.startsWith("Bearer ")) {`  
Se houver cabeçalho e ele começar com "Bearer ", entra na lógica de validação do token. Caso contrário, pula para o final e deixa a requisição seguir.

**Linha 47:** `String token = header.substring("Bearer ".length());`  
Remove o prefixo "Bearer " e fica só com o token.

**Linha 49:** `try {`  
Inicia bloco para capturar exceções durante a validação.

**Linha 50:** `String login = jwtUtil.extractUsername(token);`  
Extrai o login (nome de usuário) contido no token JWT.

**Linha 52:** `if (login != null && SecurityContextHolder.getContext().getAuthentication() == null) {`  
Se conseguiu extrair o login e ainda não há autenticação definida no contexto de segurança, prossegue.

**Linha 53:** `var usuario = usuarioRepository.findByLogin(login).orElse(null);`  
Busca o usuário no banco pelo login extraído do token.

**Linha 55-59:**  
`if (usuario == null || !usuario.isAtivo()) {`  
Se o usuário não existe ou está inativo, não pode acessar rotas protegidas nem com token válido. O filtro chama `escreverErro(response)` e faz `return`, encerrando a requisição com 401 antes de chegar ao controller.

**Linha 61:** `UserDetails userDetails = UserDetailsImpl.build(usuario);`  
Converte a entidade `Usuario` para o `UserDetailsImpl` do Spring Security. Esse objeto carrega o `id`, o `login`, o hash da senha e o estado ativo do usuário, permitindo que os controllers obtenham o ID autenticado pelo `@AuthenticationPrincipal` sem reprocessar o token.

**Linha 63-67:**  
`UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());`  
Cria um token de autenticação do Spring Security.  
`auth.setDetails(...)` — Adiciona detalhes da requisição (IP, etc.).  
`SecurityContextHolder.getContext().setAuthentication(auth);` — Define o usuário como autenticado no contexto de segurança, permitindo que a requisição prossiga para os controladores protegidos.

**Linha 69-73:** `catch (Exception e) {`  
Se qualquer exceção ocorrer (token inválido, expirado, assinatura errada, etc.), chama `escreverErro(response)` e retorna, sem deixar a requisição seguir.

**Linha 76:** `filterChain.doFilter(request, response);`  
Se tudo deu certo (ou não havia token), deixa a requisição continuar para o próximo filtro ou para o controlador.

**Linha 79-89:** `private void escreverErro(HttpServletResponse response)`  
Método auxiliar que define status 401, content type `application/json`, charset UTF-8, cria `MensagemErroDTO` com a mensagem "Autenticação necessária" e escreve o JSON na resposta.

**Linha 90:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **401:** Token ausente (em rotas protegidas), inválido, expirado ou usuário inativo → `"Autenticação necessária"`.
- **RN-14:** Cadastro de usuário e login são públicos; todos os demais endpoints exigem JWT. Este filtro valida o JWT nas rotas protegidas.
- **RN-15:** Todos os usuários autenticados têm as mesmas permissões (papel "USUARIO" para todos).
- **Corpo do erro:** segue `{ "status": 401, "mensagem": "Autenticação necessária", "timestamp": "..." }`.
- **Não expor stack trace:** o filtro captura exceções e devolve mensagem genérica.
