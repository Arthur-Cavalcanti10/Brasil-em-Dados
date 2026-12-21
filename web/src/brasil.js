// Numeros do Brasil inteiro, calculados a partir dos 27 estados (a API ainda nao tem um nivel "pais").
// - populacao e area: soma; densidade: populacao total / area total.
// - taxas (alfabetizacao, fome, mortalidade...): media dos estados ponderada pela populacao (aproximada).
export function resumoBrasil(mapas) {
  const porCodigo = Object.fromEntries(mapas.map((m) => [m.indicador.codigo, m]))
  const populacao = new Map((porCodigo.populacao?.itens ?? []).map((i) => [i.idLocalidade, Number(i.valor)]))
  const soma = (m) => m.itens.reduce((t, i) => t + Number(i.valor), 0)

  return mapas.map((m) => {
    const codigo = m.indicador.codigo
    let valor = null
    let aproximado = false
    if (codigo === 'populacao' || codigo === 'area') {
      valor = soma(m)
    } else if (codigo === 'densidade' && porCodigo.populacao && porCodigo.area) {
      valor = soma(porCodigo.populacao) / soma(porCodigo.area)
    } else {
      let pesos = 0
      let total = 0
      m.itens.forEach((i) => {
        const peso = populacao.get(i.idLocalidade)
        if (peso) {
          pesos += peso
          total += Number(i.valor) * peso
        }
      })
      valor = pesos ? total / pesos : null
      aproximado = true
    }
    return { indicador: m.indicador, pontos: valor === null ? [] : [{ ano: m.ano, valor }], aproximado }
  })
}
