# Challenge 03 — Performance de consulta (N+1)

## Objetivo

Comparar, lado a lado, uma implementação com o clássico problema de consulta
N+1 (v1, sem apoio de IA) com uma implementação corrigida (v2, com apoio de
IA), usando a mesma interface (`VehicleQueryService`) e os mesmos testes de
contrato.

## Contexto

O pacote representa busca e detalhamento de veículos. As duas implementações
compartilham o mesmo modelo (`VehicleEntity`) e o mesmo repositório
(`VehicleRepository`); a aplicação real só registra a v2 como bean Spring
(`@Service`), então o comportamento ineficiente nunca roda em produção — ele
existe apenas para leitura e comparação em teste.

- `VehicleQueryService` — contrato: `search(owner)`, `details()`.
- `NPlusOneVehicleQueryService` — **v1**, não é bean Spring.
- `OptimizedVehicleQueryService` — **v2**, implementação registrada como bean Spring.

## Diagnóstico (causa raiz)

`details()` na v1 chama `repository.findAll()` e, para cada item retornado,
executa `repository.findById(vehicle.getId())` — uma consulta extra que não
agrega nenhuma informação nova, pois `findAll()` já retorna os dados
completos. Para N veículos, o custo passa de 1 consulta para N+1 consultas,
um padrão clássico de degradação de performance em camadas de acesso a dados.

## ADR — Eliminar consulta redundante

- **Contexto**: `findAll()` já carrega todos os campos necessários; a
  consulta adicional por item é desnecessária.
- **Decisão**: `details()` passa a reutilizar diretamente o resultado de
  `findAll()`, sem nenhuma consulta subsequente.
- **Consequências**: custo de acesso a dados passa de O(N+1) para O(1)
  consulta, independentemente do tamanho da lista; nenhuma mudança de
  contrato ou de dados retornados ao chamador.

## Métricas comparativas

| Indicador                               | v1 (sem IA)      | v2 (com IA) |
|-------------------------------------------|------------------|-------------|
| Consultas para listar 3 veículos          | 4 (1 + 3)        | 1           |
| Consultas para listar N veículos          | N + 1            | 1           |
| Chamadas a `findById` em `details()`      | 1 por veículo    | 0           |

## Evidência: testes v1 e v2

- `VehicleQueryServiceV1Test` verifica, via Mockito, que `details()` executa
  uma consulta `findById` extra para cada veículo retornado por `findAll()`
  (N+1) na v1.
- `VehicleQueryServiceV2Test` roda o mesmo cenário contra a v2, provando que
  apenas uma chamada a `findAll()` é necessária, sem nenhuma consulta
  redundante.

Execute `mvn test -Dtest=VehicleQueryServiceV1Test,VehicleQueryServiceV2Test`
para comparar os dois comportamentos.

## Instruções

1. Revise `NPlusOneVehicleQueryService` (v1) e `OptimizedVehicleQueryService` (v2).
2. Rode os dois conjuntos de teste e compare o número de consultas.
3. Discuta com o Copilot outras estratégias de otimização incremental
   (projeções, paginação, cache) e seus trade-offs.
