package mercadoZoshia.menu;

import java.util.List;

import mercadoZoshia.exceptions.EstoqueInsuficienteException;
import mercadoZoshia.exceptions.ItemNaoEncontradoException;
import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.model.Funcionario;
import mercadoZoshia.model.ItemVenda;
import mercadoZoshia.model.Produto;
import mercadoZoshia.model.Venda;
import mercadoZoshia.model.pagamento.FormaPagamento;
import mercadoZoshia.model.pagamento.PagamentoCartao;
import mercadoZoshia.model.pagamento.PagamentoDinheiro;
import mercadoZoshia.model.pagamento.PagamentoPix;
import mercadoZoshia.service.FinanceiroService;
import mercadoZoshia.service.FuncionarioService;
import mercadoZoshia.service.ProdutoService;
import mercadoZoshia.service.VendaService;
import mercadoZoshia.util.Entrada;

public class MenuVendas {

    private final VendaService vendaService;
    private final ProdutoService produtoService;
    private final FuncionarioService funcionarioService;
    private final FinanceiroService financeiroService;

    public MenuVendas(VendaService vendaService, ProdutoService produtoService, FuncionarioService funcionarioService, FinanceiroService financeiroService) {
        this.vendaService = vendaService;
        this.produtoService = produtoService;
        this.funcionarioService = funcionarioService;
        this.financeiroService = financeiroService;
    }

    public void executar() {

        int opcao;

        do {
            System.out.println("\n=== CAIXA / VENDAS ===");
            System.out.println("1 - Nova venda");
            System.out.println("2 - Listar vendas realizadas");
            System.out.println("0 - Voltar");

            opcao = Entrada.lerInt("Escolha uma opção: ");

            switch (opcao) {
                case 1 -> novaVenda();
                case 2 -> listarVendas();
                case 0 -> System.out.println("Voltando ao menu principal...");
                default -> System.out.println("Opção inválida. Tente novamente.");
            }

        } while (opcao != 0);
    }

    private void novaVenda() {
        Funcionario funcionario;
        try {
            int idFuncionario = Entrada.lerInt("ID do funcionário no caixa: ");
            funcionario = funcionarioService.buscarPorId(idFuncionario);
            if (!funcionario.isAtivo()) {
                System.out.println("Esse funcionário está inativo e não pode vender.");
                return;
            }
        } catch (ItemNaoEncontradoException e) {
            System.out.println(e.getMessage());
            return;
        }

        Venda venda = new Venda(vendaService.listarVendas().size() + 1, funcionario);
        System.out.println("Venda #" + venda.getId() + " iniciada por " + funcionario.getNome() + ".");

        int opcao;

        do {
            System.out.println("\n--- VENDA #" + venda.getId() + " ---");
            System.out.println("1 - Adicionar item");
            System.out.println("2 - Remover item");
            System.out.println("3 - Ver itens e total");
            System.out.println("4 - Finalizar e pagar");
            System.out.println("0 - Cancelar venda");

            opcao = Entrada.lerInt("Escolha uma opção: ");

            switch (opcao) {
                case 1 -> adicionarItem(venda);
                case 2 -> removerItem(venda);
                case 3 -> mostrarItens(venda);
                case 4 -> {
                    if (finalizar(venda)) {
                        return;
                    }
                }
                case 0 -> System.out.println("Venda cancelada. Nada foi alterado no estoque.");
                default -> System.out.println("Opção inválida. Tente novamente.");
            }

        } while (opcao != 0);
    }

    private void adicionarItem(Venda venda) {
        try {
            String codigo = Entrada.lerTexto("Código do produto: ");
            Produto produto = produtoService.buscarPorCodigo(codigo);
            int quantidade = Entrada.lerInt("Quantidade: ");

            venda.adicionarItem(produto, quantidade);

            System.out.println("Item adicionado: " + produto.getNome());
        } catch (ItemNaoEncontradoException | ValidacaoException | EstoqueInsuficienteException e) {
            System.out.println("Não foi possível adicionar: " + e.getMessage());
        }
    }

    private void removerItem(Venda venda) {
        try {
            String codigo = Entrada.lerTexto("Código do produto a remover: ");
            venda.removerItem(codigo);
            System.out.println("Item removido.");
        } catch (ItemNaoEncontradoException e) {
            System.out.println(e.getMessage());
        }
    }

    private void mostrarItens(Venda venda) {
        List<ItemVenda> itens = venda.getItens();

        if (itens.isEmpty()) {
            System.out.println("Nenhum item na venda ainda.");
            return;
        }

        for (ItemVenda item : itens) {
            System.out.printf("%s x%d = R$ %.2f%n",
                    item.getProduto().getNome(), item.getQuantidade(), item.getSubtotal());
        }
        System.out.printf("TOTAL: R$ %.2f%n", venda.calcularTotal());
    }

    private boolean finalizar(Venda venda) {
        if (venda.getItens().isEmpty()) {
            System.out.println("Adicione pelo menos um item antes de finalizar.");
            return false;
        }

        mostrarItens(venda);

        System.out.println("\nForma de pagamento:");
        System.out.println("1 - Dinheiro");
        System.out.println("2 - Pix");
        System.out.println("3 - Cartão");

        int escolha = Entrada.lerInt("Escolha: ");
        FormaPagamento forma;
        switch (escolha) {
            case 1 -> forma = new PagamentoDinheiro();
            case 2 -> forma = new PagamentoPix();
            case 3 -> forma = new PagamentoCartao();
            default -> {
                System.out.println("Forma de pagamento inválida.");
                return false;
            }
        }

        double valorRecebido = Entrada.lerDouble("Valor recebido: ");

        try {
            double total = venda.calcularTotal();
            double troco = vendaService.finalizarVenda(venda, forma, valorRecebido);


            financeiroService.registrarReceita("Venda #" + venda.getId() + " (" + forma.getNome() + ")", total);

            System.out.println("\nVenda finalizada com sucesso!");
            System.out.printf("Total: R$ %.2f | Troco: R$ %.2f%n", total, troco);
            return true;
        } catch (ValidacaoException | EstoqueInsuficienteException e) {
            System.out.println("Não foi possível finalizar: " + e.getMessage());
            return false;
        }
    }

    private void listarVendas() {
        List<Venda> vendas = vendaService.listarVendas();

        if (vendas.isEmpty()) {
            System.out.println("Nenhuma venda realizada ainda.");
            return;
        }

        System.out.println("\n--- VENDAS REALIZADAS ---");
        for (Venda v : vendas) {
            System.out.printf("Venda #%d | %d item(ns) | Total: R$ %.2f | Caixa: %s%n",
                    v.getId(), v.getItens().size(), v.calcularTotal(), v.getFuncionario().getNome());
        }
    }
}
