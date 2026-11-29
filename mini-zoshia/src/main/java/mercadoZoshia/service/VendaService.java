package mercadoZoshia.service;

import java.util.ArrayList;
import java.util.List;

import mercadoZoshia.exceptions.EstoqueInsuficienteException;
import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.model.ItemVenda;
import mercadoZoshia.model.TipoMovimento;
import mercadoZoshia.model.Venda;
import mercadoZoshia.model.pagamento.FormaPagamento;

public class VendaService {

    private final EstoqueService estoqueService;
    private final List<Venda> vendas = new ArrayList<>();

    public VendaService(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    // Devolve o troco. POLIMORFISMO: só chama forma.pagar(), sem saber se é Dinheiro, Pix ou Cartão.
    public double finalizarVenda(Venda venda, FormaPagamento forma, double valorRecebido)
            throws ValidacaoException, EstoqueInsuficienteException {

        if (venda == null) {
            throw new ValidacaoException("Venda inválida.");
        }
        if (forma == null) {
            throw new ValidacaoException("Escolha uma forma de pagamento.");
        }
        if (venda.getItens().isEmpty()) {
            throw new ValidacaoException("A venda não tem itens.");
        }
        if (vendas.contains(venda)) {
            throw new ValidacaoException("Essa venda já foi finalizada.");
        }

        // Confere o estoque de todos os itens ANTES de cobrar (evita baixa pela metade)
        for (ItemVenda item : venda.getItens()) {
            if (item.getQuantidade() > item.getProduto().getQuantidade()) {
                throw new EstoqueInsuficienteException("Estoque insuficiente para "
                        + item.getProduto().getNome() + ". Disponível: " + item.getProduto().getQuantidade() + ".");
            }
        }

        // 1) Primeiro o pagamento. Se for recusado, lança exceção e o estoque não muda.
        double troco = forma.pagar(venda.calcularTotal(), valorRecebido);

        // 2) Só depois de aceito, dá baixa no estoque de cada item
        for (ItemVenda item : venda.getItens()) {
            estoqueService.registrarSaida(item.getProduto(), item.getQuantidade(),
                    TipoMovimento.VENDA, "Venda #" + venda.getId(), venda.getFuncionario());
        }

        vendas.add(venda);
        return troco;
    }

    public List<Venda> listarVendas() {
        return new ArrayList<>(vendas);
    }
}
