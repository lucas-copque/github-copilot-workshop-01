# Challenge 08 — Pagamentos e idempotência

## Objetivo

Trabalhar com cenários de falha de concorrência e necessidade de idempotência em integrações e transações financeiras.

## Contexto

O pacote `challenge08` simula um fluxo de pagamento em que duas requisições podem passar antes do salvamento, gerando risco de duplicação. O desafio é identificar o problema e propor correções com o apoio do Copilot.

## Dinâmica aplicada

- o grupo revisa o fluxo de `PaymentService`;
- a discussão foca em concorrência, idempotência e consistência de dados;
- o Copilot é usado para propor melhorias sem alterar a intenção educacional do exemplo.

## Instruções

1. Analise `PaymentService`, `PaymentRepository` e `PaymentEntity`.
2. Identifique onde a ausência de controle de duplicidade gera risco.
3. Solicite ao Copilot uma correção com foco em segurança de processamento e consistência.
4. Compare a solução com as práticas de sistemas de pagamento reais.

## Resultados esperados

- entendimento de concorrência e idempotência;
- melhor controle de duplicidade de transações;
- maior consciência sobre riscos em integrações financeiras;
- visão mais robusta de design de serviços transacionais.
