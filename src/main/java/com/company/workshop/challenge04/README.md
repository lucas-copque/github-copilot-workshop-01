# Challenge 04 — Refatoração e arquitetura

## Objetivo

Transformar uma classe monolítica em uma solução mais organizada, com foco em clareza, extensibilidade e princípios de design.

## Contexto

`CustomerProcessor` acumula validação, cálculo, regras de loja e decisão de aprovação em um único ponto. O exercício é refatorar esse código sem mudar o comportamento original.

## Dinâmica aplicada

- o grupo identifica responsabilidades misturadas;
- o Copilot é solicitado a propor refatorações com foco em Strategy, Factory e Open/Closed Principle;
- a equipe compara a solução proposta com a lógica inicial e valida preservação dos retornos esperados.

## Instruções

1. Revise `CustomerProcessor`, `CommissionCalculator` e `StoreRuleEngine`.
2. Identifique responsabilidades que podem ser isoladas.
3. Solicite uma refatoração para reduzir a complexidade e eliminar duplicação.
4. Verifique se os rótulos de retorno e as regras de aprovação continuam iguais.

## Resultados esperados

- menor acoplamento entre regra de negócio e processamento;
- maior facilidade de extensão para novos canais ou regras;
- código mais fácil de testar e evoluir;
- melhor separação de responsabilidades.
