# Diagrama de sequência (UML) — Lucidchart / PNG

## Acessar o diagrama

[Clique aqui para abrir o diagrama no Lucidchart](https://lucid.app/lucidchart/93563dc6-8022-42eb-8b4a-30954e4c4e7d/edit)

Versão em imagem dentro do repositório: [`diagrama-sequencia.png`](diagrama-sequencia.png).

O diagrama representa o fluxo do `POST /api/movimentacoes` com `tipo: SAIDA`, do recebimento do JWT até o retorno `201 Created`, incluindo o cenário de erro `409` quando a quantidade solicitada é maior que o saldo disponível.

Objetos representados: `Postman`, `JwtAuthFilter`, `MovimentacaoController`, `MovimentacaoService`, `MovimentacaoRepository` e `BancoH2`.
