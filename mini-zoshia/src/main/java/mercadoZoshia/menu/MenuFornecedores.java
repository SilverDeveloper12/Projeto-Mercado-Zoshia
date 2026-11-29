
package mercadoZoshia.menu;

import java.util.List;

import mercadoZoshia.exceptions.ItemNaoEncontradoException;
import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.model.Fornecedor;
import mercadoZoshia.service.FornecedorService;
import mercadoZoshia.util.Entrada;

public class MenuFornecedores {

    private final FornecedorService fornecedorService;

    public MenuFornecedores(FornecedorService fornecedorService) {
        this.fornecedorService = fornecedorService;
    }

    public void executar() {

        int opcao;

        do {
            System.out.println("\n=== CADASTRO DE FORNECEDORES ===");
            System.out.println("1 - Cadastrar fornecedor");
            System.out.println("2 - Listar fornecedores");
            System.out.println("3 - Buscar por ID");
            System.out.println("4 - Buscar por nome");
            System.out.println("5 - Editar fornecedor");
            System.out.println("6 - Ativar/Inativar fornecedor");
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
            String cnpj = Entrada.lerTexto("CNPJ: ");

            Fornecedor fornecedor = new Fornecedor(
                    id, nome, telefone, email, cnpj
            );

            fornecedorService.adicionar(fornecedor);

            System.out.println("Fornecedor cadastrado com sucesso!");

        } catch (ValidacaoException e) {
            System.out.println(
                    "Não foi possível cadastrar: " + e.getMessage()
            );
        }
    }

    // LISTAR
    private void listar() {

        List<Fornecedor> fornecedores =
                fornecedorService.listar();

        if (fornecedores.isEmpty()) {
            System.out.println("Nenhum fornecedor cadastrado.");
            return;
        }

        System.out.println("\n--- FORNECEDORES CADASTRADOS ---");

        for (Fornecedor fornecedor : fornecedores) {
            System.out.println(fornecedor);
        }
    }

    // BUSCAR POR ID
    private void buscarPorId() {

        int id = Entrada.lerInt("Informe o ID: ");

        try {
            System.out.println(
                    fornecedorService.buscarPorId(id)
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

        List<Fornecedor> encontrados =
                fornecedorService.buscarPorNome(nome);

        if (encontrados.isEmpty()) {
            System.out.println("Nenhum fornecedor encontrado.");
            return;
        }

        for (Fornecedor fornecedor : encontrados) {
            System.out.println(fornecedor);
        }
    }

    // EDITAR
    private void editar() {

        try {
            int id = Entrada.lerInt(
                    "ID do fornecedor que será editado: "
            );

            String nome = Entrada.lerTexto("Novo nome: ");
            String telefone = Entrada.lerTexto("Novo telefone: ");
            String email = Entrada.lerTexto("Novo e-mail: ");
            String cnpj = Entrada.lerTexto("Novo CNPJ: ");

            fornecedorService.editar(
                    id, nome, telefone, email, cnpj
            );

            System.out.println("Fornecedor editado com sucesso!");

        } catch (ItemNaoEncontradoException | ValidacaoException e) {
            System.out.println(
                    "Não foi possível editar: " + e.getMessage()
            );
        }
    }

    // ATIVAR OU INATIVAR
    private void alterarStatus() {

        try {
            int id = Entrada.lerInt("ID do fornecedor: ");

            int opcaoStatus = Entrada.lerInt(
                    "1 - Ativar | 2 - Inativar: "
            );

            if (opcaoStatus != 1 && opcaoStatus != 2) {
                System.out.println("Opção de status inválida.");
                return;
            }

            fornecedorService.alterarStatus(
                    id, opcaoStatus == 1
            );

            System.out.println(
                    "Status do fornecedor atualizado com sucesso."
            );

        } catch (ItemNaoEncontradoException e) {
            System.out.println(e.getMessage());
        }
    }
}
