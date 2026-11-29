import mercadoZoshia.menu.*;
import mercadoZoshia.service.EstoqueService;
import mercadoZoshia.service.FinanceiroService;
import mercadoZoshia.service.FornecedorService;
import mercadoZoshia.service.FuncionarioService;
import mercadoZoshia.service.ProdutoService;
import mercadoZoshia.service.VendaService;
import mercadoZoshia.menu.MenuProdutos;
import mercadoZoshia.menu.MenuFornecedores;
import mercadoZoshia.menu.MenuFuncionarios;

public class Main {

    public static void main(String[] args) {
        ProdutoService produtoService = new ProdutoService();
        FornecedorService fornecedorService = new FornecedorService();
        FuncionarioService funcionarioService = new FuncionarioService();
        EstoqueService estoqueService = new EstoqueService(produtoService);
        VendaService vendaService = new VendaService(estoqueService);
        FinanceiroService financeiroService = new FinanceiroService();

        MenuPrincipal menuPrincipal = new MenuPrincipal(
                new MenuProdutos(produtoService),
                new MenuEstoque(estoqueService, produtoService, fornecedorService, funcionarioService),
                new MenuFornecedores(fornecedorService),
                new MenuFuncionarios(funcionarioService),
                new MenuVendas(vendaService, produtoService, funcionarioService, financeiroService),
                new MenuFinanceiro(financeiroService));

        menuPrincipal.executar();
    }
}
