package br.edu.ifma.locadora.adaptador.persistencia;

import br.edu.ifma.locadora.dominio.Jogo;
import br.edu.ifma.locadora.dominio.JogoPlataforma;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "jogos")
class JogoEntidade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String titulo;

    @ElementCollection
    @CollectionTable(name = "plataformas_dos_jogos", joinColumns = @JoinColumn(name = "jogo_id"))
    @OrderColumn(name = "ordem")
    private List<OfertaEmbeddable> plataformas = new ArrayList<>();

    protected JogoEntidade() {
    }

    JogoEntidade(String titulo) {
        this.titulo = titulo;
    }

    void adicionarOferta(PlataformaEntidade plataforma, BigDecimal precoDiaria) {
        plataformas.add(new OfertaEmbeddable(plataforma, precoDiaria));
    }

    Jogo paraDominio() {
        return new Jogo(id, titulo, plataformas.stream().map(OfertaEmbeddable::paraDominio).toList());
    }

    @Embeddable
    static class OfertaEmbeddable {
        @ManyToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(name = "plataforma_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_oferta_plataforma"))
        private PlataformaEntidade plataforma;

        @Column(nullable = false, precision = 10, scale = 2)
        private BigDecimal precoDiaria;

        protected OfertaEmbeddable() {
        }

        OfertaEmbeddable(PlataformaEntidade plataforma, BigDecimal precoDiaria) {
            this.plataforma = plataforma;
            this.precoDiaria = precoDiaria;
        }

        JogoPlataforma paraDominio() {
            return new JogoPlataforma(plataforma.paraDominio(), precoDiaria);
        }
    }
}
