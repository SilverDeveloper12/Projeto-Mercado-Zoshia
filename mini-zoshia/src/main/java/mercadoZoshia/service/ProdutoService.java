
package mercadoZoshia.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import mercadoZoshia.exceptions.ItemNaoEncontradoException;
import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.model.Produto;

public class ProdutoService {

    private final List<Produto> produtos = new ArrayList<>();

    // ADICIONAR PRODUTO
    public void adicionar(Produto produto) throws ValidacaoException {

        if (produto == null) {
            throw new ValidacaoException("Produto inválido.");
        }

        for (Produto cadastrado : produtos) {
            if (cadastrado.getCodigo()
                    .equalsIgnoreCase(produto.getCodigo())) {

                throw new ValidacaoException(
                        "Já existe um produto com o código "
                                + produto.getCodigo() + "."
                );
            }
        }

        produtos.add(produto);
    }

    // LISTAR PRODUTOS
    public List<Produto> listar() {
        return new ArrayList<>(produtos);
    }

    // BUSCAR POR CÓDIGO
    public Produto buscarPorCodigo(String codigo)
            throws ItemNaoEncontradoException {

        if (codigo != null && !codigo.trim().isEmpty()) {

            for (Produto produto : produtos) {
                if (produto.getCodigo()
                        .equalsIgnoreCase(codigo.trim())) {

                    return produto;
                }
            }
        }

        throw new ItemNaoEncontradoException(
                "Produto não encontrado: " + codigo
        );
    }

    // BUSCAR POR NOME
    public List<Produto> buscarPorNome(String nome) {

        List<Produto> encontrados = new ArrayList<>();

        if (nome == null || nome.trim().isEmpty()) {
            return encontrados;
        }

        String termo = nome.trim().toLowerCase(Locale.ROOT);

        for (Produto produto : produtos) {

            if (produto.getNome()
                    .toLowerCase(Locale.ROOT).contains(termo)) {

                encontrados.add(produto);
            }
        }

        return encontrados;
    }

    // EDITAR PRODUTO
    public void editar(String codigo, String nome, String categoria,
                       double custo, double venda)
            throws ItemNaoEncontradoException, ValidacaoException {

        Produto produto = buscarPorCodigo(codigo);

        // Valida os novos dados antes de alterar o produto.
        new Produto(
                produto.getCodigo(),
                nome,
                categoria,
                custo,
                venda,
                produto.getQuantidade()
        );

        produto.setNome(nome);
        produto.setCategoria(categoria);
        produto.setPrecoCusto(custo);
        produto.setPrecoVenda(venda);

        // A quantidade em estoque não é alterada nesta etapa.
    }

    // ATIVAR OU INATIVAR PRODUTO
    public void alterarStatus(String codigo, boolean ativo)
            throws ItemNaoEncontradoException {

        buscarPorCodigo(codigo).setAtivo(ativo);
    }
}
