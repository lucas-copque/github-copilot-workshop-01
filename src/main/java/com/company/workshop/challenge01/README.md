# Challenge 01 — Segurança e autenticação

## Objetivo

Comparar, lado a lado, uma implementação de autenticação vulnerável (v1, sem
apoio de IA) com uma implementação corrigida (v2, com apoio de IA), usando a
mesma interface (`AuthenticationService`) e os mesmos testes de contrato.

## Contexto

O pacote expõe um serviço de login simples por username e password. As duas
implementações compartilham a mesma entidade (`UserEntity`) e o mesmo
repositório (`UserRepository`); a aplicação real só registra a v2 como bean
Spring (`@Service`), então o comportamento vulnerável nunca roda em produção
— ele existe apenas para leitura e comparação em teste.

- `AuthenticationService` — contrato: `authenticate(username, password)`.
- `PlaintextAuthenticationService` — **v1**, não é bean Spring.
- `HashedAuthenticationService` — **v2**, implementação registrada como bean Spring.

## Diagnóstico (causa raiz)

A v1 armazena e compara a senha em texto puro (`user.getPassword().equals(password)`).
Isso significa que:

1. qualquer vazamento do banco expõe a senha real de cada usuário;
2. não há como aplicar políticas de custo computacional (hash lento) contra
   ataques de força bruta;
3. a comparação por igualdade de string é vulnerável a *timing attacks*.

## ADR — Hash de senha com salt por usuário

- **Contexto**: autenticação não deve depender de comparação literal de senha
  em texto puro.
- **Decisão**: cada usuário recebe um salt aleatório (`PasswordHasher.generateSalt()`);
  a senha é transformada com SHA-256 + salt antes de ser persistida
  (`HashedAuthenticationService.register`); a autenticação recalcula o hash
  recebido e compara com o hash armazenado (`PasswordHasher.matches`).
- **Consequências**: a senha original nunca é persistida nem comparada
  diretamente; dois usuários com a mesma senha têm hashes diferentes (salt
  único evita ataques de *rainbow table*); em produção, trocar SHA-256 por um
  algoritmo desenhado para senhas (BCrypt, Argon2, PBKDF2) é recomendado, pois
  são deliberadamente lentos contra força bruta — não adotado aqui apenas
  para não introduzir uma nova dependência no projeto didático.

## Métricas comparativas

| Indicador                                    | v1 (sem IA)        | v2 (com IA)              |
|-----------------------------------------------|--------------------|--------------------------|
| Senha persistida em texto puro                | Sim                | Não                      |
| Algoritmo de comparação                       | `String#equals`    | Hash SHA-256 + salt      |
| Resistente a vazamento de banco               | Não                | Sim (apenas hashes)      |
| Salt único por usuário                        | N/A                | Sim                      |

## Evidência: testes v1 e v2

- `AuthenticationServiceV1Test` prova que a senha é armazenada e comparada em
  texto puro na v1.
- `AuthenticationServiceV2Test` roda o mesmo cenário contra a v2, provando que
  a senha nunca fica em texto puro e que a autenticação continua funcionando.

Execute `mvn test -Dtest=AuthenticationServiceV1Test,AuthenticationServiceV2Test`
para comparar os dois comportamentos.

## Instruções

1. Revise `PlaintextAuthenticationService` (v1) e `HashedAuthenticationService` (v2).
2. Rode os dois conjuntos de teste e compare os indicadores.
3. Peça ao Copilot para propor um algoritmo de hash alternativo (BCrypt/Argon2)
   e discuta os trade-offs de adicionar essa dependência ao projeto.
