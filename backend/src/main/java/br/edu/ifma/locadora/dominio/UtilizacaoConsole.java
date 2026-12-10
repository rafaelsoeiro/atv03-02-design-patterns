package br.edu.ifma.locadora.dominio;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

public record UtilizacaoConsole(Long id, long clienteId, long consoleId, LocalDateTime inicio,
                                LocalDateTime fim, BigDecimal precoHora) {
    public UtilizacaoConsole {
        if (inicio == null || fim == null || !fim.isAfter(inicio)) {
            throw new IllegalArgumentException("Informe um início e um fim posterior ao início.");
        }
        if (inicio.getNano() % 1_000 != 0 || fim.getNano() % 1_000 != 0) {
            throw new IllegalArgumentException("Informe horários com precisão de até microssegundos.");
        }
    }

    public long horasCobradas() {
        Duration duracao = Duration.between(inicio, fim);
        long horasInteiras = duracao.toHours();
        return duracao.minusHours(horasInteiras).isZero() ? horasInteiras : horasInteiras + 1;
    }

    public BigDecimal custo() {
        return precoHora.multiply(BigDecimal.valueOf(horasCobradas()));
    }
}
