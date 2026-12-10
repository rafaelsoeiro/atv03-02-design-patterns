package br.edu.ifma.locadora.aplicacao;

import br.edu.ifma.locadora.dominio.Console;
import br.edu.ifma.locadora.dominio.UtilizacaoConsole;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServicoConsolesTest {
    private final LocalDateTime inicio = LocalDateTime.of(2026, 12, 9, 14, 0);
    private final BigDecimal precoHora = new BigDecimal("12.50");

    @Test
    void cobraUmaHoraParaUmIntervaloMenorQueUmaHora() {
        UtilizacaoConsole uso = criarUtilizacao(inicio.plusMinutes(10));

        assertEquals(1, uso.horasCobradas());
        assertEquals(precoHora, uso.custo());
    }

    @Test
    void cobraHorasInteirasSemArredondarUmaHoraExata() {
        UtilizacaoConsole uso = criarUtilizacao(inicio.plusHours(2));

        assertEquals(2, uso.horasCobradas());
        assertEquals(new BigDecimal("25.00"), uso.custo());
    }

    @Test
    void cobraMaisUmaHoraParaFracaoAposHoraCompleta() {
        UtilizacaoConsole uso = criarUtilizacao(inicio.plusHours(2).plusSeconds(1));

        assertEquals(3, uso.horasCobradas());
        assertEquals(new BigDecimal("37.50"), uso.custo());
    }

    @Test
    void rejeitaIntervaloVazioOuInvertido() {
        assertThrows(IllegalArgumentException.class, () -> criarUtilizacao(inicio));
        assertThrows(IllegalArgumentException.class, () -> criarUtilizacao(inicio.minusMinutes(1)));
    }

    @Test
    void validaPrecoENormalizaAcessorios() {
        Console console = new Console(null, " Xbox ", precoHora, List.of(" Controle ", "Controle", "Headphone"));

        assertEquals("Xbox", console.nome());
        assertEquals(List.of("Controle", "Headphone"), console.acessorios());
        assertThrows(IllegalArgumentException.class, () -> new Console(null, "Xbox", BigDecimal.ZERO, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new Console(null, "Xbox", new BigDecimal("1.125"), List.of()));
    }

    private UtilizacaoConsole criarUtilizacao(LocalDateTime fim) {
        return new UtilizacaoConsole(null, 1, 2, inicio, fim, precoHora);
    }
}
