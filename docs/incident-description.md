# Incident Description — Black Friday

Durante a Black Friday, o checkout registrou pagamentos duplicados, a sincronização de leads ficou bloqueada por chamadas externas e o serviço de veículos degradou o banco. Sintomas: 15% dos leads perdidos, latência de 8 segundos e CPU 500% acima do baseline. Use `logs/incident.log` como evidência inicial e produza uma RCA com timeline, impacto, causa raiz, fatores contribuintes, contenção, correção e prevenção.

## Stack trace para investigação

```text
java.util.ConcurrentModificationException
  at java.base/java.util.ArrayList$Itr.checkForComodification(ArrayList.java:1013)
  at com.company.workshop.challenge06.AddressBookService.removeCity(AddressBookService.java:12)
```
