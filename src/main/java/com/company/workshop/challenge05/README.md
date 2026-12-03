# Challenge 05 — Autenticação e segurança básica

## Objetivo

Demonstrar como o Copilot pode propor melhorias em autenticação, mas também evidenciar necessidades de revisão crítica em segurança.

## Contexto

O pacote `challenge05` expõe um serviço de autenticação simples com validação por username e password. A lógica é intencionalmente básica e serve para discutir segurança, hashes e boas práticas.

## Dinâmica aplicada

- o grupo revisa a implementação atual de autenticação;
- o Copilot é usado para sugerir melhorias de contrato e segurança;
- a discussão aborda riscos de senha em texto puro, regras de autorização e arquitetura de autenticação.

## Instruções

1. Revise `UserController`, `UserService`, `UserRepository` e `UserEntity`.
2. Identifique fragilidades da implementação atual.
3. Solicite melhorias de qualidade de código e segurança, sem perder o objetivo de demonstração pedagógica.
4. Discuta o que seria necessário para produção.

## Resultados esperados

- maior consciência sobre segurança de autenticação;
- entendimento de pontos críticos em sistemas de login;
- melhor estrutura para evoluir para autenticação robusta;
- discussão sobre limites entre solução didática e solução realista.
