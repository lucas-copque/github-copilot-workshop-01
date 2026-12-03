# Challenge 01 — Prompt Engineering e regras de benefício

## Objetivo

Explorar como bons prompts ajudam a transformar regras de negócio em uma solução mais legível, testável e extensível. O foco está em identificar oportunidades de refatoração, clareza de regras e qualidade do código assistido.

## Contexto

O pacote modela um cenário de relacionamento com cliente em que regras de benefício dependem de nível, gasto anual e atividade. A lógica atual está implementada de forma imperativa e intencionalmente pouco expressiva.

## Dinâmica aplicada

- O instrutor apresenta o problema e o comportamento esperado;
- os participantes escrevem ou refinam prompts para o Copilot;
- a equipe compara a resposta gerada com a versão atual;
- o grupo discute qualidade, legibilidade e manutenção.

## Instruções

1. Analise a classe `CustomerService` e as regras de `CustomerLevel`.
2. Identifique ifs aninhados, regras escondidas e duplicação de lógica.
3. Solicite ao Copilot uma refatoração com guard clauses, enum de benefício e testes unitários.
4. Valide se o comportamento foi preservado e se a solução ficou mais explicativa.

## Resultados esperados

- método de cálculo mais legível;
- regras nomeadas e separadas por intenção;
- menor acoplamento entre decisão e implementação;
- conjunto de testes cobrindo casos principais e bordas.
