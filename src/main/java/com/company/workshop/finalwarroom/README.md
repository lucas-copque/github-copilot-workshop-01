# Final War Room — Simulação de incidente Black Friday

## Objetivo

Simular um ambiente operacional em crise e exercitar diagnóstico, mitigação, comunicação e decisão de engenharia com apoio do Copilot, integrando o que foi praticado nos desafios anteriores.

## Contexto

O pacote `finalwarroom` expõe um cenário dinâmico: `GET /api/war-room/status` combina leads reais marcados como `LOST` (via `LeadRepository`, do `challenge02`) com métricas de carga simuladas (latência e aumento de CPU). O endpoint `POST /api/war-room/simulate-load` gera tráfego artificial que degrada o sistema progressivamente, reproduzindo uma falha em cascata.

Os contadores internos (`totalRequests`, `failedRequests`) não são thread-safe e a lista de eventos não é concorrente — um bug intencional que pode gerar números inconsistentes sob carga simultânea, similar a um problema real de contenção em produção.

## Endpoints disponíveis

- `GET /api/war-room/status` — snapshot atual do incidente (severidade, latência, CPU, % de leads perdidos);
- `POST /api/war-room/simulate-load?requests=50` — gera carga simulada e piora o incidente;
- `POST /api/war-room/mitigate` — aplica uma mitigação e reduz o impacto nas próximas leituras;
- `POST /api/war-room/reset` — reinicia o cenário para uma nova rodada;
- `GET /api/war-room/timeline` — histórico de eventos do incidente.

## Dinâmica aplicada

- o grupo gera carga com `simulate-load` e observa o status degradar em tempo real;
- a equipe usa o Copilot para localizar o problema de concorrência nos contadores;
- os participantes marcam leads como `LOST` (via API do `challenge02`) e observam o impacto direto no snapshot;
- o time discute mitigação, propõe uma correção (ex.: `AtomicLong`, `synchronized`, fila/circuit breaker) e aplica via `mitigate`;
- o time consolida um relatório de pós-incidente com causa raiz, correção e prevenção.

## Instruções

1. Revise `BlackFridayWarRoomService` e `WarRoomController`.
2. Gere carga com `POST /simulate-load?requests=100` e observe o `status` mudar de severidade.
3. Peça ao Copilot para identificar o risco de concorrência nos contadores e na lista de eventos.
4. Solicite uma correção (contadores atômicos, lock ou estrutura concorrente) e um teste que comprove o problema antes da correção.
5. Aplique `mitigate`, compare o snapshot antes/depois e documente a decisão em um ADR.
6. Gere um relatório executivo e uma retrospectiva com base na `timeline`.

## Resultados esperados

- diagnóstico estruturado do incidente, incluindo a causa raiz de concorrência;
- proposta de correção técnica e operacional (ex.: contadores atômicos, circuit breaker, backpressure);
- entendimento de incident response em contexto de alta carga;
- material de apoio para apresentação executiva e retrospectiva.
