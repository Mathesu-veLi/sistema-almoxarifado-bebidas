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

**Linha 19-20:** `@Service`, `@RequiredArgsConstructor`  
Marca como serviço e injeta `FornecedorRepository` e `InsumoRepository`.

**Linha 23-24:**  
`private final FornecedorRepository fornecedorRepository;`  
`private final InsumoRepository insumoRepository;`  
Acessos ao banco de fornecedores e insumos (precisa do repositório de insumo para verificar vínculos antes de excluir).

**Linha 26-38:** `@Transactional public FornecedorDTO cadastrar(FornecedorRequest request) {`  
- **Linha 28-30:** `if (fornecedorRepository.existsByCnpj(request.getCnpj()))` — Se já existe fornecedor com este CNPJ, lança `BusinessException("CNPJ já cadastrado")` (erro 409).
- **Linha 31-36:** Cria um novo `Fornecedor`, preenche nome, CNPJ, telefone, define `ativo = true`, salva no banco e converte para DTO.
- **Linha 37:** `return toDTO(fornecedor);` — Devolve o DTO.

**Linha 40-45:** `@Transactional(readOnly = true) public FornecedorDTO buscarPorId(Long id) {`  
Busca o fornecedor pelo ID. Se não encontrar, lança `EntityNotFoundException("Fornecedor não encontrado")` (erro 404). Converte para DTO e devolve. Inativos também são retornados por ID.

**Linha 47-60:** `@Transactional(readOnly = true) public List<FornecedorDTO> listar(String ativo) {`  
- **Linha 49:** `Boolean filtro = FiltroAtivo.interpretar(ativo);` — Interpreta o parâmetro `?ativo` (null = todos, true = apenas ativos, false = apenas inativos).
- **Linha 51-57:** Se filtro for null, busca todos; se true, busca ativos; se false, busca inativos.
- **Linha 58:** `fornecedores.sort(Comparator.comparing(Fornecedor::getId));` — Ordena por ID crescente (contrato: outros cadastros por ID crescente).
- **Linha 59:** Converte a lista para DTOs e devolve.

**Linha 62-78:** `@Transactional public FornecedorDTO atualizar(Long id, FornecedorRequest request) {`  
- Busca o fornecedor pelo ID (404 se não existir).
- **Linha 66-68:** Se o CNPJ mudou e já existe outro fornecedor com esse CNPJ, lança `BusinessException("CNPJ já cadastrado")` (409).
- **Linha 69-71:** Se `ativo` for null, lança `ValidationException("O campo ativo é obrigatório")` (400).
- **Linha 72-77:** Atualiza nome, CNPJ, telefone e ativo; salva; converte para DTO; devolve. Permite reativação (definindo `ativo = true`).

**Linha 80-93:** `@Transactional public void excluirOuInativar(Long id) {`  
- Busca o fornecedor pelo ID (404 se não existir).
- **Linha 85:** `boolean temVinculos = insumoRepository.existsByFornecedorId(id);` — Verifica se existem insumos vinculados a este fornecedor.
- **Linha 87-89:** Se há vínculos, inativa logicamente (`setAtivo(false)` e salva). Não exclui, para preservar o histórico dos insumos.
- **Linha 90-92:** Se não há vínculos, exclui definitivamente (`delete`).
- Sempre responde 204 sem corpo (tratado no controller).

**Linha 95-97:** `private FornecedorDTO toDTO(Fornecedor f) {`  
Método privado que converte uma entidade `Fornecedor` em um `FornecedorDTO` (ID, nome, CNPJ, telefone, ativo).

**Linha 98:** `}`  
Fecha a classe.

---

## Relação com o contrato da API e regras de negócio

- **Endpoints:** 5 do grupo Fornecedores (POST, GET lista, GET por ID, PUT, DELETE).
- **RN-09:** Fornecedores inativos continuam consultáveis por ID; listagens mostram ativos por padrão, aceitam `?ativo=todos` ou `?ativo=false`.
- **RN-10:** Pode ser reativado pelo PUT (campo `ativo` obrigatório).
- **RN-11:** Vínculo com insumos respeitado (o serviço verifica se o fornecedor está ativo antes de atribuir a um insumo — verificado em `InsumoService`).
- **DELETE:** Exclusão definitiva quando não houver vínculos; caso contrário, inativação lógica. Responder 204 sem corpo.
- **Erros:** 400 (ativo obrigatório), 404 (não encontrado), 409 (CNPJ duplicado).
