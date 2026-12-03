# GitHub Copilot Workshop

Este repositório foi criado para apoiar palestras, treinamentos e sessões hands-on sobre uso prático de GitHub Copilot em projetos Java/Spring Boot. A ideia é demonstrar, em um mesmo ambiente, como o copiloto pode acelerar tarefas de modelagem, refatoração, testes, análise de incidentes e documentação técnica sem esconder o contexto de negócio.

## Objetivo do workshop

- Mostrar como usar Copilot para transformar requisitos vagos em código funcional em pouco tempo;
- Exercitar prompts de qualidade para obter respostas mais úteis e menos genéricas;
- Treinar revisão crítica de código gerado, com foco em qualidade, legibilidade e riscos;
- Demonstrar como a produtividade aumenta quando o time combina IA com arquitetura, testes e critérios de negócio.

## Tecnologias do projeto

- Java 21
- Spring Boot 3.5
- Maven
- Spring Web
- Spring Data JPA
- Validation
- H2 Database
- OpenAPI/Swagger
- Lombok
- JUnit 5, Mockito e Testcontainers

## Estrutura do projeto

- `src/main/java/com/company/workshop` — aplicação principal e desafios organizados por pacote;
- `challenge01` a `challenge09` — exercícios didáticos com objetivos específicos;
- `finalwarroom` — simulação executiva de crise em ambiente de produção;
- `docs/` — documentação de arquitetura e apoio à condução do treinamento.

## Fluxo de execução

```bash
mvn clean verify
mvn spring-boot:run
```

Após iniciar a aplicação:

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- H2 Console: `http://localhost:8080/h2-console`

## Agenda sugerida (2h45)

- 00:00–00:15 — contexto, objetivos e baseline
- 00:15–00:35 — desafios 1 e 2
- 00:35–01:00 — desafios 3 e 4
- 01:00–01:25 — desafios 5 e 6
- 01:25–01:55 — desafios 7 e 8
- 01:55–02:20 — desafio 9
- 02:20–02:45 — war room, relatório executivo e retrospectiva

## Dinâmica aplicada

Cada pacote funciona como um mini-desafio isolado, com um contexto de negócio e uma intenção pedagógica clara:

- melhorar prompts e clareza de requisitos;
- evoluir APIs e persistência;
- automatizar testes;
- refatorar código legado;
- revisar bugs e potenciais falhas;
- resolver incidentes e propor melhorias arquiteturais.

O valor principal não está somente em gerar código, mas em orientar o participante a perguntar melhor, validar melhor e iterar melhor com o Copilot.

## Como conduzir a palestra

1. Apresente o cenário geral da aplicação e explique que cada desafio é um caso realista.
2. Peça para o time tentar resolver o problema antes de solicitar ajuda ao Copilot.
3. Compare resultados gerados por diferentes prompts.
4. Reforce a necessidade de revisão humana para validar regras de negócio, arquitetura e segurança.
5. Use os desafios como gatilhos para discussão sobre qualidade, manutenção e decisão técnica.

## Observação

Os defeitos e limitações presentes no projeto são intencionais e didáticos. O objetivo é ensinar contexto e melhoria contínua, não reproduzir código de produção sem revisão crítica.

