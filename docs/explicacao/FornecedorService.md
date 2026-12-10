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

**Linha 21-22:** `@Service` e construtor escrito manualmente (sem Lombok).
Marca como serviço e injeta `FornecedorRepository` e `InsumoRepository`.

**Linha 25-26:**  
`private final FornecedorRepository fornecedorRepository;`  
`private final InsumoRepository insumoRepository;`  
Acessos ao banco de fornecedores e insumos (precisa do repositório de insumo para verificar vínculos antes de excluir).

**Linha 28-42:** `@Transactional public FornecedorDTO cadastrar(FornecedorRequest request) {`  
- **Linha 30-32:** `if (fornecedorRepository.existsByCnpj(request.getCnpj()))` — Se já existe fornecedor com este CNPJ, lança `AlreadyExistsException("CNPJ já cadastrado")` (erro 409).
- **Linha 34-38:** Cria um novo `Fornecedor` pelo construtor da entidade `new Fornecedor(nome, cnpj, telefone)`. O construtor deixa `ativo = true` (padrão da entidade).
- **Linha 39-41:** Salva no banco e converte para DTO.

**Linha 44-50:** `@Transactional(readOnly = true) public FornecedorDTO buscarPorId(Long id) {`  
Busca o fornecedor pelo ID. Se não encontrar, lança `NotFoundIdException("Fornecedor não encontrado")` (erro 404). Converte para DTO e devolve. Inativos também são retornados por ID.

**Linha 52-67:** `@Transactional(readOnly = true) public List<FornecedorDTO> listar(String ativo) {`  
- **Linha 54:** `Boolean filtro = FiltroAtivo.interpretar(ativo);` — Interpreta o parâmetro `?ativo` (null = todos, true = apenas ativos, false = apenas inativos).
- **Linha 56-63:** Se filtro for null, busca todos; se true, busca ativos; se false, busca inativos.
- **Linha 64:** `fornecedores.sort(Comparator.comparing(Fornecedor::getId));` — Ordena por ID crescente (contrato: outros cadastros por ID crescente).
- **Linha 66:** Converte a lista para DTOs e devolve.

**Linha 69-87:** `@Transactional public FornecedorDTO atualizar(Long id, FornecedorRequest request) {`  
- Busca o fornecedor pelo ID (404 se não existir).
- **Linha 73-75:** Se o CNPJ mudou e já existe outro fornecedor com esse CNPJ, lança `AlreadyExistsException("CNPJ já cadastrado")` (409).
- **Linha 76-78:** Se `ativo` for null, lança `ValidationException("O campo ativo é obrigatório")` (400).
- **Linha 80-86:** Atualiza nome, CNPJ, telefone e ativo; salva; converte para DTO; devolve. Permite reativação (definindo `ativo = true`).

**Linha 89-102:** `@Transactional public void excluirOuInativar(Long id) {`  
- Busca o fornecedor pelo ID (404 se não existir).
- **Linha 94:** `boolean temVinculos = insumoRepository.existsByFornecedorId(id);` — Verifica se existem insumos vinculados a este fornecedor.
- **Linha 96-98:** Se há vínculos, inativa logicamente (`setAtivo(false)` e salva). Não exclui, para preservar o histórico dos insumos.
- **Linha 99-101:** Se não há vínculos, exclui definitivamente (`delete`).
- Sempre responde 204 sem corpo (tratado no controller).

**Linha 104-106:** `private FornecedorDTO toDTO(Fornecedor f) {`  
Método privado que converte uma entidade `Fornecedor` em um `FornecedorDTO` (ID, nome, CNPJ, telefone, ativo).

**Linha 107:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoints:** 5 do grupo Fornecedores (POST, GET lista, GET por ID, PUT, DELETE).
- **RN-09:** Fornecedores inativos continuam consultáveis por ID; listagens mostram ativos por padrão, aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** Pode ser reativado pelo PUT (campo `ativo` obrigatório).
- **RN-11:** Vínculo com insumos respeitado (o serviço verifica se o fornecedor está ativo antes de atribuir a um insumo — verificado em `InsumoService`).
- **DELETE:** Exclusão definitiva quando não houver vínculos; caso contrário, inativação lógica. Responder 204 sem corpo.
- **Erros:** 400 (ativo obrigatório), 404 (`NotFoundIdException` — não encontrado), 409 (`AlreadyExistsException` — CNPJ duplicado).
