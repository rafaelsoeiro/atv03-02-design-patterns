package br.edu.ifma.locadora.dominio;

import java.util.Locale;

public record Plataforma(Long id, String nome) {
    public Plataforma {
        nome = Texto.obrigatorio(nome, "Plataforma");
    }

    static String chaveDoNome(String nome) {
        return nome.toLowerCase(Locale.ROOT);
    }
}
