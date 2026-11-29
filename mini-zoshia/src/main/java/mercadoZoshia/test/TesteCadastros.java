
package mercadoZoshia.test;

import mercadoZoshia.exceptions.ItemNaoEncontradoException;
import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.model.Fornecedor;
import mercadoZoshia.model.Funcionario;
import mercadoZoshia.model.Produto;
import mercadoZoshia.service.FornecedorService;
import mercadoZoshia.service.FuncionarioService;
import mercadoZoshia.service.ProdutoService;

public class TesteCadastros {

    public static void main(String[] args) throws Exception {

        System.out.println("=== TESTES DA ETAPA 2: CADASTROS ===");

        testarProdutos();
        testarFornecedores();
        testarFuncionarios();

        System.out.println(
                "\nTodos os testes de cadastro foram concluídos."
        );
    }

    // TESTES DE PRODUTOS
    private static void testarProdutos() throws Exception {

        System.out.println("\n--- PRODUTOS ---");

        ProdutoService service = new ProdutoService();

        Produto produto = new Produto(
                "P001", "Arroz", "Grãos", 20.00, 30.00, 10
        );

        service.adicionar(produto);

        System.out.println("Cadastrar: OK");

        System.out.println(
                "Listar: " + service.listar().size() + " produto(s)"
        );

        System.out.println(
                "Buscar por código: "
                        + service.buscarPorCodigo("P001").getNome()
        );

        System.out.println(
                "Buscar por nome: "
                        + service.buscarPorNome("arr").size()
                        + " resultado(s)"
        );

        service.editar(
                "P001", "Arroz Integral", "Grãos", 22.00, 35.00
        );

        Produto produtoEditado = service.buscarPorCodigo("P001");

        System.out.println(
                "Editar: " + produtoEditado.getNome()
        );

        System.out.println(
                "Estoque preservado: "
                        + (produtoEditado.getQuantidade() == 10
                        ? "OK" : "FALHOU")
        );

        service.alterarStatus("P001", false);

        System.out.println(
                "Inativar: "
                        + (!produtoEditado.isAtivo() ? "OK" : "FALHOU")
        );

        service.alterarStatus("P001", true);

        System.out.println(
                "Ativar: "
                        + (produtoEditado.isAtivo() ? "OK" : "FALHOU")
        );

        try {
            service.adicionar(produto);
            System.out.println("Código duplicado: FALHOU");

        } catch (ValidacaoException e) {
            System.out.println("Código duplicado: OK");
        }

        try {
            service.buscarPorCodigo("P999");
            System.out.println("Código inexistente: FALHOU");

        } catch (ItemNaoEncontradoException e) {
            System.out.println("Código inexistente: OK");
        }
    }

    // TESTES DE FORNECEDORES
    private static void testarFornecedores() throws Exception {

        System.out.println("\n--- FORNECEDORES ---");

        FornecedorService service = new FornecedorService();

        Fornecedor fornecedor = new Fornecedor(
                1,
                "Fornecedor ABC",
                "11999999999",
                "abc@email.com",
                "12345678000199"
        );

        service.adicionar(fornecedor);

        System.out.println("Cadastrar: OK");

        System.out.println(
                "Listar: " + service.listar().size()
                        + " fornecedor(es)"
        );

        System.out.println(
                "Buscar por ID: " + service.buscarPorId(1).getNome()
        );

        System.out.println(
                "Buscar por nome: "
                        + service.buscarPorNome("abc").size()
                        + " resultado(s)"
        );

        service.editar(
                1,
                "Fornecedor XYZ",
                "11888888888",
                "xyz@email.com",
                "98765432000199"
        );

        System.out.println(
                "Editar: " + service.buscarPorId(1).getNome()
        );

        service.alterarStatus(1, false);

        System.out.println(
                "Inativar: "
                        + (!fornecedor.isAtivo() ? "OK" : "FALHOU")
        );

        service.alterarStatus(1, true);

        System.out.println(
                "Ativar: "
                        + (fornecedor.isAtivo() ? "OK" : "FALHOU")
        );

        try {
            service.adicionar(fornecedor);
            System.out.println("ID duplicado: FALHOU");

        } catch (ValidacaoException e) {
            System.out.println("ID duplicado: OK");
        }

        try {
            service.buscarPorId(999);
            System.out.println("ID inexistente: FALHOU");

        } catch (ItemNaoEncontradoException e) {
            System.out.println("ID inexistente: OK");
        }
    }

    // TESTES DE FUNCIONÁRIOS
    private static void testarFuncionarios() throws Exception {

        System.out.println("\n--- FUNCIONÁRIOS ---");

        FuncionarioService service = new FuncionarioService();

        Funcionario funcionario = new Funcionario(
                1,
                "João Silva",
                "11999999999",
                "joao@email.com",
                "Caixa"
        );

        service.adicionar(funcionario);

        System.out.println("Cadastrar: OK");

        System.out.println(
                "Listar: " + service.listar().size()
                        + " funcionário(s)"
        );

        System.out.println(
                "Buscar por ID: " + service.buscarPorId(1).getNome()
        );

        System.out.println(
                "Buscar por nome: "
                        + service.buscarPorNome("joão").size()
                        + " resultado(s)"
        );

        service.editar(
                1,
                "João Santos",
                "11888888888",
                "joao.santos@email.com",
                "Gerente"
        );

        System.out.println(
                "Editar: " + service.buscarPorId(1).getNome()
        );

        service.alterarStatus(1, false);

        System.out.println(
                "Inativar: "
                        + (!funcionario.isAtivo() ? "OK" : "FALHOU")
        );

        service.alterarStatus(1, true);

        System.out.println(
                "Ativar: "
                        + (funcionario.isAtivo() ? "OK" : "FALHOU")
        );

        try {
            service.adicionar(funcionario);
            System.out.println("ID duplicado: FALHOU");

        } catch (ValidacaoException e) {
            System.out.println("ID duplicado: OK");
        }

        try {
            service.buscarPorId(999);
            System.out.println("ID inexistente: FALHOU");

        } catch (ItemNaoEncontradoException e) {
            System.out.println("ID inexistente: OK");
        }
    }
}
