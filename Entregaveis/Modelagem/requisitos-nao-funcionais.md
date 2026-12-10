# Requisitos Não Funcionais

> **Nota de escopo:** os RNF abaixo são a lista original da disciplina. Cada item indica, quando aplicável, como foi tratado no projeto ou por que ficou fora do escopo do backend entregue (o contrato técnico e o enunciado definem o escopo).

- **RNF-01:** "A API REST deve suportar requisições simultâneas nas operações de cadastros, consultas e movimentação de estoque sem degradação de performance, mantendo o tempo de resposta médio inferior a 1 segundo por requisição."
  - *Tratamento:* consultas indexadas e paginação não implementada; o volume de demonstração é pequeno. O controle de concorrência da movimentação usa lock pessimista.
- **RNF-02:** "A API deve operar exclusivamente sob o protocolo HTTP/HTTPS seguindo o padrão REST, utilizando formato JSON (application/json) e codificação UTF-8 em todas as requisições e respostas."
  - *Tratamento:* implementado. Todas as rotas usam JSON e as respostas de erro são serializadas em UTF-8.
- **RNF-03:** "A API deve garantir interoperabilidade conforme os padrões do protocolo HTTP/1.1 ou acima, permitindo a integração com qualquer cliente HTTP (como Postman, Insomnia ou aplicações externas) através de requisições e respostas padronizadas em JSON."
  - *Tratamento:* implementado. O Tomcat embarcado do Spring Boot atende HTTP/1.1 e a collection Postman comprova o consumo por cliente externo.
- **RNF-04:** "O sistema deverá ter um backup automático de segurança de 30 em 30 minutos."
  - *Fora de escopo:* backup é responsabilidade da infraestrutura/operação do banco. O projeto entrega a API e o schema; não há rotina de backup no código.
- **RNF-05:** "Os tokens devem ter tempo de expiração de no máximo 60 minutos (3600 segundos), conforme o Contrato Técnico."
  - *Tratamento:* implementado. `app.jwt.expiration=3600000` ms e o login devolve `expiraEm: 3600`.
- **RNF-06:** "Os dados deverão ser criptografados em trânsito e em repouso ao acessar diretamente ao banco de dados para consultas."
  - *Tratamento parcial:* senhas são armazenadas com hash BCrypt. Criptografia em trânsito/repouso depende da infraestrutura (HTTPS e criptografia do banco) e não é configurada na execução local com H2 em memória.
- **RNF-07:** "O sistema será multi-tenant, ou seja, um único sistema para vários clientes diferentes."
  - *Fora de escopo:* o contrato define uma única instalação por empresa, sem coluna de tenant nem isolamento por cliente.
- **RNF-08:** "As senhas devem ser armazenadas de forma criptografada."
  - *Tratamento:* implementado com hash BCrypt (`PasswordEncoder`); a senha em texto puro nunca é persistida nem devolvida.
- **RNF-09:** "O acesso às funcionalidades gerenciais deve ser protegido por autenticação via Token (JWT), bloqueando acessos sem credenciais válidas."
  - *Tratamento:* implementado. Somente `POST /api/usuarios` e `POST /api/auth/login` são públicos; as demais rotas exigem JWT válido. Não há RBAC: a RN-15 define que todos os usuários autenticados têm as mesmas permissões.
- **RNF-10:** "O sistema deve ter rastreabilidade; toda movimentação do usuário deverá ser registrada pelos logs (usuário, data e hora)."
  - *Tratamento:* implementado no histórico de movimentações (usuário do JWT, data operacional e `dataRegistro`). Logs de aplicação existem apenas para erros.
- **RNF-11:** "O sistema deverá gerenciar transações de banco de dados."
  - *Tratamento:* implementado com `@Transactional` na movimentação, garantindo saldo e histórico na mesma transação (RN-04).
- **RNF-12:** "O back-end deve oferecer uma rota de monitoramento contínuo (/health) verificando a conexão com o banco de dados e ainda possuir política de reinicialização automática em caso de falha inesperada do processo."
  - *Fora de escopo:* o contrato define exatamente 26 operações e não inclui `/health`. O Spring Boot Actuator não foi adicionado.
- **RNF-13:** "O ambiente da aplicação deve ser containerizado (Docker) ou gerenciado por monitor de processos (PM2), garantindo reinicialização automática em menos de 30 segundos após falhas."
  - *Fora de escopo:* a entrega é a API executada localmente. Não há Dockerfile nem PM2 no repositório.
- **RNF-14:** "O sistema deve estar em conformidade com a LGPD, permitindo a anonimização de dados pessoais mediante solicitação."
  - *Fora de escopo:* não há rotina de anonimização. O sistema guarda apenas nome e login do usuário, sem dados sensíveis além da senha com hash.
- **RNF-15:** "O sistema deve possuir monitoramento ativo de erros e alertas automáticos em caso de falhas críticas ou lentidão acima do esperado."
  - *Fora de escopo:* não há integração com ferramenta de APM/alertas. O `GlobalExceptionHandler` registra erros no log da aplicação.
