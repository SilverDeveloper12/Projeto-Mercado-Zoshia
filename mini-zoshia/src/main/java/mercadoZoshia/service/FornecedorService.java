
package mercadoZoshia.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import mercadoZoshia.exceptions.ItemNaoEncontradoException;
import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.model.Fornecedor;

public class FornecedorService {

    private final List<Fornecedor> fornecedores = new ArrayList<>();

    // ADICIONAR FORNECEDOR
    public void adicionar(Fornecedor fornecedor)
            throws ValidacaoException {

        if (fornecedor == null) {
            throw new ValidacaoException("Fornecedor inválido.");
        }

        for (Fornecedor cadastrado : fornecedores) {

            if (cadastrado.getId() == fornecedor.getId()) {

                throw new ValidacaoException(
                        "Já existe um fornecedor com o ID "
                                + fornecedor.getId() + "."
                );
            }
        }

        fornecedores.add(fornecedor);
    }

    // LISTAR FORNECEDORES
    public List<Fornecedor> listar() {
        return new ArrayList<>(fornecedores);
    }

    // BUSCAR POR ID
    public Fornecedor buscarPorId(int id)
            throws ItemNaoEncontradoException {

        for (Fornecedor fornecedor : fornecedores) {

            if (fornecedor.getId() == id) {
                return fornecedor;
            }
        }

        throw new ItemNaoEncontradoException(
                "Fornecedor não encontrado: " + id
        );
    }

    // BUSCAR POR NOME
    public List<Fornecedor> buscarPorNome(String nome) {

        List<Fornecedor> encontrados = new ArrayList<>();

        if (nome == null || nome.trim().isEmpty()) {
            return encontrados;
        }

        String termo = nome.trim().toLowerCase(Locale.ROOT);

        for (Fornecedor fornecedor : fornecedores) {

            if (fornecedor.getNome()
                    .toLowerCase(Locale.ROOT).contains(termo)) {

                encontrados.add(fornecedor);
            }
        }

        return encontrados;
    }

    // EDITAR FORNECEDOR
    public void editar(int id, String nome, String telefone,
                       String email, String cnpj)
            throws ItemNaoEncontradoException, ValidacaoException {

        Fornecedor fornecedor = buscarPorId(id);

        // Valida os dados antes de modificar o fornecedor.
        new Fornecedor(id, nome, telefone, email, cnpj);

        fornecedor.setNome(nome);
        fornecedor.setTelefone(telefone);
        fornecedor.setEmail(email);
        fornecedor.setCnpj(cnpj);
    }

    // ATIVAR OU INATIVAR FORNECEDOR
    public void alterarStatus(int id, boolean ativo)
            throws ItemNaoEncontradoException {

        buscarPorId(id).setAtivo(ativo);
    }
}
