# Explicação da classe `SetorService`

**Caminho:** `src/main/java/com/senai/bebidas/service/SetorService.java`  
**Pacote:** `com.senai.bebidas.service`  
**Tipo:** Service (regras de negócio) — gerencia cadastro, consulta, atualização e exclusão/inativação de setores  
**Camada:** Service

## Resumo para quem não sabe nada de código

Este serviço contém as regras de negócio dos setores (departamentos/áreas da empresa). Ele:

1. **Cadastra** um setor, verificando se o nome já não está em uso por um setor ativo (impedir duplicidade entre ativos).
2. **Busca por ID** um setor (inclui inativos).
3. **Lista** setores, aceitando filtro por situação ativa (`?ativo=true|false|todos`), ordenados por ID.
4. **Atualiza** um setor, verificando se o novo nome não conflita com outro setor ativo e exigindo o campo `ativo` (permite reativação).
5. **Exclui ou inativa**: se o setor tiver movimentações vinculadas (saídas), inativa logicamente; se não tiver, exclui definitivamente (preserva o histórico de movimentações).
6. Converte entidades `Setor` em DTOs `SetorDTO`.

---

## Explicação linha por linha (sem imports)

**Linha 18:** `@Service`  
Marca a classe como serviço gerenciado pelo Spring.

**Linha 21-22:**  
`private final SetorRepository setorRepository;`  
`private final MovimentacaoRepository movimentacaoRepository;`  
Precisa do repositório de movimentações para verificar vínculos antes de excluir.

**Linha 24-27:** Construtor escrito manualmente (sem Lombok), que injeta os dois repositórios.

**Linha 29-37:** `cadastrar`  
- **Linha 31-33:** `if (setorRepository.existsByNomeAndAtivoTrue(request.getNome()))` — Se já existe um setor ATIVO com este nome, lança `AlreadyExistsException("Nome já cadastrado para um setor ativo")` (409).
- **Linha 34-36:** Cria um novo `Setor` pelo construtor da entidade `new Setor(nome, descricao)`. O construtor deixa `ativo = true` (padrão da entidade). Salva e converte para DTO.

**Linha 39-44:** `buscarPorId`  
Busca o setor pelo ID (404 se não existir). Converte para DTO e devolve. Inativos também são retornados por ID.

**Linha 46-59:** `listar`  
- **Linha 48:** `Boolean filtro = FiltroAtivo.interpretar(ativo);` — Interpreta o parâmetro `?ativo` (valor inválido gera 400).
- **Linha 50-56:** Se `filtro` for null, busca todos; se true, ativos; se false, inativos.
- **Linha 57:** `setores.sort(Comparator.comparing(Setor::getId));` — Ordena por ID crescente (contrato: outros cadastros por ID crescente).
- **Linha 58:** Converte para DTOs e devolve.

**Linha 61-77:** `atualizar`  
- **Linha 63-64:** Busca o setor pelo ID (404 se não existir).
- **Linha 65-67:** Se `ativo` for null, lança `ValidationException("O campo ativo é obrigatório")` (400).
- **Linha 68-71:** Se `request.getAtivo()` for true e já existe outro setor ATIVO com esse nome, lança `AlreadyExistsException("Nome já cadastrado para um setor ativo")` (409).
- **Linha 72-76:** Atualiza nome, descrição e ativo; salva; converte para DTO; devolve. Permite reativação.

**Linha 79-89:** `excluirOuInativar`  
- **Linha 81-82:** Busca o setor pelo ID (404 se não existir).
- **Linha 83:** `if (movimentacaoRepository.existsBySetorId(id))` — Verifica se existem movimentações vinculadas a este setor.
- **Linha 84-85:** Se há vínculos, inativa logicamente (`setAtivo(false)` e salva). Preserva o histórico de saídas.
- **Linha 86-88:** Se não há vínculos, exclui definitivamente.
- Responde 204 sem corpo (tratado no controller).

**Linha 91-93:** `private SetorDTO toDTO(Setor s) {`  
Converte entidade `Setor` em `SetorDTO` (ID, nome, descrição, ativo).

**Linha 94:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoints:** 5 do grupo Setores (POST, GET lista, GET por ID, PUT, DELETE).
- **RN-06:** SAIDA de insumo exige setor ativo (o serviço valida isso ao buscar o setor por ID no `MovimentacaoService`).
- **RN-09:** Setores inativos continuam consultáveis por ID; listagens mostram ativos por padrão, aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** Pode ser reativado pelo PUT (campo `ativo` obrigatório).
- **DELETE:** Exclusão definitiva quando não houver vínculos (movimentações); caso contrário, inativação lógica. Responder 204 sem corpo.
- **Erros:** 400 (`ValidationException` — ativo obrigatório), 404 (`NotFoundIdException` — não encontrado), 409 (`AlreadyExistsException` — nome duplicado entre ativos).
