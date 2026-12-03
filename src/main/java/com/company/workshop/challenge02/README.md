# Challenge 02 — CRUD de leads e evolução de API

## Objetivo

Introduzir o uso de Copilot para evoluir um fluxo de criação, listagem e atualização de entidade de negócio com persistência e validação.

## Contexto

O pacote `challenge02` representa um processo de prospecção de clientes em que `Lead` precisa ser cadastrado, consultado e atualizado. A estrutura inicial é simples e foi pensada para ser evoluída com instruções de IA.

## Dinâmica aplicada

- o time revisa a API e as entidades;
- os participantes pedem ao Copilot melhorias em DTO, validações, status e regras de negócio;
- a sessão discute qualidade da mensagem de erro, casos de conflito e tratamento de domínio.

## Instruções

1. Revise `LeadEntity`, `LeadDTO`, `LeadService` e `LeadController`.
2. Identifique pontos que podem receber validação e regras mais explícitas.
3. Peça ao Copilot uma melhoria para:
   - evitar e-mails duplicados;
   - validar transição de status;
   - melhorar nomes e documentação da API;
   - reforçar consistência do contrato de entrada e saída.
4. Compare a solução proposta com o comportamento atual.

## Resultados esperados

- API mais consistente e clara para consumo;
- regras de negócio mais explícitas;
- melhor tratamento de erro e validadores;
- estrutura de entidade/DTO mais fácil de evoluir.
