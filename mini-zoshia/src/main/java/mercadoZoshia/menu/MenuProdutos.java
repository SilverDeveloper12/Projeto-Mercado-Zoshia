
package mercadoZoshia.menu;

import java.util.List;

import mercadoZoshia.exceptions.ItemNaoEncontradoException;
import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.model.Produto;
import mercadoZoshia.service.ProdutoService;
import mercadoZoshia.util.Entrada;

public class MenuProdutos {

    private final ProdutoService produtoService;

    public MenuProdutos(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    public void executar() {

        int opcao;

        do {
            System.out.println("\n=== CADASTRO DE PRODUTOS ===");
            System.out.println("1 - Cadastrar produto");
            System.out.println("2 - Listar produtos");
            System.out.println("3 - Buscar por código");
            System.out.println("4 - Buscar por nome");
            System.out.println("5 - Editar produto");
            System.out.println("6 - Ativar/Inativar produto");
            System.out.println("0 - Voltar");

            opcao = Entrada.lerInt("Escolha uma opção: ");

            switch (opcao) {
                case 1 -> cadastrar();
                case 2 -> listar();
                case 3 -> buscarPorCodigo();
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
            String codigo = Entrada.lerTexto("Código: ");
            String nome = Entrada.lerTexto("Nome: ");
            String categoria = Entrada.lerTexto("Categoria: ");

            double custo = Entrada.lerDouble("Preço de custo: R$ ");
            double venda = Entrada.lerDouble("Preço de venda: R$ ");

            int quantidade = Entrada.lerInt("Quantidade inicial: ");

            Produto produto = new Produto(
                    codigo, nome, categoria, custo, venda, quantidade
            );

            produtoService.adicionar(produto);

            System.out.println("Produto cadastrado com sucesso!");

        } catch (ValidacaoException e) {
            System.out.println(
                    "Não foi possível cadastrar: " + e.getMessage()
            );
        }
    }

    // LISTAR
    private void listar() {

        List<Produto> produtos = produtoService.listar();

        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
            return;
        }

        System.out.println("\n--- PRODUTOS CADASTRADOS ---");

        for (Produto produto : produtos) {
            System.out.println(produto);
        }
    }

    // BUSCAR POR CÓDIGO
    private void buscarPorCodigo() {

        String codigo = Entrada.lerTexto("Informe o código: ");

        try {
            System.out.println(
                    produtoService.buscarPorCodigo(codigo)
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

        List<Produto> encontrados =
                produtoService.buscarPorNome(nome);

        if (encontrados.isEmpty()) {
            System.out.println("Nenhum produto encontrado.");
            return;
        }

        for (Produto produto : encontrados) {
            System.out.println(produto);
        }
    }

    // EDITAR
    private void editar() {

        try {
            String codigo = Entrada.lerTexto(
                    "Código do produto que será editado: "
            );

            String nome = Entrada.lerTexto("Novo nome: ");
            String categoria = Entrada.lerTexto("Nova categoria: ");

            double custo = Entrada.lerDouble(
                    "Novo preço de custo: R$ "
            );

            double venda = Entrada.lerDouble(
                    "Novo preço de venda: R$ "
            );

            produtoService.editar(
                    codigo, nome, categoria, custo, venda
            );

            System.out.println(
                    "Produto editado com sucesso. O estoque foi preservado."
            );

        } catch (ItemNaoEncontradoException | ValidacaoException e) {
            System.out.println(
                    "Não foi possível editar: " + e.getMessage()
            );
        }
    }

    // ATIVAR OU INATIVAR
    private void alterarStatus() {

        try {
            String codigo = Entrada.lerTexto("Código do produto: ");

            int opcaoStatus = Entrada.lerInt(
                    "1 - Ativar | 2 - Inativar: "
            );

            if (opcaoStatus != 1 && opcaoStatus != 2) {
                System.out.println("Opção de status inválida.");
                return;
            }

            produtoService.alterarStatus(
                    codigo, opcaoStatus == 1
            );

            System.out.println(
                    "Status do produto atualizado com sucesso."
            );

        } catch (ItemNaoEncontradoException e) {
            System.out.println(e.getMessage());
        }
    }
}
