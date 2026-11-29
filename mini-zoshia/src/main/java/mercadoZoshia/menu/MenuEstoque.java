package mercadoZoshia.menu;

import java.time.format.DateTimeFormatter;
import java.util.List;

import mercadoZoshia.exceptions.EstoqueInsuficienteException;
import mercadoZoshia.exceptions.ItemNaoEncontradoException;
import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.model.Fornecedor;
import mercadoZoshia.model.Funcionario;
import mercadoZoshia.model.MovimentacaoEstoque;
import mercadoZoshia.model.Produto;
import mercadoZoshia.model.TipoMovimento;
import mercadoZoshia.service.EstoqueService;
import mercadoZoshia.service.FornecedorService;
import mercadoZoshia.service.FuncionarioService;
import mercadoZoshia.service.ProdutoService;
import mercadoZoshia.util.Entrada;

public class MenuEstoque {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final EstoqueService estoqueService;
    private final ProdutoService produtoService;
    private final FornecedorService fornecedorService;
    private final FuncionarioService funcionarioService;

    public MenuEstoque(EstoqueService estoqueService, ProdutoService produtoService, FornecedorService fornecedorService, FuncionarioService funcionarioService) {
        this.estoqueService = estoqueService;
        this.produtoService = produtoService;
        this.fornecedorService = fornecedorService;
        this.funcionarioService = funcionarioService;
    }

    public void executar() {

        int opcao;

        do {
            System.out.println("\n=== ESTOQUE ===");
            System.out.println("1 - Registrar entrada de mercadoria");
            System.out.println("2 - Registrar baixa manual (perda, avaria ou ajuste)");
            System.out.println("3 - Listar estoque baixo");
            System.out.println("4 - Listar produtos zerados");
            System.out.println("5 - Histórico de um produto");
            System.out.println("0 - Voltar");

            opcao = Entrada.lerInt("Escolha uma opção: ");

            switch (opcao) {
                case 1 -> registrarEntrada();
                case 2 -> registrarBaixa();
                case 3 -> listarEstoqueBaixo();
                case 4 -> listarZerados();
                case 5 -> mostrarHistorico();
                case 0 -> System.out.println("Voltando ao menu principal...");
                default -> System.out.println("Opção inválida. Tente novamente.");
            }

        } while (opcao != 0);
    }

    private void registrarEntrada() {
        try {
            Produto produto = produtoService.buscarPorCodigo(Entrada.lerTexto("Código do produto: "));
            int quantidade = Entrada.lerInt("Quantidade que entrou: ");
            String motivo = Entrada.lerTexto("Motivo (ex: Compra, Reposição): ");
            Fornecedor fornecedor = escolherFornecedor();
            Funcionario funcionario = escolherFuncionario();

            estoqueService.registrarEntrada(produto, quantidade, motivo, fornecedor, funcionario);

            System.out.println("Entrada registrada! " + produto.getNome() + " agora tem " + produto.getQuantidade() + " unidade(s).");
        } catch (ItemNaoEncontradoException | ValidacaoException e) {
            System.out.println("Não foi possível registrar: " + e.getMessage());
        }
    }

    private void registrarBaixa() {
        try {
            Produto produto = produtoService.buscarPorCodigo(Entrada.lerTexto("Código do produto: "));
            System.out.println("Estoque atual de " + produto.getNome() + ": " + produto.getQuantidade());

            TipoMovimento tipo = escolherTipoBaixa();
            if (tipo == null) {
                System.out.println("Tipo de baixa inválido.");
                return;
            }

            int quantidade = Entrada.lerInt("Quantidade a baixar: ");
            String motivo = Entrada.lerTexto("Motivo (obrigatório): ");
            if (motivo.isBlank()) {
                throw new ValidacaoException("O motivo da baixa é obrigatório.");
            }
            Funcionario funcionario = escolherFuncionario();

            estoqueService.registrarSaida(produto, quantidade, tipo, motivo, funcionario);

            System.out.println("Baixa registrada! " + produto.getNome() + " agora tem " + produto.getQuantidade() + " unidade(s).");
        } catch (ItemNaoEncontradoException | ValidacaoException | EstoqueInsuficienteException e) {
            System.out.println("Não foi possível registrar: " + e.getMessage());
        }
    }

    private void listarEstoqueBaixo() {
        int limite = Entrada.lerInt("Mostrar produtos com quantidade menor ou igual a: ");

        if (limite < 0) {
            System.out.println("O limite não pode ser negativo.");
            return;
        }

        mostrarProdutos(estoqueService.listarEstoqueBaixo(limite), "Nenhum produto com estoque até " + limite + ".");
    }

    private void listarZerados() {
        mostrarProdutos(estoqueService.listarZerados(), "Nenhum produto zerado.");
    }

    private void mostrarProdutos(List<Produto> produtos, String mensagemVazia) {
        if (produtos.isEmpty()) {
            System.out.println(mensagemVazia);
            return;
        }

        for (Produto p : produtos) {
            System.out.println(p);
        }
    }

    private void mostrarHistorico() {
        String codigo = Entrada.lerTexto("Código do produto: ");

        try {
            Produto produto = produtoService.buscarPorCodigo(codigo);
            List<MovimentacaoEstoque> historico = estoqueService.historicoDoProduto(produto.getCodigo());

            if (historico.isEmpty()) {
                System.out.println("Esse produto ainda não tem movimentações.");
                return;
            }

            System.out.println("\n--- HISTÓRICO DE " + produto.getNome().toUpperCase() + " ---");
            for (MovimentacaoEstoque m : historico) {
                System.out.printf("%s | %s | qtd %d | %s%n",
                        m.getData().format(FORMATO_DATA), m.getTipo(), m.getQuantidade(), m.getMotivo());
            }
        } catch (ItemNaoEncontradoException e) {
            System.out.println(e.getMessage());
        }
    }

    // Só os tipos que fazem sentido numa baixa manual (ENTRADA e VENDA têm fluxo próprio)
    private TipoMovimento escolherTipoBaixa() {
        System.out.println("Tipo da baixa:");
        System.out.println("1 - Perda");
        System.out.println("2 - Avaria");
        System.out.println("3 - Ajuste");

        return switch (Entrada.lerInt("Escolha: ")) {
            case 1 -> TipoMovimento.PERDA;
            case 2 -> TipoMovimento.AVARIA;
            case 3 -> TipoMovimento.AJUSTE;
            default -> null;
        };
    }

    // Fornecedor é opcional: 0 significa "nenhum" e vira null
    private Fornecedor escolherFornecedor() throws ItemNaoEncontradoException {
        int id = Entrada.lerInt("ID do fornecedor (0 para nenhum): ");
        return id == 0 ? null : fornecedorService.buscarPorId(id);
    }

    // Funcionário também é opcional
    private Funcionario escolherFuncionario() throws ItemNaoEncontradoException {
        int id = Entrada.lerInt("ID do funcionário responsável (0 para nenhum): ");
        return id == 0 ? null : funcionarioService.buscarPorId(id);
    }
}
