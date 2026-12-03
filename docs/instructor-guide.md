# Instructor Guide

## Preparação

Execute `mvn clean verify`, suba a aplicação e abra o Swagger. Mostre primeiro o comportamento, depois peça ao Copilot que explique antes de editar. Incentive prompts com contexto, restrições, critérios de aceite e formato de saída.

## Soluções esperadas

1. **Prompt engineering (20 min):** regras nomeadas e testes para `CustomerService`.
2. **Feature (20 min):** validação, exceção de domínio, mapper e contrato OpenAPI para leads.
3. **Testes (25 min):** JUnit 5, Mockito, parametrização, limites e exceções em financiamento.
4. **Legacy (20 min):** Strategy/Factory, composição e separação de responsabilidades.
5. **Review (15 min):** remover segredo, não logar senha, hash, DTO seguro e autenticação real.
6. **Bugs (15 min):** null-safety, iterador, cópia defensiva e tratamento global.
7. **Performance (20 min):** paginação, projection, JOIN FETCH, cache mensurável.
8. **Incidente (15 min):** chave idempotente, constraint única, transação e lock.
9. **ADR (15 min):** timeout, retry com backoff, circuit breaker e migração assíncrona.
10. **War room (20 min):** priorização por impacto, evidências, plano de contenção e relatório executivo.

## Perguntas para discussão

Qual evidência o prompt forneceu? O teste falha pelo motivo certo? A correção reduz risco ou apenas silencia o sintoma? Como medir a melhoria? O que deve ser rollout, feature flag ou rollback?
