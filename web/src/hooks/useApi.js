import { useEffect, useState } from 'react'

// Executa uma chamada a API e devolve { data, erro, carregando }.
// Passe null em `chamada` para nao buscar nada (ex.: enquanto falta um id).
// Respostas antigas sao descartadas se os parametros mudarem no meio do caminho.
export function useApi(chamada, deps) {
  const [estado, setEstado] = useState({ data: null, erro: null, carregando: Boolean(chamada) })

  useEffect(() => {
    if (!chamada) {
      setEstado({ data: null, erro: null, carregando: false })
      return undefined
    }
    let ativo = true
    setEstado((anterior) => ({ ...anterior, erro: null, carregando: true }))
    chamada()
      .then((data) => ativo && setEstado({ data, erro: null, carregando: false }))
      .catch((erro) => ativo && setEstado({ data: null, erro, carregando: false }))
    return () => {
      ativo = false
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, deps)

  return estado
}
