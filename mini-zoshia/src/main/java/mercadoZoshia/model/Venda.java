package mercadoZoshia.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import mercadoZoshia.exceptions.EstoqueInsuficienteException;
import mercadoZoshia.exceptions.ItemNaoEncontradoException;
import mercadoZoshia.exceptions.ValidacaoException;

public class Venda {

    private final int id;
    private final LocalDateTime data;
    private final Funcionario funcionario;
    private final List<ItemVenda> itens = new ArrayList<>();

    public Venda(int id, Funcionario funcionario) {
        this.id = id;
        this.data = LocalDateTime.now();
        this.funcionario = funcionario;
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getData() {
        return data;
    }

    public Funcionario getFuncionario() {
        return funcionario;
    }

    public List<ItemVenda> getItens() {
        return new ArrayList<>(itens);
    }

    public void adicionarItem(Produto produto, int quantidade) throws EstoqueInsuficienteException, ValidacaoException {
        if (produto == null) {
            throw new ValidacaoException("Produto inválido.");
        }
        if (!produto.isAtivo()) {
            throw new ValidacaoException("O produto " + produto.getNome() + " está inativo.");
        }
        if (quantidade <= 0) {
            throw new ValidacaoException("A quantidade deve ser maior que zero.");
        }

        // Se o produto já está na venda, soma a quantidade nova com a que já foi pedida
        int jaNaVenda = 0;
        int posicao = -1;
        for (int i = 0; i < itens.size(); i++) {
            if (itens.get(i).getProduto().getCodigo().equalsIgnoreCase(produto.getCodigo())) {
                jaNaVenda = itens.get(i).getQuantidade();
                posicao = i;
                break;
            }
        }

        int totalPedido = jaNaVenda + quantidade;
        if (totalPedido > produto.getQuantidade()) {
            throw new EstoqueInsuficienteException("Estoque insuficiente para " + produto.getNome()
                    + ". Disponível: " + produto.getQuantidade() + ", já na venda: " + jaNaVenda + ".");
        }

        ItemVenda novo = new ItemVenda(produto, totalPedido);   // ItemVenda é imutável: cria outro
        if (posicao >= 0) {
            itens.set(posicao, novo);
        } else {
            itens.add(novo);
        }
    }

    public void removerItem(String codigoProduto) throws ItemNaoEncontradoException {
        for (int i = 0; i < itens.size(); i++) {
            if (itens.get(i).getProduto().getCodigo().equalsIgnoreCase(codigoProduto)) {
                itens.remove(i);
                return;
            }
        }
        throw new ItemNaoEncontradoException("Esse produto não está na venda: " + codigoProduto);
    }

    public double calcularTotal() {
        double total = 0;
        for (ItemVenda item : itens) {
            total += item.getSubtotal();
        }
        return total;
    }
}
