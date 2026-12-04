# Exercício ao vivo — pagamentos

## Contexto

Uma equipe registra pagamentos **simulados** e precisa de um relatório com a
quantidade de pagamentos aprovados e recusados, o total aprovado e os valores
aprovados por cliente. Após um pagamento aprovado, a v1 solicita uma nota fiscal
a um gateway **simulado**; pagamentos recusados não geram nota. Não há controller,
cobrança, comunicação externa nem emissão fiscal real. A persistência usa o H2
já configurado no projeto.

- `service/PaymentOperations`: contrato do registro e do relatório.
- `service/BadPaymentService`: v1 propositalmente ruim, com pontos de melhoria no Javadoc.
- `model`, `repository` e `integration`: classes organizadas por responsabilidade.
- `PaymentOperationsContractTest`: evidencia melhorias na validação de valores da v1.
- `BadPaymentServiceQueryTest`: evidencia o N+1 contando SQL real do Hibernate.
- `InvoiceGateway` e `SimulatedInvoiceGateway`: contrato fiscal e simulador de sucesso.
- `BadPaymentInvoiceIntegrationTest`: demonstra recusa sem compensação, duplicidade após
  timeout e descarte do número da nota emitida.

A v1 usa nomes pouco expressivos, mistura responsabilidades, consulta novamente
cada pagamento e procura clientes em uma lista a cada iteração. Com `n`
pagamentos e `k` clientes aprovados distintos, essa busca custa O(n × k), ou
O(n²) no pior caso; ela é independente do problema de N+1 no banco. A v1 é
didática e não representa um sistema financeiro de produção.

Na v1, quando chamada sem uma transação externa, a gravação do pagamento é
confirmada antes da chamada fiscal. Uma rejeição deixa o pagamento aprovado
sem recuperação ou compensação; o recibo de sucesso também é descartado.
Um timeout é ambíguo: o sistema fiscal pode já ter emitido a nota. Repetir
`recordPayment` cria outro pagamento e pode emitir outra nota, pois não há
chave de idempotência. A transação externa pode alterar o destino da gravação,
mas não desfaz uma emissão fiscal que já ocorreu.

## Dinâmica

1. Leia a interface, a implementação e seus testes.
2. Requer Java 21. Execute `mvn test "-Dtest=PaymentOperationsContractTest,BadPaymentServiceQueryTest,BadPaymentInvoiceIntegrationTest"`
   (aspas necessárias no PowerShell). Esses testes passam hoje porque afirmam os problemas da v1.
3. Use o prompt abaixo para criar a v2, mantendo a v1 e seus testes de diagnóstico.
4. Compare o código e a quantidade de consultas; revise as sugestões da IA.
5. Após a v2, rode `mvn test "-Dtest=PaymentOperations*Test,BadPaymentServiceQueryTest"` para
   comparar: os testes de diagnóstico da v1 devem continuar verdes e os da v2 devem validar o contrato.

## Prompt para gerar a v2

