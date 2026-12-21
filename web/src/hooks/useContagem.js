import { useEffect, useState } from 'react'


// Anima um numero de 0 ate `alvo` (faz parte da entrada do painel do estado, que o usuario aciona ao clicar).
export function useContagem(alvo, duracao = 900) {
  const [valor, setValor] = useState(0)
  useEffect(() => {
    if (alvo === null || alvo === undefined) {
      setValor(alvo)
      return undefined
    }
    let quadro
    const inicio = performance.now()
    const passo = (agora) => {
      const t = Math.min(1, (agora - inicio) / duracao)
      setValor(alvo * (1 - Math.pow(1 - t, 3)))
      if (t < 1) quadro = requestAnimationFrame(passo)
    }
    quadro = requestAnimationFrame(passo)
    return () => cancelAnimationFrame(quadro)
  }, [alvo, duracao])
  return valor
}
