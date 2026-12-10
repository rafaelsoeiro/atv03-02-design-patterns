package br.edu.ifma.locadora.aplicacao;

import br.edu.ifma.locadora.dominio.Console;
import br.edu.ifma.locadora.dominio.UtilizacaoConsole;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface OperacoesConsoles {
    List<Console> listarConsoles();
    Console cadastrarConsole(String nome, BigDecimal precoHora, List<String> acessorios);
    UtilizacaoConsole registrarUtilizacao(long clienteId, long consoleId, LocalDateTime inicio, LocalDateTime fim);
}
