
package mercadoZoshia.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import mercadoZoshia.exceptions.ItemNaoEncontradoException;
import mercadoZoshia.exceptions.ValidacaoException;
import mercadoZoshia.model.Funcionario;

public class FuncionarioService {

    private final List<Funcionario> funcionarios = new ArrayList<>();

    // ADICIONAR FUNCIONÁRIO
    public void adicionar(Funcionario funcionario)
            throws ValidacaoException {

        if (funcionario == null) {
            throw new ValidacaoException("Funcionário inválido.");
        }

        for (Funcionario cadastrado : funcionarios) {

            if (cadastrado.getId() == funcionario.getId()) {

                throw new ValidacaoException(
                        "Já existe um funcionário com o ID "
                                + funcionario.getId() + "."
                );
            }
        }

        funcionarios.add(funcionario);
    }

    // LISTAR FUNCIONÁRIOS
    public List<Funcionario> listar() {
        return new ArrayList<>(funcionarios);
    }

    // BUSCAR POR ID
    public Funcionario buscarPorId(int id)
            throws ItemNaoEncontradoException {

        for (Funcionario funcionario : funcionarios) {

            if (funcionario.getId() == id) {
                return funcionario;
            }
        }

        throw new ItemNaoEncontradoException(
                "Funcionário não encontrado: " + id
        );
    }

    // BUSCAR POR NOME
    public List<Funcionario> buscarPorNome(String nome) {

        List<Funcionario> encontrados = new ArrayList<>();

        if (nome == null || nome.trim().isEmpty()) {
            return encontrados;
        }

        String termo = nome.trim().toLowerCase(Locale.ROOT);

        for (Funcionario funcionario : funcionarios) {

            if (funcionario.getNome()
                    .toLowerCase(Locale.ROOT).contains(termo)) {

                encontrados.add(funcionario);
            }
        }

        return encontrados;
    }

    // EDITAR FUNCIONÁRIO
    public void editar(int id, String nome, String telefone,
                       String email, String cargo)
            throws ItemNaoEncontradoException, ValidacaoException {

        Funcionario funcionario = buscarPorId(id);

        // Valida os dados antes de modificar o funcionário.
        new Funcionario(id, nome, telefone, email, cargo);

        funcionario.setNome(nome);
        funcionario.setTelefone(telefone);
        funcionario.setEmail(email);
        funcionario.setCargo(cargo);
    }

    // ATIVAR OU INATIVAR FUNCIONÁRIO
    public void alterarStatus(int id, boolean ativo)
            throws ItemNaoEncontradoException {

        buscarPorId(id).setAtivo(ativo);
    }
}
