# GitHub Copilot Workshop

Aplicação Java com Spring Boot criada por **Lucas Copque** para demonstrar, na prática, como o GitHub Copilot pode apoiar o desenvolvimento de software em projetos reais.

O projeto reúne desafios independentes sobre requisitos, APIs, persistência, testes, refatoração, segurança e resolução de incidentes. Ele foi desenvolvido para servir como laboratório aberto de experimentação, aprendizagem e discussão técnica — sem representar uma aplicação pronta para produção.

## Para que o projeto é utilizado

Este repositório pode ser usado para:

- experimentar prompts e comparar diferentes abordagens de geração de código;
- validar o resultado produzido por IA antes de incorporá-lo a uma solução;
- praticar evolução de APIs e integração com Spring Data JPA;
- exercitar criação e revisão de testes automatizados;
- analisar problemas de segurança, arquitetura e qualidade;
- estudar refatoração, modelagem de regras de negócio e resposta a incidentes.

Os desafios mostram como a produtividade com IA depende de contexto claro, critérios verificáveis e revisão humana cuidadosa.

## O que o projeto oferece

- Laboratório com desafios organizados em módulos independentes;
- Cenários didáticos de domínios variados em Java e Spring Boot;
- API REST documentada com OpenAPI/Swagger;
- Banco de dados H2 em memória para execução local;
- Exemplos de testes, integração, validação e persistência;
- Simulação de incidente em ambiente de alto tráfego;
- Documentação técnica de arquitetura e decisões;
- Prompts e cenários voltados à revisão crítica de código gerado por IA.

Os defeitos e limitações encontrados nos desafios são intencionais. Eles existem para tornar visíveis os riscos de aceitar código automatizado sem validação.

## Stack tecnológica

- Java 21
- Spring Boot 3.5
- Maven
- Spring Web
- Spring Data JPA
- Bean Validation
- H2 Database
- OpenAPI/Swagger
- Lombok
- JUnit 5, Mockito e Testcontainers

## Começando

### Pré-requisitos

- JDK 21
- Maven 3.9 ou superior

### Execução

```bash
mvn clean verify
mvn spring-boot:run
```

Aplicação disponível em:

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- H2 Console: `http://localhost:8080/h2-console`

> Os dados são fictícios e mantidos somente em memória. Credenciais e informações presentes no projeto são exemplos didáticos, não dados reais ou privados.

## Estrutura do repositório

- `src/main/java/com/company/workshop/challenge01` a `challenge05`: desafios técnicos independentes. Cada um define uma interface de contrato com duas implementações lado a lado — uma v1 (sem apoio de IA, com o problema original) e uma v2 (com apoio de IA, registrada como bean Spring e efetivamente usada pela aplicação) — e testes que comparam os indicadores de cada versão;
- `src/main/java/com/company/workshop/payment`: exercício ao vivo de pagamentos simulados, integração fiscal simulada, v1 propositalmente problemática e prompt para criar a v2;
- `src/main/java/com/company/workshop`: aplicação Spring Boot principal;
- `src/test`: verificações automatizadas;
- `docs`: arquitetura, cenários e material de apoio técnico.

## Segurança e privacidade

Antes de utilizar, adaptar ou publicar o projeto, revise especialmente os módulos didáticos que simulam autenticação, senhas, pagamentos ou dados pessoais. Algumas implementações são deliberadamente simplificadas e não devem ser reutilizadas em sistemas de produção sem alterações adequadas.

Não são esperados tokens, arquivos de ambiente, chaves privadas ou credenciais reais neste repositório.

## Contribuições

Contribuições são bem-vindas. Sugestões de melhorias podem incluir novos cenários, testes, documentação, correções de segurança didática e exemplos de prompts.

Antes de enviar uma contribuição, confirme que ela não contém dados pessoais, credenciais, URLs internas ou informações privadas.

## Autoria

Conteúdo criado e mantido por **Lucas Copque**.
