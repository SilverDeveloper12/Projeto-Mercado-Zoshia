package mercadoZoshia.model;

public class Despesa extends Movimentacao {

    private final String categoria;

    public Despesa(String descricao, double valor, String categoria) {
        super(descricao, valor);
        this.categoria = categoria;
    }

    public String getCategoria() {
        return categoria;
    }

    // Aqui o dinheiro sai entrao conta como negativo o getValor()
    @Override
    public double getValorComSinal() {
        return -getValor();
    }

    // Mesmo modelo da receita porém com intenção de mostrar as despesas
    @Override
    public String toString() {
        return String.format("[DESPESA] %s | %s (%s) | - R$ %.2f",
                getData(), getDescricao(), categoria, getValor());
    }
}
