package br.edu.ifma.locadora;

import br.edu.ifma.locadora.aplicacao.RepositorioDeCliente;
import br.edu.ifma.locadora.aplicacao.RepositorioDeJogo;
import br.edu.ifma.locadora.aplicacao.RepositorioDeLocacao;
import br.edu.ifma.locadora.aplicacao.ServicoLocadora;
import br.edu.ifma.locadora.aplicacao.OperacoesLocadora;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class LocadoraApplication {
    public static void main(String[] args) {
        SpringApplication.run(LocadoraApplication.class, args);
    }

    @Bean
    OperacoesLocadora operacoesLocadora(RepositorioDeJogo jogos, RepositorioDeCliente clientes,
                                        RepositorioDeLocacao locacoes) {
        return new ServicoLocadora(jogos, clientes, locacoes);
    }
}
