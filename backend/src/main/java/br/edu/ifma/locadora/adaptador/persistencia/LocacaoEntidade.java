package br.edu.ifma.locadora.adaptador.persistencia;

import br.edu.ifma.locadora.dominio.Locacao;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "locacoes")
class LocacaoEntidade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long clienteId;

    @Column(nullable = false, length = 160)
    private String clienteNome;

    @Column(nullable = false)
    private LocalDate data;

    @ElementCollection
    @CollectionTable(name = "itens_das_locacoes", joinColumns = @JoinColumn(name = "locacao_id"))
    @OrderColumn(name = "ordem")
    private List<ItemEmbeddable> itens = new ArrayList<>();

    protected LocacaoEntidade() {
    }

    LocacaoEntidade(Locacao locacao) {
        clienteId = locacao.clienteId();
        clienteNome = locacao.clienteNome();
        data = locacao.data();
        locacao.itens().forEach(this::adicionar);
    }

    void adicionar(Locacao.Item item) {
        itens.add(new ItemEmbeddable(item));
    }

    Locacao paraDominio() {
        return new Locacao(id, clienteId, clienteNome, data, itens.stream().map(ItemEmbeddable::paraDominio).toList());
    }

    @Embeddable
    static class ItemEmbeddable {
        @Column(nullable = false)
        private Long jogoId;

        @Column(nullable = false, length = 160)
        private String jogoTitulo;

        @Column(nullable = false, length = 160)
        private String plataforma;

        @Column(nullable = false, precision = 10, scale = 2)
        private BigDecimal precoDiaria;

        @Column(nullable = false)
        private int dias;

        @Column(nullable = false)
        private int quantidade;

        protected ItemEmbeddable() {
        }

        ItemEmbeddable(Locacao.Item item) {
            jogoId = item.jogoId();
            jogoTitulo = item.jogoTitulo();
            plataforma = item.plataforma();
            precoDiaria = item.precoDiaria();
            dias = item.dias();
            quantidade = item.quantidade();
        }

        Locacao.Item paraDominio() {
            return new Locacao.Item(jogoId, jogoTitulo, plataforma, precoDiaria, dias, quantidade);
        }
    }
}
