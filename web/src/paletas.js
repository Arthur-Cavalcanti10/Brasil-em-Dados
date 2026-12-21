// Uma escala de 5 cores por indicador (do mais claro ao mais escuro), escolhida pelo `codigo`
// do indicador na API. Indicador novo sem paleta cai no verde.
const VERDE = ['#E6F2EC', '#B7DCCB', '#6FB99B', '#2A7F63', '#0B5D45']
const AZUL = ['#E8F0F8', '#BDD3EA', '#7FA9D3', '#3C78B0', '#1B4B7E']
const AMBAR = ['#FBF0DC', '#F4D9A0', '#E8B45A', '#C98424', '#8F5A0C']
// Educação (roxo/índigo), fome (vermelho) e saúde (turquesa/rosa).
const INDIGO = ['#ECEBF8', '#C9C6EC', '#9F9ADB', '#6A63BF', '#3F3892']
const ROXO = ['#F3E9F6', '#DDBFE6', '#BE88CE', '#9250A8', '#62287A']
const VERMELHO = ['#FBE9E5', '#F3C1B6', '#E58A78', '#C8503A', '#8E2A18']
const TURQUESA = ['#E3F4F4', '#B3E0E0', '#6CC2C4', '#2A9094', '#0F5F63']
const ROSA = ['#FCE8EF', '#F5BDD0', '#E883A6', '#C94A7A', '#8F2250']

const POR_CODIGO = {
  populacao: VERDE,
  area: AZUL,
  densidade: AMBAR,
  alfabetizacao: INDIGO,
  analfabetismo: ROXO,
  inseguranca_alimentar: VERMELHO,
  inseguranca_grave: VERMELHO,
  expectativa_vida: TURQUESA,
  mortalidade_infantil: ROSA,
}

export const paletaDe = (codigo) => POR_CODIGO[codigo] ?? VERDE
