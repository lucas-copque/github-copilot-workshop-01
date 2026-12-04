# Final War Room — Simulação de incidente Black Friday

## Objetivo

Simular um ambiente operacional em crise e exercitar diagnóstico, mitigação, comunicação e decisão de engenharia com apoio do Copilot, integrando o que foi praticado nos desafios anteriores.

## Contexto

O pacote `finalwarroom` expõe um cenário dinâmico: `GET /api/war-room/status` combina leads reais marcados como `LOST` (via `LeadRepository`, mantido neste mesmo pacote) com métricas de carga simuladas (latência e aumento de CPU). O endpoint `POST /api/war-room/simulate-load` gera tráfego artificial que degrada o sistema progressivamente, reproduzindo uma falha em cascata.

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
- os participantes marcam leads como `LOST` (via `POST /api/leads` + `PATCH /api/leads/{id}/status`) e observam o impacto direto no snapshot;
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

## Diagnóstico (causa raiz)

`BlackFridayWarRoomService` é um `@Service` (singleton) e compartilha estado mutável entre todas as threads que atendem requisições HTTP:

```java
private int totalRequests = 0;
private int failedRequests = 0;
private final List<IncidentEvent> timeline = new ArrayList<>();
```

- `totalRequests++` e `failedRequests++` são operações compostas (ler → incrementar → gravar). Sob concorrência, duas threads podem ler o mesmo valor antes de qualquer uma escrever o resultado, perdendo incrementos (*lost update*).
- `ArrayList` não é thread-safe. Chamadas concorrentes a `timeline.add(...)` podem corromper a estrutura interna ou lançar `ConcurrentModificationException` quando há leitura (`timeline()`) e escrita simultâneas.
- Como `isOverloaded()` e `status()` leem os contadores sem nenhuma barreira de memória, não há garantia de visibilidade entre threads.

Esse é o mesmo tipo de problema que costuma estar por trás de sintomas de "CPU alta sob carga": contenção de lock, retries e trabalho duplicado por corrida de dados.

## Plano de correção

1. Substituir `int totalRequests` / `int failedRequests` por `AtomicLong`, usando `incrementAndGet()` (atômico, já retorna o valor pós-incremento).
2. Substituir `ArrayList<IncidentEvent>` por `CopyOnWriteArrayList<IncidentEvent>`, adequada aqui porque as leituras (`timeline()`, relatórios) são muito mais frequentes que as escritas e o volume é limitado por `MAX_SIMULATED_REQUESTS`.
3. Tornar `mitigationApplied` `volatile`, garantindo visibilidade imediata entre threads sem necessidade de lock para um booleano simples.
4. Validar a correção com um teste de concorrência que dispara múltiplas threads simultâneas e confere se `totalRequests` bate exatamente com o número de chamadas realizadas.

**Alternativas descartadas:** `synchronized` em todo o método `simulateLoad` (resolve, mas serializa todas as requisições e reduz o throughput sob carga); mover o estado para um store externo como Redis (desproporcional ao escopo de um processo único em memória).

## ADR-002 — Concorrência nos contadores do War Room

**Status:** proposto (ver testes v1/v2 abaixo para evidência antes/depois)

**Contexto:** `BlackFridayWarRoomService` acumula métricas do incidente em campos `int` e em uma `ArrayList`, acessados concorrentemente por múltiplas threads de requisição HTTP. Sob carga simultânea, incrementos são perdidos e a lista pode sofrer `ConcurrentModificationException`, produzindo métricas e severidade inconsistentes.

**Decisão:** substituir os contadores `int` por `AtomicLong` e a lista de eventos por `CopyOnWriteArrayList`, garantindo atomicidade nos incrementos e segurança de iteração/escrita concorrente sem a necessidade de locks explícitos.

**Critérios de aceite:** o teste de concorrência passa de forma consistente em execuções repetidas; `totalRequests` retornado por `status()` é sempre igual ao número de chamadas efetivas a `simulateLoad`; nenhuma exceção de concorrência é lançada ao consultar `timeline()` durante geração de carga; sem regressão de comportamento funcional (severidade, mitigação e reset).

**Consequências:** a correção não introduz nova dependência e mantém a simplicidade do serviço em memória. Caso a aplicação futuramente escale horizontalmente (múltiplas instâncias), o estado em memória deixa de ser suficiente e uma nova ADR deve avaliar centralizar as métricas (ex.: Redis, banco ou métricas via Micrometer/Prometheus).

## Evidência: testes v1 (bug) e v2 (corrigido)

A correção **não foi aplicada** no `BlackFridayWarRoomService` principal — o bug é mantido intencionalmente para a dinâmica da palestra. A evidência do antes/depois está em dois testes de concorrência:

- `src/test/java/.../finalwarroom/BlackFridayWarRoomServiceV1ConcurrencyTest.java` — roda contra o serviço atual (com o bug) e reproduz o *lost update* sob carga concorrente.
- `src/test/java/.../finalwarroom/fixed/BlackFridayWarRoomServiceV2ConcurrencyTest.java` — roda o mesmo cenário contra `BlackFridayWarRoomServiceFixed` (cópia de referência com `AtomicLong`/`CopyOnWriteArrayList`) e comprova que a contagem fica sempre consistente.

Execute `mvn test -Dtest=BlackFridayWarRoomServiceV1ConcurrencyTest,BlackFridayWarRoomServiceV2ConcurrencyTest` para comparar os dois comportamentos lado a lado.
