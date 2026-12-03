# Challenge 09 — Integrações e ADR

## Objetivo

Discutir a relação entre acoplamento, resiliência e arquitetura de integração, usando uma visão de arquitetura de decisão (ADR).

## Contexto

A integração com parceiro é implementada de forma síncrona e acoplada. O pacote `challenge09` serve como base para discutir timeout, dependência e necessidade de adaptar o fluxo para maior resiliência.

## Dinâmica aplicada

- o time revisa `PartnerIntegrationService` e os gateways;
- o Copilot é solicitado a sugerir alternativas de desenho e comunicação assíncrona;
- a sala explora trade-offs entre simplicidade, latência e robustez.

## Instruções

1. Examine os gateways e a classe principal de integração.
2. Identifique riscos de timeout, baixa resiliência e dependência forte.
3. Peça ao Copilot uma proposta de ADR e uma arquitetura mais resiliente.
4. Discuta como essa mudança impacta observabilidade, operação e manutenção.

## Resultados esperados

- melhor visão de acoplamento e resiliência;
- proposta clara de evolução arquitetural;
- leitura crítica de trade-offs em integração distribuída;
- base para decisão técnica documentada.
