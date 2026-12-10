package br.edu.ifma.locadora.adaptador.web;

import br.edu.ifma.locadora.aplicacao.OperacoesConsoles;
import br.edu.ifma.locadora.dominio.Console;
import br.edu.ifma.locadora.dominio.UtilizacaoConsole;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/consoles")
class ConsolesController {
    private final OperacoesConsoles consoles;

    ConsolesController(OperacoesConsoles consoles) {
        this.consoles = consoles;
    }

    @GetMapping
    List<Console> listar() {
        return consoles.listarConsoles();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Console cadastrar(@RequestBody CadastroConsole cadastro) {
        return consoles.cadastrarConsole(cadastro.nome(), cadastro.precoHora(), cadastro.acessorios());
    }

    @PostMapping("/utilizacoes")
    @ResponseStatus(HttpStatus.CREATED)
    RespostaUtilizacao registrar(@RequestBody RegistroUtilizacao registro) {
        if (registro.clienteId() == null || registro.clienteId() <= 0
                || registro.consoleId() == null || registro.consoleId() <= 0) {
            throw new IllegalArgumentException("Informe um cliente e um console.");
        }
        UtilizacaoConsole uso = consoles.registrarUtilizacao(registro.clienteId(), registro.consoleId(),
                registro.inicio(), registro.fim());
        return new RespostaUtilizacao(uso.id(), uso.clienteId(), uso.consoleId(), uso.inicio(), uso.fim(),
                uso.precoHora(), uso.horasCobradas(), uso.custo());
    }

    record CadastroConsole(String nome, BigDecimal precoHora, List<String> acessorios) {
    }

    record RegistroUtilizacao(Long clienteId, Long consoleId, LocalDateTime inicio, LocalDateTime fim) {
    }

    record RespostaUtilizacao(Long id, long clienteId, long consoleId, LocalDateTime inicio, LocalDateTime fim,
                              BigDecimal precoHora, long horasCobradas, BigDecimal custo) {
    }
}
