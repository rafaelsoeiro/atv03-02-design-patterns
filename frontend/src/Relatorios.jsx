import { useEffect, useState } from 'react';

function formatarData(data) {
  return data.split('-').reverse().join('/');
}

export default function Relatorios({ api, moeda }) {
  const [versao, setVersao] = useState(0);
  const [consulta, setConsulta] = useState(null);
  const carregando = consulta?.versao !== versao;
  const erro = !carregando && consulta.erro;
  const locacoes = carregando ? [] : consulta.locacoes ?? [];

  useEffect(() => {
    let ativo = true;
    api('locacoes')
      .then((locacoes) => { if (ativo) setConsulta({ versao, locacoes }); })
      .catch((erro) => { if (ativo) setConsulta({ versao, erro: erro.message }); });
    return () => { ativo = false; };
  }, [api, versao]);

  return (
    <section aria-labelledby="relatorios-titulo">
      <div className="cabecalho-relatorio">
        <div>
          <h2 id="relatorios-titulo">Relatórios</h2>
          <p>Histórico de locações registradas</p>
        </div>
        <button type="button" className="secundario" disabled={carregando}
          onClick={() => setVersao((atual) => atual + 1)}>
          Atualizar
        </button>
      </div>
      {carregando && <p role="status">Carregando locações…</p>}
      {erro && <p className="erro" role="alert">Não foi possível carregar as locações. {erro}</p>}
      {!carregando && !erro && locacoes.length === 0 && <p className="cartao" role="status">Nenhuma locação registrada.</p>}
      <div className="relatorio">
        {locacoes.map((locacao) => (
          <article className="cartao" key={locacao.id} aria-labelledby={`locacao-${locacao.id}`}>
            <div className="cabecalho-locacao">
              <div>
                <h3 id={`locacao-${locacao.id}`}>Locação #{locacao.id} · {locacao.clienteNome}</h3>
                <time dateTime={locacao.data}>{formatarData(locacao.data)}</time>
              </div>
              <p>Total <strong>{moeda.format(locacao.total)}</strong></p>
            </div>
            <ul className="itens itens-relatorio" aria-label="Itens da locação">
              {locacao.itens.map((item, indice) => (
                <li key={`${item.jogoId}-${indice}`}>
                  <div>
                    <strong>{item.jogoTitulo}</strong>
                    <small>{item.plataforma} · {item.dias} {item.dias === 1 ? 'dia' : 'dias'} · {item.quantidade} un.</small>
                  </div>
                  <div className="preco-relatorio">
                    <strong>{moeda.format(item.subtotal)}</strong>
                    <small>{moeda.format(item.precoDiaria)} / dia por unidade</small>
                  </div>
                </li>
              ))}
            </ul>
          </article>
        ))}
      </div>
    </section>
  );
}
