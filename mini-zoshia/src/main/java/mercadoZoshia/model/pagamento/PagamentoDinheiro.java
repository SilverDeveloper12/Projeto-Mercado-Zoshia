package mercadoZoshia.model.pagamento;

import mercadoZoshia.exceptions.ValidacaoException;

public class PagamentoDinheiro implements FormaPagamento {

    // Dinheiro aceita valor MAIOR que o total: a diferença volta como troco.
    @Override
    public double pagar(double total, double valorRecebido) throws ValidacaoException {
        // Compara em centavos (inteiros) para fugir de erro de arredondamento do double
        long totalCentavos = Math.round(total * 100);
        long recebidoCentavos = Math.round(valorRecebido * 100);

        if (recebidoCentavos < totalCentavos) {
            throw new ValidacaoException(String.format(
                    "Pagamento recusado: valor recebido (R$ %.2f) é menor que o total (R$ %.2f).",
                    valorRecebido, total));
        }

        return (recebidoCentavos - totalCentavos) / 100.0;   // troco
    }

    @Override
    public String getNome() {
        return "Dinheiro";
    }
}
