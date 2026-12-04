# Challenge 04 — Concorrência e idempotência em pagamentos

## Objetivo

Comparar, lado a lado, uma implementação de pagamento vulnerável a condição de
corrida (v1, sem apoio de IA) com uma implementação idempotente (v2, com apoio
de IA), usando a mesma interface (`PaymentProcessingService`) e os mesmos
testes de contrato.

## Contexto

O pacote simula um fluxo de pagamento em que duas requisições concorrentes com
o mesmo `externalId` podem gerar cobrança duplicada. As duas implementações
compartilham o mesmo modelo (`PaymentEntity`), repositório (`PaymentRepository`)
e gateway (`PaymentGatewayClient`); a aplicação real só registra a v2 como bean
Spring (`@Service`), então o comportamento vulnerável nunca roda em produção —
ele existe apenas para leitura e comparação em teste.

- `PaymentProcessingService` — contrato: `pay(externalId, amount)`.
- `RacyPaymentService` — **v1**, não é bean Spring.
- `IdempotentPaymentService` — **v2**, implementação registrada como bean Spring.

## Diagnóstico (causa raiz)

A v1 segue o fluxo "ler, decidir, gravar" sem nenhuma exclusão mútua:
`findByExternalId` → `isPresent()` → `charge()` → `save()`. Se duas (ou mais)
requisições com o mesmo `externalId` chegam de forma concorrente, todas podem
executar `findByExternalId` antes de qualquer uma delas ter persistido o
registro — todas veem "não existe" e todas cobram no gateway, quebrando a
garantia de idempotência esperada em sistemas de pagamento.

## ADR — Lock por `externalId`

- **Contexto**: o trecho "ler, decidir, gravar" precisa de exclusão mútua por
  chave de negócio, sem serializar pagamentos de chaves diferentes (o que
  derrubaria a vazão do sistema).
- **Decisão**: `IdempotentPaymentService` mantém um `ConcurrentHashMap<String, Object>`
  de locks por `externalId` (`computeIfAbsent`) e executa o fluxo completo
  dentro de um bloco `synchronized` nesse lock.
- **Consequências**: requisições concorrentes com o **mesmo** `externalId` são
  serializadas (apenas uma cobra); requisições com `externalId` **diferentes**
  continuam executando em paralelo, sem bloqueio global. Em um sistema real
  distribuído (múltiplas instâncias), esse lock em memória não seria
  suficiente — seria necessário um lock distribuído (ex.: chave única no
  banco com constraint, Redis, ou idempotency key no gateway).

## Métricas comparativas

| Indicador                                         | v1 (sem IA)      | v2 (com IA) |
|----------------------------------------------------|------------------|-------------|
| Cobranças para 20 requisições concorrentes, mesmo `externalId` | ≥ 2 (duplicadas) | Exatamente 1 |
| Exclusão mútua por `externalId`                      | Nenhuma          | Lock dedicado |
| Impacto em `externalId` diferentes                   | N/A              | Nenhum (sem bloqueio global) |

## Evidência: testes v1 e v2

- `PaymentProcessingServiceV1ConcurrencyTest` dispara 20 requisições
  concorrentes com o mesmo `externalId` contra a v1 e comprova mais de uma
  cobrança no gateway (quebra de idempotência).
- `PaymentProcessingServiceV2ConcurrencyTest` roda o mesmo cenário contra a
  v2, provando exatamente uma cobrança.

Execute `mvn test -Dtest=PaymentProcessingServiceV1ConcurrencyTest,PaymentProcessingServiceV2ConcurrencyTest`
para comparar os dois comportamentos.

## Instruções

1. Analise `RacyPaymentService` (v1) e `IdempotentPaymentService` (v2).
2. Rode os dois conjuntos de teste e compare o número de cobranças.
3. Discuta com o Copilot como essa correção evoluiria em um sistema
   distribuído com múltiplas instâncias (lock distribuído, idempotency key
   no gateway, constraint única no banco).
