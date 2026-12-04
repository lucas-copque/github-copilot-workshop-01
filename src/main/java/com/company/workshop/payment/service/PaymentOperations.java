package com.company.workshop.payment.service;

import com.company.workshop.payment.model.PaymentReport;
import com.company.workshop.payment.model.PaymentStatus;
import com.company.workshop.payment.model.WorkshopPayment;

import java.math.BigDecimal;

/**
 * Registra pagamentos simulados e produz um relatório de valores aprovados.
 * Pagamentos aprovados também solicitam uma nota fiscal simulada.
 * Não realiza cobranças nem emissão fiscal reais.
 */
public interface PaymentOperations {

    /**
     * Registra cliente não vazio de até 255 caracteres, valor positivo de até
     * 99999999999999999,99 com até duas casas decimais e status informado.
     * Valores inválidos são rejeitados. Se a integração fiscal falhar, a
     * exceção é propagada; a v1 pode já ter persistido o pagamento.
     */
    WorkshopPayment recordPayment(String customerId, BigDecimal amount, PaymentStatus status);

    /**
     * Conta todos os pagamentos e soma somente os aprovados, também por cliente.
     * Um relatório vazio contém contadores e valor total iguais a zero.
     */
    PaymentReport generateReport();
}
