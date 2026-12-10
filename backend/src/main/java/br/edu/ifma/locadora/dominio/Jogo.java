package br.edu.ifma.locadora.dominio;

import java.util.HashSet;
import java.util.List;

public record Jogo(Long id, String titulo, List<JogoPlataforma> plataformas) {
    public Jogo {
        titulo = Texto.obrigatorio(titulo, "Título");
        if (plataformas == null || plataformas.isEmpty()) {
            throw new IllegalArgumentException("Informe pelo menos uma plataforma.");
        }

        var nomes = new HashSet<String>();
        for (JogoPlataforma plataforma : plataformas) {
            if (plataforma == null || !nomes.add(Plataforma.chaveDoNome(plataforma.plataforma().nome()))) {
                throw new IllegalArgumentException("Informe plataformas válidas e sem duplicatas.");
            }
        }
        plataformas = List.copyOf(plataformas);
    }

    public JogoPlataforma plataforma(String nome) {
        String nomeValidado = Plataforma.chaveDoNome(Texto.obrigatorio(nome, "Plataforma"));
        return plataformas.stream()
                .filter(plataforma -> Plataforma.chaveDoNome(plataforma.plataforma().nome()).equals(nomeValidado))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("O jogo não está disponível nessa plataforma."));
    }
}
