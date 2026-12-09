// Formata um valor conforme a unidade do indicador ("hab.", "km²", "hab./km²").
export function formatarValor(valor, unidade = '') {
  if (valor === null || valor === undefined) return '-'
  const casas = unidade.includes('/') ? 1 : 0
  const numero = Number(valor).toLocaleString('pt-BR', {
    minimumFractionDigits: casas,
    maximumFractionDigits: casas,
  })
  return unidade ? `${numero} ${unidade}` : numero
}
