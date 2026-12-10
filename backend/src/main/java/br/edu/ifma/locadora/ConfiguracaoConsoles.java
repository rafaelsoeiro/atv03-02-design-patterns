package br.edu.ifma.locadora;

import br.edu.ifma.locadora.aplicacao.OperacoesConsoles;
import br.edu.ifma.locadora.aplicacao.RepositorioDeCliente;
import br.edu.ifma.locadora.aplicacao.RepositorioDeConsoles;
import br.edu.ifma.locadora.aplicacao.ServicoConsoles;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ConfiguracaoConsoles {
    @Bean
    OperacoesConsoles operacoesConsoles(RepositorioDeConsoles consoles, RepositorioDeCliente clientes) {
        return new ServicoConsoles(consoles, clientes);
    }
}
