package mercadoZoshia.model;

import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.exceptions.EstoqueInsuficienteException;

public class Produto {

    private final String codigo;
    private String nome;
    private String categoria;
    private double precoCusto;
    private double precoVenda;
    private int quantidade;
    private boolean ativo;

    // Construtor oficial do contrato do projeto
    public Produto(String codigo, String nome, String categoria,
                   double precoCusto, double precoVenda, int quantidade)
            throws ValidacaoException {

        this.codigo = validarTexto(codigo, "código");
        setNome(nome);
        setCategoria(categoria);
        setPrecoCusto(precoCusto);
        setPrecoVenda(precoVenda);

        if (quantidade < 0) {
            throw new ValidacaoException(
                    "A quantidade não pode ser negativa."
            );
        }

        this.quantidade = quantidade;
        this.ativo = true;
    }

    // Construtor de compatibilidade com as subclasses existentes
    public Produto(String codigo, String nome, double preco) {

        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Código inválido.");
        }

        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome inválido.");
        }

        if (preco <= 0 || !Double.isFinite(preco)) {
            throw new IllegalArgumentException(
                    "O preço deve ser maior que zero."
            );
        }

        this.codigo = codigo.trim();
        this.nome = nome.trim();
        this.categoria = "Não informada";
        this.precoCusto = preco;
        this.precoVenda = preco;
        this.quantidade = 0;
        this.ativo = true;
    }

    // Validação de textos
    private static String validarTexto(String valor, String campo)
            throws ValidacaoException {

        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacaoException(
                    "O campo " + campo + " não pode ser vazio."
            );
        }

        return valor.trim();
    }

    // GETTERS
    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public double getPrecoCusto() {
        return precoCusto;
    }

    public double getPrecoVenda() {
        return precoVenda;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public boolean isAtivo() {
        return ativo;
    }

    // SETTERS
    public void setNome(String nome) throws ValidacaoException {
        this.nome = validarTexto(nome, "nome");
    }

    public void setCategoria(String categoria)
            throws ValidacaoException {

        this.categoria = validarTexto(categoria, "categoria");
    }

    public void setPrecoCusto(double precoCusto)
            throws ValidacaoException {

        if (precoCusto <= 0 || !Double.isFinite(precoCusto)) {
            throw new ValidacaoException(
                    "O preço de custo deve ser maior que zero."
            );
        }

        this.precoCusto = precoCusto;
    }

    public void setPrecoVenda(double precoVenda)
            throws ValidacaoException {

        if (precoVenda <= 0 || !Double.isFinite(precoVenda)) {
            throw new ValidacaoException(
                    "O preço de venda deve ser maior que zero."
            );
        }

        this.precoVenda = precoVenda;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    // ADICIONAR ESTOQUE
    public void adicionarEstoque(int qtd) throws ValidacaoException {

        if (qtd <= 0) {
            throw new ValidacaoException(
                    "A quantidade adicionada deve ser maior que zero."
            );
        }

        this.quantidade += qtd;
    }

    // REMOVER ESTOQUE
    public void removerEstoque(int qtd)
            throws EstoqueInsuficienteException, ValidacaoException {

        if (qtd <= 0) {
            throw new ValidacaoException(
                    "A quantidade removida deve ser maior que zero."
            );
        }

        if (qtd > quantidade) {
            throw new EstoqueInsuficienteException(
                    "Estoque insuficiente. Quantidade disponível: "
                            + quantidade
            );
        }

        this.quantidade -= qtd;
    }

    // Compatibilidade com o código anterior do projeto
    public double getPreco() {
        return precoVenda;
    }

    public void setPreco(double preco) {
        if (preco <= 0 || !Double.isFinite(preco)) {
            throw new IllegalArgumentException(
                    "O preço deve ser maior que zero."
            );
        }

        this.precoVenda = preco;
    }

    public double calcularPreco() {
        return precoVenda;
    }

    @Override
    public String toString() {
        return "[" + codigo + "] " + nome
                + " - Categoria: " + categoria
                + " - R$ " + String.format("%.2f", calcularPreco())
                + " - Quantidade: " + quantidade
                + " - " + (ativo ? "Ativo" : "Inativo");
    }
}
