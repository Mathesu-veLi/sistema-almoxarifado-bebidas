# Explicação da classe `FornecedorService`

**Caminho:** `src/main/java/com/senai/bebidas/service/FornecedorService.java`  
**Pacote:** `com.senai.bebidas.service`  
**Tipo:** Service (regras de negócio) — gerencia cadastro, consulta, atualização e exclusão/inativação de fornecedores  
**Camada:** Service

## Resumo para quem não sabe nada de código

Este serviço contém as regras de negócio dos fornecedores. Ele:

1. **Cadastra** um fornecedor, verificando se o CNPJ já não está em uso (impedir duplicidade).
2. **Busca por ID** um fornecedor (inclui inativos).
3. **Lista** fornecedores, aceitando filtro por situação ativa (`?ativo=true|false|todos`), ordenados por ID.
4. **Atualiza** um fornecedor, verificando se o novo CNPJ não conflita com outro já cadastrado e exigindo o campo `ativo` (permite reativação).
5. **Exclui ou inativa**: se o fornecedor tiver insumos vinculados, inativa logicamente (`ativo = false`); se não tiver, exclui definitivamente do banco.
6. Converte entidades `Fornecedor` em DTOs `FornecedorDTO` para devolver ao cliente.

---

## Explicação linha por linha (sem imports)

**Linha 18:** `@Service`  
Marca a classe como serviço gerenciado pelo Spring.

**Linha 21-22:**  
`private final FornecedorRepository fornecedorRepository;`  
`private final InsumoRepository insumoRepository;`  
Acessos ao banco de fornecedores e insumos (precisa do repositório de insumo para verificar vínculos antes de excluir).

**Linha 24-27:** Construtor escrito manualmente (sem Lombok), que injeta os dois repositórios.

**Linha 29-43:** `cadastrar`  
- **Linha 29:** `@Transactional` — toda a operação roda em uma transação.
- **Linha 31-33:** `if (fornecedorRepository.existsByCnpj(request.getCnpj()))` — Se já existe fornecedor com este CNPJ, lança `AlreadyExistsException("CNPJ já cadastrado")` (erro 409).
- **Linha 35-39:** Cria um novo `Fornecedor` pelo construtor da entidade `new Fornecedor(nome, cnpj, telefone)`. O construtor deixa `ativo = true` (padrão da entidade).
- **Linha 40-42:** Salva no banco e converte para DTO.

**Linha 45-51:** `buscarPorId`  
Busca o fornecedor pelo ID. Se não encontrar, lança `NotFoundIdException("Fornecedor não encontrado")` (erro 404). Converte para DTO e devolve. Inativos também são retornados por ID.

**Linha 53-68:** `listar`  
- **Linha 55:** `Boolean filtro = FiltroAtivo.interpretar(ativo);` — Interpreta o parâmetro `?ativo` (ausente = apenas ativos; `todos` = `null`/sem filtro; true = apenas ativos; false = apenas inativos; valor inválido gera 400).
- **Linha 58-64:** Se filtro for null, busca todos; se true, busca ativos; se false, busca inativos.
- **Linha 65:** `fornecedores.sort(Comparator.comparing(Fornecedor::getId));` — Ordena por ID crescente (contrato: outros cadastros por ID crescente).
- **Linha 67:** Converte a lista para DTOs e devolve.

**Linha 70-88:** `atualizar`  
- **Linha 72-73:** Busca o fornecedor pelo ID (404 se não existir).
- **Linha 74-76:** Se o CNPJ mudou e já existe outro fornecedor com esse CNPJ, lança `AlreadyExistsException("CNPJ já cadastrado")` (409).
- **Linha 77-79:** Se `ativo` for null, lança `ValidationException("O campo ativo é obrigatório")` (400).
- **Linha 81-87:** Atualiza nome, CNPJ, telefone e ativo; salva; converte para DTO; devolve. Se `request.getAtivo()` for true, reativa o fornecedor.

**Linha 90-103:** `excluirOuInativar`  
- **Linha 92-93:** Busca o fornecedor pelo ID (404 se não existir).
- **Linha 95:** `boolean temVinculos = insumoRepository.existsByFornecedorId(id);` — Verifica se existem insumos vinculados a este fornecedor.
- **Linha 97-99:** Se há vínculos, inativa logicamente (`setAtivo(false)` e salva). Não exclui, para preservar o histórico dos insumos.
- **Linha 100-102:** Se não há vínculos, exclui definitivamente (`delete`).
- Sempre responde 204 sem corpo (tratado no controller).

**Linha 105-107:** `private FornecedorDTO toDTO(Fornecedor f) {`  
Método privado que converte uma entidade `Fornecedor` em um `FornecedorDTO` (ID, nome, CNPJ, telefone, ativo).

**Linha 108:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoints:** 5 do grupo Fornecedores (POST, GET lista, GET por ID, PUT, DELETE).
- **RN-09:** Fornecedores inativos continuam consultáveis por ID; listagens mostram ativos por padrão, aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** Pode ser reativado pelo PUT (campo `ativo` obrigatório).
- **RN-11:** Vínculo com insumos respeitado (o serviço verifica se o fornecedor está ativo antes de atribuir a um insumo — verificado em `InsumoService`).
- **DELETE:** Exclusão definitiva quando não houver vínculos; caso contrário, inativação lógica. Responder 204 sem corpo.
- **Erros:** 400 (ativo obrigatório), 404 (`NotFoundIdException` — não encontrado), 409 (`AlreadyExistsException` — CNPJ duplicado).
