# Diagrama de classes (UML)

## Acessar o diagrama

- Versão em imagem no repositório: [`diagrama-classes.png`](diagrama-classes.png)
- Versão editável no Lucidspark: [clique aqui para abrir](https://lucid.app/lucidchart/a72cec79-8bc4-4aea-8e44-db469343e3a3/edit?viewport_loc=-669%2C-365%2C2908%2C1576%2CFJNNcSaL8Rvl&invitationId=inv_f169d6be-86dd-4b88-b17b-342f0377b75a)

## Observações

- Classes de entidade: `Usuario`, `Setor`, `Fornecedor`, `Insumo` e `Movimentacao`.
- Enums aninhados: `Insumo.UnidadeMedida` (`UN`/`KG`/`L`) e `Movimentacao.Tipo` (`ENTRADA`/`SAIDA`).
- Associações: `Fornecedor 1 → 0..* Insumo` (fornecedor principal), `Insumo 1 → 0..* Movimentacao`, `Setor 0..1 → 0..* Movimentacao` (saídas) e `Usuario 1 → 0..* Movimentacao` (registro).
- Método de domínio relevante: `Insumo.movimentarEstoque(tipo, quantidade)`.
