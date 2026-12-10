import { useEffect, useState } from 'react';

export default function Consoles({ api, moeda, clientes }) {
  const [consoles, setConsoles] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [erroCatalogo, setErroCatalogo] = useState('');
  const [cadastro, setCadastro] = useState({});
  const [utilizacao, setUtilizacao] = useState({});

  useEffect(() => {
    let ativo = true;
    api('consoles')
      .then((lista) => { if (ativo) setConsoles(lista); })
      .catch((erro) => { if (ativo) setErroCatalogo(erro.message); })
      .finally(() => { if (ativo) setCarregando(false); });
    return () => { ativo = false; };
  }, [api]);

  async function cadastrar(evento) {
    evento.preventDefault();
    const formulario = evento.currentTarget;
    const dados = new FormData(formulario);
    setCadastro({ pendente: true });
    try {
      const consoleNovo = await api('consoles', {
        nome: dados.get('nome'),
        precoHora: Number(dados.get('precoHora')),
        acessorios: dados.get('acessorios').split(',').map((nome) => nome.trim()).filter(Boolean),
      });
      setConsoles((atuais) => [...atuais, consoleNovo]);
      formulario.reset();
      setCadastro({ mensagem: 'Console cadastrado.' });
    } catch (erro) {
      setCadastro({ erro: erro.message });
    }
  }

  async function registrar(evento) {
    evento.preventDefault();
    const formulario = evento.currentTarget;
    const dados = new FormData(formulario);
    setUtilizacao({ pendente: true });
    try {
      const resultado = await api('consoles/utilizacoes', {
        clienteId: Number(dados.get('clienteId')),
        consoleId: Number(dados.get('consoleId')),
        inicio: dados.get('inicio'),
        fim: dados.get('fim'),
      });
      formulario.reset();
      setUtilizacao({ resultado });
    } catch (erro) {
      setUtilizacao({ erro: erro.message });
    }
  }

  return (
    <section className="consoles" aria-labelledby="consoles-titulo">
      <h2 id="consoles-titulo">Consoles</h2>
      {carregando && <p role="status">Carregando consoles…</p>}
      {erroCatalogo && <p className="erro" role="alert">Não foi possível carregar os consoles. {erroCatalogo}</p>}
      {!carregando && !erroCatalogo && consoles.length === 0 && <p>Nenhum console cadastrado.</p>}
      <div className="catalogo">
        {consoles.map((opcao) => (
          <article className="jogo" key={opcao.id}>
            <h3>{opcao.nome}</h3>
            <p>{moeda.format(opcao.precoHora)} por hora ou fração</p>
            {opcao.acessorios.length > 0 && <p>Acessórios: {opcao.acessorios.join(', ')}</p>}
          </article>
        ))}
      </div>
      <div className="painel">
        <section className="cartao" aria-labelledby="cadastro-console-titulo">
          <h3 id="cadastro-console-titulo">Cadastrar console</h3>
          <form onSubmit={cadastrar}>
            <label>Nome<input name="nome" maxLength={160} required /></label>
            <label>Preço por hora (R$)
              <input name="precoHora" type="number" min="0.01" max="99999999.99" step="0.01" required />
            </label>
            <label>Acessórios (separados por vírgula)<input name="acessorios" /></label>
            <button disabled={cadastro.pendente}>{cadastro.pendente ? 'Cadastrando…' : 'Cadastrar console'}</button>
          </form>
          {cadastro.mensagem && <p role="status">{cadastro.mensagem}</p>}
          {cadastro.erro && <p className="erro" role="alert">{cadastro.erro}</p>}
        </section>
        <section className="cartao" aria-labelledby="utilizacao-titulo">
          <h3 id="utilizacao-titulo">Registrar uso de console</h3>
          <form onSubmit={registrar}>
            <label>Cliente
              <select name="clienteId" required>
                <option value="">Selecione um cliente</option>
                {clientes.map((cliente) => <option key={cliente.id} value={cliente.id}>{cliente.nome} ({cliente.email})</option>)}
              </select>
            </label>
            <label>Console
              <select name="consoleId" required>
                <option value="">Selecione um console</option>
                {consoles.map((opcao) => <option key={opcao.id} value={opcao.id}>{opcao.nome}</option>)}
              </select>
            </label>
            <div className="campos">
              <label>Início<input name="inicio" type="datetime-local" required /></label>
              <label>Fim<input name="fim" type="datetime-local" required /></label>
            </div>
            <button disabled={utilizacao.pendente || !clientes.length || !consoles.length}>
              {utilizacao.pendente ? 'Registrando…' : 'Registrar uso'}
            </button>
          </form>
          {utilizacao.resultado && (
            <p role="status">
              Uso registrado. Horas cobradas {utilizacao.resultado.horasCobradas}. Total {moeda.format(utilizacao.resultado.custo)}.
            </p>
          )}
          {utilizacao.erro && <p className="erro" role="alert">{utilizacao.erro}</p>}
        </section>
      </div>
    </section>
  );
}
