# Challenge 07 — Busca, dados e otimização

## Objetivo

Exercitar identificação de problemas de consulta e performance em camadas de acesso a dados e endpoints simples.

## Contexto

`VehicleService` e `VehicleRepository` representam um cenário em que busca e listagem precisam ser revisadas para melhorar clareza e eficiência.

## Dinâmica aplicada

- o grupo inspeciona a busca por `owner` e a consulta de detalhes;
- o Copilot é solicitado a sugerir melhorias de API, filtros e performance;
- a sala debate a diferença entre solução funcional e solução escalável.

## Instruções

1. Revise `VehicleController`, `VehicleService`, `VehicleRepository` e `VehicleDetailRepository`.
2. Identifique operações excessivamente ineficientes ou ambíguas.
3. Peça ao Copilot uma proposta de melhoria com foco em filtragem, clareza e custo computacional.
4. Discuta como a solução impacta o futuro do sistema.

## Resultados esperados

- consulta mais segura e compreensível;
- melhor separação entre operações simples e detalhadas;
- maior atenção a custo e comportamento de leitura;
- visão mais prática de otimização incremental.
