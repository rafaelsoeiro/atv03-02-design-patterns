package br.edu.ifma.locadora.aplicacao;

import br.edu.ifma.locadora.dominio.Console;
import br.edu.ifma.locadora.dominio.UtilizacaoConsole;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class ServicoConsoles implements OperacoesConsoles {
    private final RepositorioDeConsoles consoles;
    private final RepositorioDeCliente clientes;

    public ServicoConsoles(RepositorioDeConsoles consoles, RepositorioDeCliente clientes) {
        this.consoles = consoles;
        this.clientes = clientes;
    }

    @Override
    public List<Console> listarConsoles() {
        return consoles.listarConsoles();
    }

    @Override
    public Console cadastrarConsole(String nome, BigDecimal precoHora, List<String> acessorios) {
        return consoles.salvarConsole(new Console(null, nome, precoHora, acessorios));
    }

    @Override
    public UtilizacaoConsole registrarUtilizacao(long clienteId, long consoleId, LocalDateTime inicio,
                                                  LocalDateTime fim) {
        clientes.buscarCliente(clienteId).orElseThrow(() -> new RecursoNaoEncontrado("Cliente não encontrado."));
        Console console = consoles.buscarConsole(consoleId)
                .orElseThrow(() -> new RecursoNaoEncontrado("Console não encontrado."));
        return consoles.salvarUtilizacao(new UtilizacaoConsole(null, clienteId, consoleId, inicio, fim,
                console.precoHora()));
    }
}
