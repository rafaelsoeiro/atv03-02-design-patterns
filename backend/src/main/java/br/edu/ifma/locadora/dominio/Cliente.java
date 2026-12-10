package br.edu.ifma.locadora.dominio;

public record Cliente(Long id, String nome, String email, String telefone) {
    public Cliente {
        nome = Texto.obrigatorio(nome, "Nome do cliente");
        email = Texto.obrigatorio(email, "E-mail");
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Informe um e-mail válido.");
        }
        telefone = Texto.obrigatorio(telefone, "Telefone");
    }
}
