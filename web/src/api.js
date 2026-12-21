// Unico lugar que fala com a API. O endereco vem de VITE_API_URL (veja web/README.md);
// sem ela, usa a API local.
export const API_URL = (import.meta.env.VITE_API_URL ?? 'http://localhost:8080').replace(/\/$/, '')

export class ApiError extends Error {
  constructor(mensagem, status) {
    super(mensagem)
    this.status = status
  }
}

async function get(caminho, params = {}) {
  const url = new URL(API_URL + caminho)
  Object.entries(params).forEach(([chave, valor]) => {
    if (valor !== undefined && valor !== null && valor !== '') url.searchParams.set(chave, valor)
  })

  let resposta
  try {
    resposta = await fetch(url)
  } catch {
    throw new ApiError(
      `Sem resposta da API em ${API_URL}. Ela esta rodando? (Um bloqueio de CORS tambem aparece assim.)`,
      0,
    )
  }

  if (!resposta.ok) {
    let mensagem = `Erro ${resposta.status} ao chamar ${url.pathname}`
    try {
      const corpo = await resposta.json()
      if (corpo.mensagem) mensagem = corpo.mensagem
    } catch {
      // resposta sem JSON: mantem a mensagem padrao
    }
    throw new ApiError(mensagem, resposta.status)
  }
  return resposta.json()
}

export const listarIndicadores = () => get('/indicadores')
export const ranking = (id, { ano, nivel = 'uf', regiao, limite = 10 } = {}) =>
  get(`/indicadores/${id}/ranking`, { ano, nivel, regiao, limite })
export const mapa = (id, { ano, nivel = 'uf' } = {}) => get(`/mapa/${id}`, { ano, nivel })
export const perfil = (idLocalidade) => get(`/localidades/${idLocalidade}/perfil`)
export const listarLocalidades = ({ nivel = 'uf', regiao } = {}) =>
  get('/localidades', { nivel, regiao })
export const comparar = (ids, indicador) => get('/comparar', { ids: ids.join(','), indicador })
