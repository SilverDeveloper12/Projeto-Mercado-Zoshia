package mercadoZoshia.test;

import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.service.FinanceiroService;
import mercadoZoshia.model.Movimentacao;

public class TesteFinanceiro {

    public static void main(String[] args) {
        FinanceiroService financeiro = new FinanceiroService();

        System.out.println("--- Teste 1: receita e despesa válidas ---");
        try{
            financeiro.registrarReceita("Venda #1", 100.00);
            financeiro.registrarReceita("Venda #2", 50.50);
            financeiro.registrarDespesa("Conta de luz", 40.00, "Energia");
            System.out.println("Movimentações registradas");
        }catch(ValidacaoException e){
            System.out.println("ERRO" + e.getMessage());
        }
        System.out.println("\n--- Teste 2: totais e saldo (espera que venha os valores postos acima)");
        System.out.printf("Receitas: %.2f%n", financeiro.totalReceitas());
        System.out.printf("Despesas: %.2f%n", financeiro.totalDespesas());
        System.out.printf("Saldo:    %.2f%n", financeiro.saldo());

        if (financeiro.totalReceitas() == 150.50) {
            System.out.println("Receitas OK");
        } else {
            System.out.println("ERRO: total de receitas com valor incorreto.");
        }

        if (financeiro.totalDespesas() == 40.00) {
            System.out.println("Despesas OK");
        } else {
            System.out.println("ERRO: total de despesas com valor incorreto.");
        }

        if (financeiro.saldo() == 110.50) {
            System.out.println("Saldo OK");
        } else {
            System.out.println("ERRO: saldo com valor incorreto.");
        }

        System.out.println("\n--- Teste 3: valor zero ---");
        try {
            financeiro.registrarReceita("Receita zerada", 0);
            System.out.println("ERRO: não deveria chegar aqui!");
        } catch (ValidacaoException e) {
            System.out.println("Erro esperado: " + e.getMessage());
        }

        System.out.println("\n--- Teste 4: valor negativo ---");
        try {
            financeiro.registrarDespesa("Despesa negativa", -10, "Outros");
            System.out.println("ERRO: não deveria chegar aqui!");
        } catch (ValidacaoException e) {
            System.out.println("Erro esperado: " + e.getMessage());
        }

        System.out.println("\n--- Teste 5: descrição vazia ---");
        try {
            financeiro.registrarReceita("   ", 10);
            System.out.println("ERRO: não deveria chegar aqui!");
        } catch (ValidacaoException e) {
            System.out.println("Erro esperado: " + e.getMessage());
        }

        System.out.println("\n--- Teste 6: categoria vazia ---");
        try {
            financeiro.registrarDespesa("Compra", 10, "");
            System.out.println("ERRO: não deveria chegar aqui!");
        } catch (ValidacaoException e) {
            System.out.println("Erro esperado: " + e.getMessage());
        }

        System.out.println("\n--- Teste 7: erros não alteraram nada (esperado 3 itens) ---");
        System.out.println("Itens no histórico: " + financeiro.historico().size());

        System.out.println("\n--- Teste 8: histórico ---");
        for (Movimentacao m : financeiro.historico()) {
            System.out.println(m);
        }
        System.out.println("\n--- Teste 9: encapsulamento ---"); //alterar a copia nao vai mudar o Serviço
        financeiro.historico().clear();
        System.out.println("Itens após limpar a cópia: " + financeiro.historico().size() + " (esperado 3)");
    }
}
