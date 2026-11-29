package mercadoZoshia.model;

public class Receita extends Movimentacao {

    public Receita(String descricao, double valor) {
        super(descricao, valor);
    }

    // Receita é dinheiro que entra;
    @Override
    public double getValorComSinal() {
        return getValor();
    }
    @Override
    public String toString() {
        return String.format("[RECEITA] %s | %s | + R$ %.2f", getData(), getDescricao(), getValor());
    }

}
