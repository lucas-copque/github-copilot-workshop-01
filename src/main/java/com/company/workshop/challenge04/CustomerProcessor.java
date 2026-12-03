package com.company.workshop.challenge04;

import org.springframework.stereotype.Service;

/**
 * God Class intencional: mistura validação, regra de loja, cálculo e notificação.
 *
 * <p>Exercício: refatorar para Strategy + Factory, aplicar Open/Closed, injetar
 * dependências e eliminar duplicação. Preserve os exemplos de comportamento antes
 * de alterar o design.</p>
 */
@Service
public class CustomerProcessor {

    private final CommissionCalculator calculator = new CommissionCalculator();
    private final StoreRuleEngine engine = new StoreRuleEngine();

    public String process(String customer, String store, double amount, String channel, boolean vip) {
        if (customer == null || customer.isBlank()) {
            return "INVALID_CUSTOMER";
        }
        if (!engine.canSell(store, amount)) {
            return "INVALID_ORDER";
        }

        double commission = calculator.calculate(amount, channel);
        if (vip) {
            commission *= 1.2;
            if ("PARTNER".equals(channel)) {
                commission += 10;
            }
        }

        if (amount > 10000) {
            if (vip) {
                return "VIP_HIGH_VALUE:" + commission;
            } else if ("PARTNER".equals(channel)) {
                return "PARTNER_REVIEW:" + commission;
            }
            return "MANAGER_REVIEW:" + commission;
        }

        return "APPROVED:" + commission;
    }
}
