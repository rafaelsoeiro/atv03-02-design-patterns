package br.edu.ifma.locadora.adaptador.persistencia;

import br.edu.ifma.locadora.dominio.UtilizacaoConsole;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "utilizacoes_de_consoles")
class UtilizacaoConsoleEntidade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private long clienteId;

    @Column(nullable = false)
    private long consoleId;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    private LocalDateTime fim;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precoHora;

    protected UtilizacaoConsoleEntidade() {
    }

    UtilizacaoConsoleEntidade(UtilizacaoConsole utilizacao) {
        clienteId = utilizacao.clienteId();
        consoleId = utilizacao.consoleId();
        inicio = utilizacao.inicio();
        fim = utilizacao.fim();
        precoHora = utilizacao.precoHora();
    }

    UtilizacaoConsole paraDominio() {
        return new UtilizacaoConsole(id, clienteId, consoleId, inicio, fim, precoHora);
    }
}
