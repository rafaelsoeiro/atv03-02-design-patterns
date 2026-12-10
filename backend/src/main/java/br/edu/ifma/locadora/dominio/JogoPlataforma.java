package br.edu.ifma.locadora.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record JogoPlataforma(Plataforma plataforma, BigDecimal precoDiaria) {
    public JogoPlataforma {
        if (plataforma == null) {
            throw new IllegalArgumentException("Informe a plataforma.");
        }
        if (precoDiaria == null || precoDiaria.signum() <= 0
                || precoDiaria.stripTrailingZeros().scale() > 2
                || precoDiaria.compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new IllegalArgumentException(
                    "Informe uma diária entre R$ 0,01 e R$ 99.999.999,99, com até duas casas decimais.");
        }
        precoDiaria = precoDiaria.setScale(2, RoundingMode.UNNECESSARY);
    }
}
