# Challenge 05 — Resiliência de integração externa

## Objetivo

Comparar, lado a lado, uma implementação de integração síncrona e frágil (v1,
sem apoio de IA) com uma implementação resiliente (v2, com apoio de IA),
usando a mesma interface (`PartnerIntegration`) e os mesmos testes de
contrato.

## Contexto

O pacote simula a integração com um parceiro externo (ex.: envio de lead) via
chamada síncrona. As duas implementações compartilham os mesmos gateways
(`LeadIntegrationGateway`, `NotificationGateway`); a aplicação real só
registra a v2 como bean Spring (`@Service`), então o comportamento frágil
nunca roda em produção — ele existe apenas para leitura e comparação em
teste.

- `PartnerIntegration` — contrato: `integrate(lead)`.
- `FragilePartnerIntegration` — **v1**, não é bean Spring.
- `ResilientPartnerIntegration` — **v2**, bean real usado pela aplicação.

## Diagnóstico (causa raiz)

A v1 depende de uma única chamada síncrona ao parceiro (`leadGateway.send`).
Qualquer falha transitória (timeout de rede, indisponibilidade momentânea)
propaga a exceção direto para o chamador, sem nenhuma tentativa de
recuperação — e como a notificação só é disparada *depois* da chamada ao
parceiro, ela nunca acontece quando há falha. O acoplamento forte entre os
dois gateways e a ausência de resiliência tornam o sistema frágil a
instabilidades externas que estão fora do seu controle.

## ADR — Retry com limite de tentativas e fallback seguro

- **Contexto**: falhas transitórias em integrações externas são esperadas e
  não devem derrubar o fluxo inteiro nem impedir a notificação ao usuário.
- **Decisão**: `ResilientPartnerIntegration` tenta a chamada ao parceiro até
  3 vezes; se todas falharem, aciona um fallback que notifica o usuário sobre
  a falha (em vez de propagar a exceção) e retorna uma resposta identificável
  (`PARTNER_INTEGRATION_FAILED_QUEUED_FOR_RETRY`).
- **Consequências**: falhas transitórias (ex.: 1 ou 2 tentativas com erro)
  são absorvidas automaticamente; falhas definitivas não quebram o chamador e
  garantem notificação; o custo é uma latência maior em cenários de falha
  (até 3 tentativas) — em produção, isso evoluiria para backoff exponencial,
  circuit breaker e fila de retry assíncrona.

## Métricas comparativas

| Indicador                                         | v1 (sem IA)              | v2 (com IA)                                  |
|----------------------------------------------------|--------------------------|-----------------------------------------------|
| Falha transitória (1-2 tentativas com erro)         | Exceção propagada        | Recuperada automaticamente                    |
| Falha definitiva (todas as tentativas falham)       | Exceção propagada        | Fallback, sem exceção                         |
| Notificação em caso de falha                        | Nunca disparada          | Sempre disparada (sucesso ou fallback)        |
| Tentativas antes de desistir                        | 1                        | 3                                              |

## Evidência: testes v1 e v2

- `PartnerIntegrationV1Test` prova que uma falha transitória do parceiro
  propaga exceção para o chamador e a notificação nunca é disparada na v1.
- `PartnerIntegrationV2Test` roda o mesmo cenário contra a v2, provando
  recuperação automática em falhas transitórias e notificação garantida
  mesmo em falha definitiva.

Execute `mvn test -Dtest=PartnerIntegrationV1Test,PartnerIntegrationV2Test`
para comparar os dois comportamentos.

## Instruções

1. Examine `FragilePartnerIntegration` (v1) e `ResilientPartnerIntegration` (v2).
2. Rode os dois conjuntos de teste e compare os indicadores.
3. Peça ao Copilot uma proposta de evolução para comunicação assíncrona
   (fila, circuit breaker, backoff exponencial) e discuta os trade-offs entre
   simplicidade, latência e robustez.
