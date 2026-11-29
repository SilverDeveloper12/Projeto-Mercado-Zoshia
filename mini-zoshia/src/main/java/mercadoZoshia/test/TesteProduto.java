package mercadoZoshia.test;

import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.model.Produto;

// Produto de teste usado pelo TesteEstoque.
public class TesteProduto extends Produto {

    public TesteProduto(String codigo, String nome, int quantidade) throws ValidacaoException {
        super(codigo, nome, "teste", 1.0, 2.0, quantidade);
    }
}