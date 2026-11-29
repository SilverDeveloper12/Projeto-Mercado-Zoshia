package mercadoZoshia.model.pagamento;

import mercadoZoshia.exceptions.ValidacaoException;

public class PagamentoPix implements FormaPagamento {

    // Pix exige o valor EXATO, então nunca tem troco.
    @Override
    public double pagar(double total, double valorRecebido) throws ValidacaoException {
        long totalCentavos = Math.round(total * 100);
        long recebidoCentavos = Math.round(valorRecebido * 100);

        if (recebidoCentavos != totalCentavos) {
            throw new ValidacaoException(String.format(
                    "Pagamento recusado: o Pix exige o valor exato de R$ %.2f.", total));
        }

        return 0.0;
    }

    @Override
    public String getNome() {
        return "Pix";
    }
}
