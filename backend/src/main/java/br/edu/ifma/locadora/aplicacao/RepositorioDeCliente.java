package br.edu.ifma.locadora.aplicacao;

import br.edu.ifma.locadora.dominio.Cliente;
import java.util.List;
import java.util.Optional;

public interface RepositorioDeCliente {
    List<Cliente> listarClientes();
    Optional<Cliente> buscarCliente(long id);
    Cliente salvarCliente(Cliente cliente, String senhaHash);

}
