package br.edu.ifma.locadora.aplicacao;

import br.edu.ifma.locadora.dominio.Console;
import br.edu.ifma.locadora.dominio.UtilizacaoConsole;
import java.util.List;
import java.util.Optional;

public interface RepositorioDeConsoles {
    List<Console> listarConsoles();
    Optional<Console> buscarConsole(long id);
    Console salvarConsole(Console console);
    UtilizacaoConsole salvarUtilizacao(UtilizacaoConsole utilizacao);
}
