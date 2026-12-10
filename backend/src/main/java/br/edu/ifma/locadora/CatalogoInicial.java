package br.edu.ifma.locadora;

import br.edu.ifma.locadora.aplicacao.OperacoesLocadora;
import br.edu.ifma.locadora.dominio.JogoPlataforma;
import br.edu.ifma.locadora.dominio.Plataforma;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
class CatalogoInicial implements ApplicationRunner {
    private final OperacoesLocadora locadora;

    CatalogoInicial(OperacoesLocadora locadora) {
        this.locadora = locadora;
    }

    @Override
    public void run(ApplicationArguments argumentos) {
        cadastrarSeAusente("Hades", List.of(oferta("PC", "6.50"), oferta("PlayStation 5", "8.00")));
        cadastrarSeAusente("Stardew Valley", List.of(oferta("PC", "4.00"), oferta("Nintendo Switch", "5.50")));
        cadastrarSeAusente("Minecraft", List.of(oferta("PC", "7.00"), oferta("Xbox Series X", "8.00"), oferta("Nintendo Switch", "8.50")));
        cadastrarSeAusente("Celeste", List.of(oferta("PC", "4.50"), oferta("PlayStation 5", "5.00"), oferta("Nintendo Switch", "5.50")));
        cadastrarSeAusente("Hollow Knight", List.of(oferta("PC", "5.00"), oferta("Xbox Series X", "6.00"), oferta("PlayStation 5", "6.00")));
        cadastrarSeAusente("Forza Horizon 5", List.of(oferta("PC", "9.00"), oferta("Xbox Series X", "10.00")));
        cadastrarSeAusente("Cuphead", List.of(oferta("PC", "5.50"), oferta("Xbox Series X", "6.50"), oferta("Nintendo Switch", "6.50")));
        cadastrarSeAusente("Overcooked 2", List.of(oferta("PC", "5.00"), oferta("PlayStation 5", "6.00"), oferta("Nintendo Switch", "6.50")));
        cadastrarSeAusente("The Witcher 3", List.of(oferta("PC", "7.50"), oferta("PlayStation 5", "9.00"), oferta("Xbox Series X", "9.00")));
        cadastrarSeAusente("Dead Cells", List.of(oferta("PC", "5.00"), oferta("PlayStation 5", "6.00"), oferta("Nintendo Switch", "6.00")));
    }

    private void cadastrarSeAusente(String titulo, List<JogoPlataforma> plataformas) {
        boolean existe = locadora.listarJogos().stream().anyMatch(jogo -> jogo.titulo().equalsIgnoreCase(titulo));
        if (!existe) locadora.cadastrarJogo(titulo, plataformas);
    }

    private static JogoPlataforma oferta(String nome, String preco) {
        return new JogoPlataforma(new Plataforma(null, nome), new BigDecimal(preco));
    }
}
