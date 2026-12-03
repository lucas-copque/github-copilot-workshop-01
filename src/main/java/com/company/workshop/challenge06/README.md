# Challenge 06 — Bug hunting e robustez em coleções

## Objetivo

Treinar análise de código com foco em falhas conceituais, como NPE, iteração insegura e manipulação inadequada de listas.

## Contexto

O serviço de endereços simula um problema clássico de manipulação de mapas e coleções. Os bugs são intencionais e servem para discutir diagnóstico e correção sem alterar a proposta didática.

## Dinâmica aplicada

- o time revisa as operações de leitura, remoção e normalização;
- o Copilot é usado para encontrar e corrigir problemas;
- a sala valida se a solução preserva intenção funcional sem introduzir regressões.

## Instruções

1. Leia `AddressBookService`, `AddressController` e `Address`.
2. Identifique falhas em `findByCity`, `removeCity` e `normalize`.
3. Solicite ao Copilot uma correção com foco em robustez e clareza.
4. Reflita sobre como esses erros aparecem em sistemas reais.

## Resultados esperados

- código com menos riscos de NullPointerException;
- operações de remoção mais seguras;
- melhor leitura e manutenção da estrutura de dados;
- consciência sobre bugs comuns em processamento de coleções.
