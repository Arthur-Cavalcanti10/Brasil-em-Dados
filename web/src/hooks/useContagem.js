import { useEffect, useState } from 'react'

const reduzido = () => window.matchMedia?.('(prefers-reduced-motion: reduce)').matches

// Anima um numero de 0 ate `alvo`. Com "reduzir movimento" ativo, mostra o valor direto.
export function useContagem(alvo, duracao = 900) {
  const [valor, setValor] = useState(reduzido() ? alvo : 0)
  useEffect(() => {
    if (alvo === null || alvo === undefined || reduzido()) {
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
