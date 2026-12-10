package br.edu.ifma.locadora.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record Locacao(Long id, Long clienteId, String clienteNome, LocalDate data, List<Item> itens) {
    public Locacao {
        if (data == null) {
            throw new IllegalArgumentException("Informe a data da locação.");
        }
        itens = List.copyOf(itens);
    }

    public BigDecimal total() {
        return itens.stream()
                .map(Item::subtotal)
                .reduce(new BigDecimal("0.00"), BigDecimal::add);
    }

    public record Item(Long jogoId, String jogoTitulo, String plataforma, BigDecimal precoDiaria,
                       int dias, int quantidade) {
        public Item {
            if (dias < 1 || quantidade < 1) {
                throw new IllegalArgumentException("Dias e quantidade devem ser inteiros positivos.");
            }
        }

        public BigDecimal subtotal() {
            return precoDiaria.multiply(BigDecimal.valueOf(dias)).multiply(BigDecimal.valueOf(quantidade));
        }
    }
}
