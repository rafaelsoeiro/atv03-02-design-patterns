package br.edu.ifma.locadora.adaptador.persistencia;

import br.edu.ifma.locadora.dominio.Console;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "consoles")
class ConsoleEntidade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String nome;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precoHora;

    @ElementCollection
    @CollectionTable(name = "acessorios_dos_consoles", joinColumns = @JoinColumn(name = "console_id"))
    @OrderColumn(name = "ordem")
    @Column(name = "nome", nullable = false, length = 160)
    private List<String> acessorios = new ArrayList<>();

    protected ConsoleEntidade() {
    }

    ConsoleEntidade(Console console) {
        nome = console.nome();
        precoHora = console.precoHora();
        acessorios.addAll(console.acessorios());
    }

    Console paraDominio() {
        return new Console(id, nome, precoHora, acessorios);
    }
}
