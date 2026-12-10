package br.edu.ifma.locadora.dominio;

import java.math.BigDecimal;
import java.util.List;

public record Console(Long id, String nome, BigDecimal precoHora, List<String> acessorios) {
    public Console {
        nome = Texto.obrigatorio(nome, "O nome do console");
        if (precoHora == null || precoHora.signum() <= 0 || precoHora.compareTo(new BigDecimal("100000000")) >= 0
                || precoHora.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Informe um preço por hora entre R$ 0,01 e R$ 99.999.999,99.");
        }
        precoHora = precoHora.setScale(2);
        acessorios = acessorios == null ? List.of() : acessorios.stream()
                .map(acessorio -> Texto.obrigatorio(acessorio, "O nome do acessório"))
                .distinct()
                .toList();
    }
}
