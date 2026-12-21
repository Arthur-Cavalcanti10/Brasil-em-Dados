// Formata um valor conforme a unidade do indicador ("hab.", "km²", "hab./km²", "%", "‰", "anos").
const UNIDADES_COM_DECIMAL = ['%', '‰', 'anos']

export function formatarValor(valor, unidade = '') {
  if (valor === null || valor === undefined) return '-'
  const casas = unidade.includes('/') || UNIDADES_COM_DECIMAL.includes(unidade) ? 1 : 0
  const numero = Number(valor).toLocaleString('pt-BR', {
    minimumFractionDigits: casas,
    maximumFractionDigits: casas,
  })
  if (unidade === '%' || unidade === '‰') return `${numero}${unidade}`
  return unidade ? `${numero} ${unidade}` : numero
}
