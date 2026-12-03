# ADR-001 — Evolução da integração de parceiros

**Status:** exercício proposto  
**Contexto:** `PartnerIntegrationService` chama gateways síncronos e sofre com timeout e acoplamento.  
**Decisão a produzir:** migrar para eventos Kafka com outbox, consumidores idempotentes, DLQ e observabilidade.  
**Alternativas:** manter REST com circuit breaker; fila gerenciada; migração híbrida.  
**Critérios:** p95, taxa de falhas, atraso de propagação, duplicatas e custo operacional.
