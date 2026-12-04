# Challenge 02 — Robustez de dados e coleções

## Objetivo

Comparar, lado a lado, uma implementação com bugs clássicos de manipulação de
coleções (v1, sem apoio de IA) com uma implementação corrigida (v2, com apoio
de IA), usando a mesma interface (`AddressBookOperations`) e os mesmos testes
de contrato.

## Contexto

O pacote simula uma agenda de endereços por cliente. As duas implementações
compartilham o mesmo modelo (`Address`); a aplicação real só registra a v2
como bean Spring (`@Service`), então o comportamento com bug nunca roda em
produção — ele existe apenas para leitura e comparação em teste.

- `AddressBookOperations` — contrato: `add`, `findByCity`, `removeCity`, `normalize`.
- `UnsafeAddressBookService` — **v1**, não é bean Spring.
- `SafeAddressBookService` — **v2**, implementação registrada como bean Spring.

## Diagnóstico (causa raiz)

Dois bugs independentes na v1:

1. **NPE em `normalize`**: `addresses.get(customer)` retorna `null` para um
   cliente desconhecido ou sem endereços; chamar `.get(0)` em seguida lança
   `NullPointerException` em vez de um erro de domínio explícito.
2. **`ConcurrentModificationException` em `removeCity`**: o método itera uma
   `List` com `for-each` e chama `list.remove(...)` na mesma lista dentro do
   laço — assim que há mais de uma remoção na mesma lista, o iterador interno
   detecta a modificação estrutural concorrente e lança a exceção.

## ADR — Remoção segura e erro de domínio explícito

- **Contexto**: iteração e remoção não podem compartilhar a mesma estrutura
  sem controle; ausência de dados não deve se manifestar como `NullPointerException`.
- **Decisão**: trocar o laço manual por `List#removeIf` (remoção segura,
  sem iterador exposto) e lançar `NoSuchElementException` com mensagem clara
  quando não há endereços para o cliente.
- **Consequências**: `removeCity` passa a remover todas as ocorrências em uma
  única chamada por lista, sem exceção; `normalize` comunica a ausência de
  dados como uma falha de domínio tratável pelo chamador, não como um erro de
  programação.

## Métricas comparativas

| Indicador                                         | v1 (sem IA)                     | v2 (com IA)                |
|----------------------------------------------------|----------------------------------|-----------------------------|
| `normalize` para cliente desconhecido                | `NullPointerException`          | `NoSuchElementException`   |
| `removeCity` com 2+ ocorrências na mesma lista       | `ConcurrentModificationException` | Remove todas, sem exceção |
| Estratégia de remoção                                | `for-each` + `list.remove`      | `List#removeIf`            |

## Evidência: testes v1 e v2

- `AddressBookServiceV1Test` reproduz o `NullPointerException` em `normalize`
  e o `ConcurrentModificationException` em `removeCity` na v1.
- `AddressBookServiceV2Test` roda o mesmo cenário contra a v2, provando que
  ambos os bugs foram eliminados.

Execute `mvn test -Dtest=AddressBookServiceV1Test,AddressBookServiceV2Test`
para comparar os dois comportamentos.

## Instruções

1. Leia `UnsafeAddressBookService` (v1) e `SafeAddressBookService` (v2).
2. Rode os dois conjuntos de teste e compare os indicadores.
3. Reflita sobre como esses erros aparecem em sistemas reais e o que mais o
   Copilot poderia sugerir (ex.: imutabilidade, estruturas concorrentes).
