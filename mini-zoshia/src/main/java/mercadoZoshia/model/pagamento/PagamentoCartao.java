package mercadoZoshia.model.pagamento;

import mercadoZoshia.exceptions.ValidacaoException;

public class PagamentoCartao implements FormaPagamento {

    // Cartão também exige o valor EXATO, sem troco.
    @Override
    public double pagar(double total, double valorRecebido) throws ValidacaoException {
        long totalCentavos = Math.round(total * 100);
        long recebidoCentavos = Math.round(valorRecebido * 100);

        if (recebidoCentavos != totalCentavos) {
            throw new ValidacaoException(String.format(
                    "Pagamento recusado: o cartão exige o valor exato de R$ %.2f.", total));
        }

        return 0.0;
    }

    @Override
    public String getNome() {
        return "Cartão";
    }
}
