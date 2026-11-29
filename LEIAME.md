# Mini Mercadinho (Mercado Zoshia)

Sistema de mercadinho em Java, rodando no terminal, feito para a disciplina de
Programação Orientada a Objetos. Os dados ficam em listas (ArrayList) e são
perdidos ao fechar o programa.

**Grupo:** Camila Barros, Eduardo Leite, Enzo de Oliveira, Eryka Marçal, Gabriel Ramon

## Como rodar

1. Abrir a pasta `mini-zoshia` no IntelliJ (projeto Maven, Java 17).
2. Executar a classe `Main` (em `src/main/java`).
3. Navegar pelo menu digitando o número das opções.

## Módulos

Produtos, Estoque, Fornecedores, Funcionários, Vendas (Caixa) e Financeiro.

## Pilares de POO

- **Encapsulamento:** atributos privados com getters/setters que validam dados
  (`Produto`, `Funcionario`) e listas privadas nos serviços (`ProdutoService`,
  `FinanceiroService`, cujo `historico()` devolve uma cópia).
- **Abstração:** classes abstratas `Pessoa` e `Movimentacao` e a interface
  `FormaPagamento`.
- **Herança:** `Funcionario` e `Fornecedor` herdam de `Pessoa`; `Receita` e
  `Despesa` herdam de `Movimentacao`.
- **Polimorfismo:** `VendaService` usa `FormaPagamento` sem saber se é
  `PagamentoDinheiro`, `PagamentoPix` ou `PagamentoCartao`; `FinanceiroService.saldo()`
  soma `getValorComSinal()` sem saber se é `Receita` ou `Despesa`.

## Tratamento de erros

Exceções próprias (`ValidacaoException`, `EstoqueInsuficienteException`,
`ItemNaoEncontradoException`), tratadas com try/catch nos menus.

## Roteiro de demonstração

1. **Cadastros (Eduardo):** cadastrar produto, fornecedor e funcionário; editar;
   inativar; tentar código duplicado (deve recusar).
2. **Estoque (Camila):** registrar entrada; baixa manual com motivo; tentar
   baixar mais que o estoque (deve bloquear); listar estoque baixo e zerado.
3. **Vendas (Gabriel):** venda com dois produtos conferindo total, pagamento e
   troco; tentar vender mais que o estoque (deve bloquear); pagamento recusado
   sem alterar o estoque.
4. **Financeiro (Enzo):** registrar uma despesa; ver o resumo; conferir que a
   receita da venda aparece no histórico e que o saldo está certo.
5. **Validar entradas erradas (Eryka):** letras no lugar de números, códigos
   inexistentes, valores negativos e opções inválidas em qualquer menu.