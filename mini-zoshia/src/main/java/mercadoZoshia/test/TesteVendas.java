package mercadoZoshia.test;

import java.util.ArrayList;
import java.util.List;

import mercadoZoshia.exceptions.EstoqueInsuficienteException;
import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.model.Funcionario;
import mercadoZoshia.model.Produto;
import mercadoZoshia.model.Venda;
import mercadoZoshia.model.pagamento.FormaPagamento;
import mercadoZoshia.model.pagamento.PagamentoCartao;
import mercadoZoshia.model.pagamento.PagamentoDinheiro;
import mercadoZoshia.model.pagamento.PagamentoPix;
import mercadoZoshia.service.EstoqueService;
import mercadoZoshia.service.ProdutoService;
import mercadoZoshia.service.VendaService;

public class TesteVendas {

    public static void main(String[] args) throws Exception {
        ProdutoService produtoService = new ProdutoService();
        EstoqueService estoqueService = new EstoqueService(produtoService);
        VendaService vendaService = new VendaService(estoqueService);

        Produto arroz = new Produto("P1", "Arroz", "Grãos", 3.00, 5.50, 10);
        Produto feijao = new Produto("P2", "Feijão", "Grãos", 2.00, 4.00, 5);
        produtoService.adicionar(arroz);
        produtoService.adicionar(feijao);
        Funcionario caixa = new Funcionario(1, "Ana", "11999990000", "ana@mercado.com", "Caixa");

        System.out.println("--- Teste 1: venda com dois produtos em dinheiro ---");
        Venda v1 = new Venda(1, caixa);
        v1.adicionarItem(arroz, 2);    // 2 x 5.50 = 11.00
        v1.adicionarItem(feijao, 3);   // 3 x 4.00 = 12.00
        System.out.println("Total (esperado 23.00): " + v1.calcularTotal());
        double troco = vendaService.finalizarVenda(v1, new PagamentoDinheiro(), 30.00);
        System.out.println("Troco (esperado 7.00): " + troco);
        System.out.println(v1.calcularTotal() == 23.00 && troco == 7.00 ? "OK" : "ERRO: total ou troco incorreto!");

        System.out.println("\n--- Teste 2: estoque foi reduzido (esperado arroz 8, feijão 2) ---");
        System.out.println("Arroz: " + arroz.getQuantidade() + " | Feijão: " + feijao.getQuantidade());
        System.out.println(arroz.getQuantidade() == 8 && feijao.getQuantidade() == 2 ? "OK" : "ERRO: estoque incorreto!");

        System.out.println("\n--- Teste 3: venda maior que o estoque ---");
        Venda v2 = new Venda(2, caixa);
        try {
            v2.adicionarItem(feijao, 3);   // só restam 2
            System.out.println("ERRO: não deveria chegar aqui!");
        } catch (EstoqueInsuficienteException e) {
            System.out.println("Erro esperado: " + e.getMessage());
        }

        System.out.println("\n--- Teste 4: soma o que já está na venda (2 + 1 + 1 > 2) ---");
        v2.adicionarItem(feijao, 1);
        v2.adicionarItem(feijao, 1);
        try {
            v2.adicionarItem(feijao, 1);
            System.out.println("ERRO: não deveria chegar aqui!");
        } catch (EstoqueInsuficienteException e) {
            System.out.println("Erro esperado: " + e.getMessage());
        }

        System.out.println("\n--- Teste 5: pagamento recusado NÃO altera o estoque ---");
        int antes = feijao.getQuantidade();
        try {
            vendaService.finalizarVenda(v2, new PagamentoDinheiro(), 1.00);   // total 8.00
            System.out.println("ERRO: não deveria chegar aqui!");
        } catch (ValidacaoException e) {
            System.out.println("Erro esperado: " + e.getMessage());
        }
        System.out.println("Feijão antes: " + antes + " | depois: " + feijao.getQuantidade());
        System.out.println(antes == feijao.getQuantidade() ? "OK" : "ERRO: estoque mudou!");
        System.out.println("Vendas registradas (esperado 1): " + vendaService.listarVendas().size());

        System.out.println("\n--- Teste 6: Pix e cartão exigem valor exato ---");
        try {
            vendaService.finalizarVenda(v2, new PagamentoPix(), 10.00);
            System.out.println("ERRO: não deveria chegar aqui!");
        } catch (ValidacaoException e) {
            System.out.println("Pix recusado: " + e.getMessage());
        }
        try {
            vendaService.finalizarVenda(v2, new PagamentoCartao(), 7.00);
            System.out.println("ERRO: não deveria chegar aqui!");
        } catch (ValidacaoException e) {
            System.out.println("Cartão recusado: " + e.getMessage());
        }
        double trocoPix = vendaService.finalizarVenda(v2, new PagamentoPix(), 8.00);
        System.out.println("Pix exato aceito, troco: " + trocoPix + (trocoPix == 0.0 ? " OK" : " ERRO"));

        System.out.println("\n--- Teste 7: venda sem itens ---");
        try {
            vendaService.finalizarVenda(new Venda(3, caixa), new PagamentoDinheiro(), 10.00);
            System.out.println("ERRO: não deveria chegar aqui!");
        } catch (ValidacaoException e) {
            System.out.println("Erro esperado: " + e.getMessage());
        }

        System.out.println("\n--- Teste 8: finalizar a mesma venda duas vezes ---");
        try {
            vendaService.finalizarVenda(v2, new PagamentoPix(), 8.00);
            System.out.println("ERRO: não deveria chegar aqui!");
        } catch (ValidacaoException e) {
            System.out.println("Erro esperado: " + e.getMessage());
        }

        System.out.println("\n--- Teste 9: polimorfismo (mesma chamada, 3 formas) ---");
        List<FormaPagamento> formas = new ArrayList<>();
        formas.add(new PagamentoDinheiro());
        formas.add(new PagamentoPix());
        formas.add(new PagamentoCartao());
        for (FormaPagamento f : formas) {
            System.out.println(f.getNome() + " -> troco de pagar(10, 10): " + f.pagar(10.00, 10.00));
        }

        System.out.println("\n--- Teste 10: remover item ---");
        Venda v4 = new Venda(4, caixa);
        v4.adicionarItem(arroz, 1);
        v4.removerItem("P1");
        System.out.println("Itens após remover (esperado 0): " + v4.getItens().size());
        try {
            v4.removerItem("XXX");
            System.out.println("ERRO: não deveria chegar aqui!");
        } catch (Exception e) {
            System.out.println("Erro esperado: " + e.getMessage());
        }
    }
}
