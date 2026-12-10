package br.edu.ifma.locadora.dominio;

final class Texto {
    private Texto() {
    }

    static String obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank() || valor.strip().length() > 160) {
            throw new IllegalArgumentException(campo + " deve ter entre 1 e 160 caracteres.");
        }
        return valor.strip();
    }
}
