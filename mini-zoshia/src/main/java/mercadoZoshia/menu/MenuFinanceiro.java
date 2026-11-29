package mercadoZoshia.menu;

import java.util.List;

import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.model.Movimentacao;
import mercadoZoshia.service.FinanceiroService;
import mercadoZoshia.util.Entrada;

public class MenuFinanceiro {

    private final FinanceiroService financeiroService;

    // O serviço chega pelo construtor (o Main cria e passa para cá)
    public MenuFinanceiro(FinanceiroService financeiroService) {
        this.financeiroService = financeiroService;
    }

    public void executar() {

        int opcao;

        do {
            System.out.println("\n=== FINANCEIRO ===");
            System.out.println("1 - Registrar despesa");
            System.out.println("2 - Ver total de receitas");
            System.out.println("3 - Ver total de despesas");
            System.out.println("4 - Ver saldo");
            System.out.println("5 - Ver histórico");
            System.out.println("6 - Resumo financeiro");
            System.out.println("0 - Voltar");

            opcao = Entrada.lerInt("Escolha uma opção: ");

            switch (opcao) {
                case 1:
                    registrarDespesa();
                    break;
                case 2:
                    System.out.printf("Total de receitas: R$ %.2f%n", financeiroService.totalReceitas());
                    break;
                case 3:
                    System.out.printf("Total de despesas: R$ %.2f%n", financeiroService.totalDespesas());
                    break;
                case 4:
                    System.out.printf("Saldo: R$ %.2f%n", financeiroService.saldo());
                    break;
                case 5:
                    mostrarHistorico();
                    break;
                case 6:
                    mostrarResumo();
                    break;
                case 0:
                    System.out.println("Voltando ao menu principal...");
                    break;
                default:
                    System.out.println("Opção inválida. Tente novamente.");
                    break;
            }

        } while (opcao != 0);
    }

    private void registrarDespesa() {
        try {
            String descricao = Entrada.lerTexto("Descrição: ");
            double valor = Entrada.lerDouble("Valor: ");
            String categoria = Entrada.lerTexto("Categoria (ex: Aluguel, Energia): ");

            financeiroService.registrarDespesa(descricao, valor, categoria);

            System.out.println("Despesa registrada com sucesso!");
        } catch (ValidacaoException e) {
            // Se o serviço recusar, mostra a mensagem em vez de quebrar o programa
            System.out.println("Não foi possível registrar: " + e.getMessage());
        }
    }

    private void mostrarHistorico() {
        List<Movimentacao> historico = financeiroService.historico();

        if (historico.isEmpty()) {
            System.out.println("Nenhuma movimentação registrada ainda.");
            return;
        }

        System.out.println("\n--- HISTÓRICO ---");
        for (Movimentacao m : historico) {
            System.out.println(m);   // chama o toString de cada um
        }
    }

    private void mostrarResumo() {
        System.out.println("\n--- RESUMO FINANCEIRO ---");
        System.out.printf("Receitas: R$ %.2f%n", financeiroService.totalReceitas());
        System.out.printf("Despesas: R$ %.2f%n", financeiroService.totalDespesas());
        System.out.printf("Saldo:    R$ %.2f%n", financeiroService.saldo());
    }
}