package br.edu.ifma.locadora.aplicacao;

import br.edu.ifma.locadora.dominio.Jogo;
import java.util.List;
import java.util.Optional;

public interface RepositorioDeJogo {
    List<Jogo> listarJogos();
    Optional<Jogo> buscarJogo(long id);
    Jogo salvarJogo(Jogo jogo);

}
