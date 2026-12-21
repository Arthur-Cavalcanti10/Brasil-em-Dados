// Abas do site: cada aba reúne os indicadores (pelo `codigo` da API) de um assunto.
// Indicador novo que não estiver aqui aparece na aba "Outros".
export const ABAS = [
  { id: 'populacao', nome: 'População', codigos: ['populacao'] },
  { id: 'area', nome: 'Área territorial', codigos: ['area'] },
  { id: 'densidade', nome: 'Densidade demográfica', codigos: ['densidade'] },
  { id: 'educacao', nome: 'Educação', codigos: ['alfabetizacao', 'analfabetismo'] },
  { id: 'saude', nome: 'Saúde', codigos: ['mortalidade_infantil', 'expectativa_vida'] },
  { id: 'fome', nome: 'Fome', codigos: ['inseguranca_alimentar', 'inseguranca_grave'] },
]

const OUTROS = { id: 'outros', nome: 'Outros', codigos: [] }

// Devolve só as abas que têm algum indicador no banco, já com a lista deles.
export function abasDisponiveis(indicadores = []) {
  const conhecidos = new Set(ABAS.flatMap((a) => a.codigos))
  const abas = ABAS.map((a) => ({ ...a, indicadores: indicadores.filter((i) => a.codigos.includes(i.codigo)) }))
  const outros = indicadores.filter((i) => !conhecidos.has(i.codigo))
  if (outros.length) abas.push({ ...OUTROS, indicadores: outros })
  return abas.filter((a) => a.indicadores.length > 0)
}
