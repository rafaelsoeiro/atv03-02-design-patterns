package br.edu.ifma.locadora.adaptador.persistencia;

import br.edu.ifma.locadora.dominio.Cliente;
import jakarta.persistence.*;

@Entity
@Table(name = "clientes")
class ClienteEntidade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String nome;

    @Column(nullable = false, length = 160)
    private String email;

    @Column(nullable = false, length = 160)
    private String telefone;

    @Column(nullable = false)
    private String senhaHash;

    protected ClienteEntidade() {
    }

    ClienteEntidade(Cliente cliente, String senhaHash) {
        nome = cliente.nome();
        email = cliente.email();
        telefone = cliente.telefone();
        this.senhaHash = senhaHash;
    }

    Cliente paraDominio() {
        return new Cliente(id, nome, email, telefone);
    }
}
