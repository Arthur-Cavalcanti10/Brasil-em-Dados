# Front básico — Brasil em Dados

Vite + React. Serve só para testar os endpoints da API (mapa, ranking, perfil) e ver o JSON cru de cada resposta.

Requisitos: Node 20.19+ ou 22.12+, e a API rodando em http://localhost:8080.

```
cd web
npm install
npm run dev
```

Abra http://localhost:5173 (a porta é a que o CORS da API libera).

Outra API (ex.: em produção): crie `web/.env.local` com `VITE_API_URL=https://sua-api`.

Créditos: a geometria do mapa vem de [@svg-maps/brazil](https://www.npmjs.com/package/@svg-maps/brazil) (licença CC BY 4.0).
