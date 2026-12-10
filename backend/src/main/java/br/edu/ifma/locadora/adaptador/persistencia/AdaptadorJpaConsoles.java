package br.edu.ifma.locadora.adaptador.persistencia;

import br.edu.ifma.locadora.aplicacao.RepositorioDeConsoles;
import br.edu.ifma.locadora.dominio.Console;
import br.edu.ifma.locadora.dominio.UtilizacaoConsole;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
class AdaptadorJpaConsoles implements RepositorioDeConsoles {
    private final EntityManager entidade;

    AdaptadorJpaConsoles(EntityManager entidade) {
        this.entidade = entidade;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Console> listarConsoles() {
        return entidade.createQuery("""
                select distinct c from ConsoleEntidade c left join fetch c.acessorios order by c.nome, c.id
                """, ConsoleEntidade.class).getResultList().stream().map(ConsoleEntidade::paraDominio).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Console> buscarConsole(long id) {
        return Optional.ofNullable(entidade.find(ConsoleEntidade.class, id)).map(ConsoleEntidade::paraDominio);
    }

    @Override
    @Transactional
    public Console salvarConsole(Console console) {
        ConsoleEntidade registro = new ConsoleEntidade(console);
        entidade.persist(registro);
        return registro.paraDominio();
    }

    @Override
    @Transactional
    public UtilizacaoConsole salvarUtilizacao(UtilizacaoConsole utilizacao) {
        UtilizacaoConsoleEntidade registro = new UtilizacaoConsoleEntidade(utilizacao);
        entidade.persist(registro);
        return registro.paraDominio();
    }
}
