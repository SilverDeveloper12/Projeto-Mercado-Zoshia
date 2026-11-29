
package mercadoZoshia.menu;

import java.util.List;

import mercadoZoshia.exceptions.ItemNaoEncontradoException;
import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.model.Funcionario;
import mercadoZoshia.service.FuncionarioService;
import mercadoZoshia.util.Entrada;

public class MenuFuncionarios {

    private final FuncionarioService funcionarioService;

    public MenuFuncionarios(FuncionarioService funcionarioService) {
        this.funcionarioService = funcionarioService;
    }

    public void executar() {

        int opcao;

        do {
            System.out.println("\n=== CADASTRO DE FUNCIONÁRIOS ===");
            System.out.println("1 - Cadastrar funcionário");
            System.out.println("2 - Listar funcionários");
            System.out.println("3 - Buscar por ID");
            System.out.println("4 - Buscar por nome");
            System.out.println("5 - Editar funcionário");
            System.out.println("6 - Ativar/Inativar funcionário");
            System.out.println("0 - Voltar");

            opcao = Entrada.lerInt("Escolha uma opção: ");

            switch (opcao) {
                case 1 -> cadastrar();
                case 2 -> listar();
                case 3 -> buscarPorId();
                case 4 -> buscarPorNome();
                case 5 -> editar();
                case 6 -> alterarStatus();
                case 0 -> System.out.println(
                        "Voltando ao menu principal..."
                );
                default -> System.out.println(
                        "Opção inválida. Tente novamente."
                );
            }

        } while (opcao != 0);
    }

    // CADASTRAR
    private void cadastrar() {

        try {
            int id = Entrada.lerInt("ID: ");

            String nome = Entrada.lerTexto("Nome: ");
            String telefone = Entrada.lerTexto("Telefone: ");
            String email = Entrada.lerTexto("E-mail: ");
            String cargo = Entrada.lerTexto("Cargo: ");

            Funcionario funcionario = new Funcionario(
                    id, nome, telefone, email, cargo
            );

            funcionarioService.adicionar(funcionario);

            System.out.println("Funcionário cadastrado com sucesso!");

        } catch (ValidacaoException e) {
            System.out.println(
                    "Não foi possível cadastrar: " + e.getMessage()
            );
        }
    }

    // LISTAR
    private void listar() {

        List<Funcionario> funcionarios =
                funcionarioService.listar();

        if (funcionarios.isEmpty()) {
            System.out.println("Nenhum funcionário cadastrado.");
            return;
        }

        System.out.println("\n--- FUNCIONÁRIOS CADASTRADOS ---");

        for (Funcionario funcionario : funcionarios) {
            System.out.println(funcionario);
        }
    }

    // BUSCAR POR ID
    private void buscarPorId() {

        int id = Entrada.lerInt("Informe o ID: ");

        try {
            System.out.println(
                    funcionarioService.buscarPorId(id)
            );

        } catch (ItemNaoEncontradoException e) {
            System.out.println(e.getMessage());
        }
    }

    // BUSCAR POR NOME
    private void buscarPorNome() {

        String nome = Entrada.lerTexto(
                "Informe o nome ou parte dele: "
        );

        List<Funcionario> encontrados =
                funcionarioService.buscarPorNome(nome);

        if (encontrados.isEmpty()) {
            System.out.println("Nenhum funcionário encontrado.");
            return;
        }

        for (Funcionario funcionario : encontrados) {
            System.out.println(funcionario);
        }
    }

    // EDITAR
    private void editar() {

        try {
            int id = Entrada.lerInt(
                    "ID do funcionário que será editado: "
            );

            String nome = Entrada.lerTexto("Novo nome: ");
            String telefone = Entrada.lerTexto("Novo telefone: ");
            String email = Entrada.lerTexto("Novo e-mail: ");
            String cargo = Entrada.lerTexto("Novo cargo: ");

            funcionarioService.editar(
                    id, nome, telefone, email, cargo
            );

            System.out.println("Funcionário editado com sucesso!");

        } catch (ItemNaoEncontradoException | ValidacaoException e) {
            System.out.println(
                    "Não foi possível editar: " + e.getMessage()
            );
        }
    }

    // ATIVAR OU INATIVAR
    private void alterarStatus() {

        try {
            int id = Entrada.lerInt("ID do funcionário: ");

            int opcaoStatus = Entrada.lerInt(
                    "1 - Ativar | 2 - Inativar: "
            );

            if (opcaoStatus != 1 && opcaoStatus != 2) {
                System.out.println("Opção de status inválida.");
                return;
            }

            funcionarioService.alterarStatus(
                    id, opcaoStatus == 1
            );

            System.out.println(
                    "Status do funcionário atualizado com sucesso."
            );

        } catch (ItemNaoEncontradoException e) {
            System.out.println(e.getMessage());
        }
    }
}
