package mercadoZoshia.service;

import java.util.ArrayList;
import java.util.List;

import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.model.Movimentacao;
import mercadoZoshia.model.Despesa;
import mercadoZoshia.model.Receita;

public class FinanceiroService {

    private final List<Movimentacao> movimentacoes = new ArrayList<>();

    private void validarDescricao(String descricao, String tipo) throws ValidacaoException {
        if (descricao == null || descricao.isBlank()) {
            throw new ValidacaoException("A descrição da " + tipo + " não pode ser vazia.");
        }
    }

    private void validarValor(double valor, String tipo) throws ValidacaoException {
        if (valor <= 0) {
            throw new ValidacaoException("O valor da " + tipo + " deve ser maior que zero.");
        }
    }
    public void registrarReceita(String descricao, double valor) throws ValidacaoException {
        validarDescricao(descricao, "receita");
        validarValor(valor, "receita");
        movimentacoes.add(new Receita(descricao.trim(), valor));
    }

    public void registrarDespesa(String descricao, double valor, String categoria) throws ValidacaoException {
        validarDescricao(descricao, "despesa");
        if (categoria == null || categoria.isBlank()) {
            throw new ValidacaoException("A categoria da despesa não pode ser vazia.");
        }
        validarValor(valor, "despesa");
        movimentacoes.add(new Despesa(descricao.trim(), valor, categoria.trim()));
    }

    public double totalReceitas() {
        double total = 0;
        for (Movimentacao m : movimentacoes) {
            if (m instanceof Receita) {      // só soma se for Receita
                total += m.getValor();
            }
        }
        return total;
    }

    public double totalDespesas() {
        double total = 0;
        for (Movimentacao m : movimentacoes) {
            if (m instanceof Despesa) {      // só soma se for Despesa
                total += m.getValor();
            }
        }
        return total;
    }

    public double saldo() {
        double total = 0;
        for (Movimentacao m : movimentacoes) {
            total += m.getValorComSinal();
        }
        return total;
    }

    public List<Movimentacao> historico() {
        return new ArrayList<>(movimentacoes);
    }
}