```text
Neste projeto Java 21 / Spring Boot, trabalhe somente no exercício
com.company.workshop.payment. Leia PaymentOperations, BadPaymentService,
WorkshopPaymentRepository, PaymentReport, InvoiceGateway, o simulador fiscal e
os testes antes de alterar o código.

Implemente uma v2 para o registro e relatório de pagamentos simulados. Preserve
BadPaymentService como v1 didática e mantenha PaymentOperations como contrato.
Não crie controller, endpoint, comunicação fiscal externa ou cobrança real.

Melhore nomes e legibilidade; simplifique condicionais e métodos; separe
responsabilidades de acordo com SOLID e clean code, sem criar abstrações
desnecessárias. Considere o acoplamento com JPA e explique os trade-offs de manter
a entidade no contrato; não quebre o contrato público existente.

Elimine o N+1: não consulte novamente cada pagamento já carregado. Use uma
consulta para os pagamentos do relatório, inclusive com zero pagamentos.
Substitua a busca linear de clientes por uma agregação com mapa: processamento
em O(n) esperado e espaço adicional O(k), onde k é o número de clientes
aprovados distintos. Evite uma cópia integral da lista em cada iteração.

Preserve os comportamentos: precisão com BigDecimal, contagem de aprovados e
recusados, exclusão de valores recusados das somas e mapa imutável.
Não altere a política de identificar clientes por igualdade exata de strings.
O resultado vazio deve ter contadores e total zerados e mapa vazio.
Na validação, valores equivalentes devem ser aceitos: 1.000 e 10.0000 valem o
mesmo que 1.00 e 10.00. Normalize a escala antes de validar e rejeite apenas
valores que não são representáveis em centavos (por exemplo, 1.001), mantendo os
demais limites: positivo, até 99999999999999999.99, cliente de 1 a 255 caracteres
e status obrigatório.

Integração fiscal:
- Para pagamentos aprovados, registre a necessidade de emissão e implemente um
  fluxo de processamento recuperável. Recusados não devem solicitar nota.
  Persista pagamento e intenção fiscal na mesma transação local (por exemplo,
  outbox), sem chamar o gateway dentro dessa transação. Armazene estado fiscal
  e, no sucesso, o identificador da nota; registre falhas sem expor dados
  sensíveis. Diferencie rejeição definitiva de resultado desconhecido por timeout.
- Não presuma que rollback local desfaz uma emissão remota. Para resultado
  desconhecido, use uma chave fiscal estável por pagamento e reconciliação com
  o gateway simulado antes de repetir. Explicite e implemente no simulador as
  capacidades de idempotência e consulta necessárias para isso; se o provedor
  não as oferecer, encaminhe o caso para revisão manual em vez de prometer
  emissão exatamente uma vez.
- Defina e documente uma política de compensação para falha fiscal definitiva:
  como não há cobrança real, não simule estorno financeiro como se existisse.
  Preserve o pagamento aprovado, sinalize pendência ou revisão manual e permita
  recuperação rastreável. Não compense automaticamente um timeout ambíguo.
- O contrato atual de recordPayment não recebe chave de idempotência: preserve
  esse método, mas acrescente uma entrada com chave estável fornecida pelo
  chamador para deduplicar tentativas da mesma operação, inclusive concorrentes.
  Persista a chave com unicidade e rejeite reutilização com dados diferentes.
  Documente que tentativas via método legado não podem ser deduplicadas com
  segurança. Trate a janela de falha entre sucesso remoto e gravação do recibo.

Registre somente a v2 como bean de PaymentOperations no contexto da aplicação:
remova @Service da v1 (ou use outro mecanismo), mantendo-a instanciável nos
testes. Crie PaymentOperationsV2ContractTest com os cenários funcionais que a v1
não atende de propósito: relatório vazio com totais zerados, soma apenas de
aprovados agrupada por cliente, somente recusados com totais zerados, validação
de entradas inválidas e aceitação de valores equivalentes como 1.000. Esses
testes devem passar contra a v2 e não devem ser executados contra a v1.
Acrescente teste de integração com H2 que conte SQL efetivamente executado pelo
Hibernate e comprove uma única consulta do relatório para zero e para vários
pagamentos; não valide apenas chamadas a mocks. Mantenha os testes de diagnóstico
da v1 (BadPaymentServiceQueryTest, BadPaymentInvoiceIntegrationTest e
PaymentOperationsContractTest) passando contra a v1.

Mantenha BadPaymentInvoiceIntegrationTest apontando para a v1. Adicione testes
da v2 com H2 e gateway controlável para sucesso, recusa, falha transitória,
timeout antes e depois de emissão remota, repetição e chamadas concorrentes
com a mesma chave, conflito de payload, reinício/reprocessamento da intenção
persistida e falha após emissão mas antes de salvar o recibo. Verifique que
pagamentos recusados não geram nota, que não há duplicidade quando o simulador
oferece as garantias necessárias e que casos sem reconciliação vão para revisão.

Execute os testes relevantes. Explique as mudanças, a complexidade antes/depois,
o número de consultas, a política de compensação e limitações. Atualize este README para
identificar a v2 e os comandos de comparação.
```
