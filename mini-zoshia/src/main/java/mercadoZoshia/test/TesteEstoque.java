package mercadoZoshia.test;

import mercadoZoshia.exceptions.EstoqueInsuficienteException;
import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.model.Fornecedor;
import mercadoZoshia.model.Funcionario;
import mercadoZoshia.model.Produto;
import mercadoZoshia.model.TipoMovimento;
import mercadoZoshia.service.EstoqueService;
import mercadoZoshia.service.ProdutoService;

public class TesteEstoque {

    public static void main(String[] args) throws Exception {
        ProdutoService produtoService = new ProdutoService();
        EstoqueService estoque = new EstoqueService(produtoService);

        Produto arroz = new Produto("001", "Arroz", "Grãos", 3.00, 5.50, 5);
        Produto feijao = new Produto("002", "Feijão", "Grãos", 2.00, 4.00, 0);
        produtoService.adicionar(arroz);
        produtoService.adicionar(feijao);

        Fornecedor fornecedor = new Fornecedor(1, "Atacado Silva", "1133334444", "atacado@silva.com", "12345678000199");
        Funcionario funcionario = new Funcionario(1, "Ana", "11999990000", "ana@mercado.com", "Estoquista");

        System.out.println("--- Teste 1: entrada de mercadoria (5 + 10 = 15) ---");
        estoque.registrarEntrada(arroz, 10, "Compra", fornecedor, funcionario);
        System.out.println("Arroz: " + arroz.getQuantidade());
        System.out.println(arroz.getQuantidade() == 15 ? "OK" : "ERRO: quantidade incorreta!");

        System.out.println("\n--- Teste 2: baixa manual com motivo (15 - 3 = 12) ---");
        estoque.registrarSaida(arroz, 3, TipoMovimento.AVARIA, "Pacote rasgado", funcionario);
        System.out.println("Arroz: " + arroz.getQuantidade());
        System.out.println(arroz.getQuantidade() == 12 ? "OK" : "ERRO: quantidade incorreta!");

        System.out.println("\n--- Teste 3: bloqueio de estoque negativo ---");
        int historicoAntes = estoque.historicoDoProduto("001").size();
        try {
            estoque.registrarSaida(arroz, 50, TipoMovimento.PERDA, "Teste", null);
            System.out.println("ERRO: não deveria chegar aqui!");
        } catch (EstoqueInsuficienteException e) {
            System.out.println("Erro esperado: " + e.getMessage());
        }
        System.out.println("Arroz continua com 12? " + (arroz.getQuantidade() == 12 ? "OK" : "ERRO"));
        System.out.println("Histórico não ganhou linha? " + (estoque.historicoDoProduto("001").size() == historicoAntes ? "OK" : "ERRO"));

        System.out.println("\n--- Teste 4: quantidade zero ou negativa ---");
        try {
            estoque.registrarEntrada(arroz, 0, "Teste", null, null);
            System.out.println("ERRO: não deveria chegar aqui!");
        } catch (ValidacaoException e) {
            System.out.println("Erro esperado (entrada 0): " + e.getMessage());
        }
        try {
            estoque.registrarSaida(arroz, -2, TipoMovimento.AJUSTE, "Teste", null);
            System.out.println("ERRO: não deveria chegar aqui!");
        } catch (ValidacaoException e) {
            System.out.println("Erro esperado (saída -2): " + e.getMessage());
        }

        System.out.println("\n--- Teste 5: estoque baixo (limite 5: só o feijão, que tem 0) ---");
        System.out.println("Encontrados: " + estoque.listarEstoqueBaixo(5).size() + " (esperado 1)");
        System.out.println(estoque.listarEstoqueBaixo(5).size() == 1 ? "OK" : "ERRO");

        System.out.println("\n--- Teste 6: produtos zerados ---");
        System.out.println("Zerados: " + estoque.listarZerados().size() + " (esperado 1: " + estoque.listarZerados().get(0).getNome() + ")");
        System.out.println(estoque.listarZerados().size() == 1 ? "OK" : "ERRO");

        System.out.println("\n--- Teste 7: histórico só tem o que deu certo (esperado 2 do arroz) ---");
        System.out.println("Arroz: " + estoque.historicoDoProduto("001").size() + " | Feijão: " + estoque.historicoDoProduto("002").size());
        System.out.println(estoque.historicoDoProduto("001").size() == 2 && estoque.historicoDoProduto("002").isEmpty() ? "OK" : "ERRO");

        System.out.println("\n--- Teste 8: fornecedor e funcionário aceitam null ---");
        estoque.registrarEntrada(feijao, 4, "Compra sem fornecedor", null, null);
        System.out.println("Feijão: " + feijao.getQuantidade());
        System.out.println(feijao.getQuantidade() == 4 ? "OK" : "ERRO");

        System.out.println("\n--- Teste 9: saída do tipo VENDA reduz o estoque (como o VendaService faz) ---");
        estoque.registrarSaida(feijao, 3, TipoMovimento.VENDA, "Venda #1", funcionario);
        System.out.println("Feijão: " + feijao.getQuantidade() + " (esperado 1)");
        System.out.println(feijao.getQuantidade() == 1 ? "OK" : "ERRO");
    }
}
