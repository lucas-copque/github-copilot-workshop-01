# Challenge 03 — Testes de simulação financeira

## Objetivo

Exercitar geração de testes automatizados com foco em qualidade, parametrização e validação de regras financeiras.

## Contexto

A classe `FinancingSimulationService` contém regras de simulação de financiamento. O desafio é criar testes que cubram sucesso, taxas, renda, valores inválidos e exceções.

## Dinâmica aplicada

- o time revisa a regra de negócio em `FinancingRules` e o serviço;
- cada participante propõe casos de teste;
- o Copilot é usado para gerar JUnit 5, testes parametrizados e cenários de borda;
- a sala valida se os testes refletem comportamento real e casos de falha.

## Instruções

1. Leia `FinancingRules` e `FinancingSimulationService`.
2. Liste casos de teste esperados: valores positivos, zero, negativos, margens de renda e exceções.
3. Solicite ao Copilot um conjunto de testes parametrizados com nomeação clara.
4. Verifique se a cobertura cobre regras de limite e comportamento de erro.

## Resultados esperados

- suíte de testes com cenários explícitos;
- melhor proteção contra regressões;
- entendimento claro da regra de renda x parcela;
- maior confiança no comportamento financeiro.
