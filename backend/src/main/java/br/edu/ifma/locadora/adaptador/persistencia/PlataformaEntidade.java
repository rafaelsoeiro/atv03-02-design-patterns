package br.edu.ifma.locadora.adaptador.persistencia;

import br.edu.ifma.locadora.dominio.Plataforma;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "plataformas")
class PlataformaEntidade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String nome;

    protected PlataformaEntidade() {
    }

    Plataforma paraDominio() {
        return new Plataforma(id, nome);
    }
}
