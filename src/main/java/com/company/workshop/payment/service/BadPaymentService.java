package com.company.workshop.payment.service;

import com.company.workshop.payment.integration.InvoiceGateway;
import com.company.workshop.payment.model.PaymentReport;
import com.company.workshop.payment.model.PaymentStatus;
import com.company.workshop.payment.model.WorkshopPayment;
import com.company.workshop.payment.repository.WorkshopPaymentRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

/**
 * V1 intencionalmente ruim para refatoração ao vivo. Registra pagamentos
 * simulados, sem cobrar clientes.
 *
 * <ul>
 *   <li><b>Nomes e clean code:</b> variáveis como {@code x}, {@code z} e
 *   {@code coisas} escondem a intenção; condicionais e mutações dificultam a leitura.</li>
 *   <li><b>SOLID:</b> validação, persistência, consultas e cálculo do relatório
 *   estão concentrados no mesmo serviço, misturando responsabilidades.</li>
 *   <li><b>N+1:</b> além de {@code findAll()}, o relatório executa uma consulta
 *   JPQL redundante para cada pagamento, mesmo tendo os dados necessários.</li>
 *   <li><b>Big O:</b> a busca linear de clientes para cada pagamento aprovado
 *   custa O(n²) no pior caso, quando todos os clientes são diferentes.</li>
 *   <li><b>Acoplamento:</b> o serviço depende diretamente do repositório JPA e
 *   expõe a entidade persistida, tornando mudanças de armazenamento mais difíceis.</li>
 *   <li><b>Integração fiscal:</b> persiste antes de chamar o sistema externo e
 *   ignora o comprovante; uma falha pode deixar pagamento aprovado sem nota
 *   registrada nem mecanismo de recuperação ou compensação.</li>
 *   <li><b>Timeout e duplicidade:</b> não há chave idempotente ou reconciliação.
 *   Se a nota foi emitida antes de um timeout, uma nova tentativa pode criar
 *   outro pagamento e outra nota, mesmo quando o cliente recebeu erro.</li>
 *   <li><b>Observabilidade:</b> não há estado fiscal, rastreamento de falhas
 *   ou distinção entre rejeição definitiva e resultado desconhecido.</li>
 * </ul>
 *
 * <p>As más práticas são didáticas, não orientações para sistemas financeiros.</p>
 */
@Service
public class BadPaymentService implements PaymentOperations {

    private final WorkshopPaymentRepository repository;
    private final InvoiceGateway invoiceGateway;

    public BadPaymentService(WorkshopPaymentRepository repository, InvoiceGateway invoiceGateway) {
        this.repository = repository;
        this.invoiceGateway = invoiceGateway;
    }

    @Override
    public WorkshopPayment recordPayment(String customerId, BigDecimal amount, PaymentStatus status) {
        if (customerId == null || customerId.isBlank() || customerId.length() > 255) {
            throw new IllegalArgumentException("Cliente deve ter entre 1 e 255 caracteres");
        }
        if (amount == null || amount.signum() <= 0 || amount.scale() > 2
                || amount.compareTo(new BigDecimal("99999999999999999.99")) > 0) {
            throw new IllegalArgumentException("Valor fora do limite permitido ou com mais de duas casas decimais");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status obrigatório");
        }
        WorkshopPayment payment = repository.save(new WorkshopPayment(customerId, amount, status));
        if (status == PaymentStatus.APPROVED) {
            invoiceGateway.issue(payment.getId(), customerId, amount);
        }
        return payment;
    }

    @Override
    public PaymentReport generateReport() {
        List<WorkshopPayment> coisas = repository.findAll();
        List<String> nomes = new ArrayList<>();
        List<BigDecimal> valores = new ArrayList<>();
        long x = 0;
        long y = 0;
        BigDecimal z = BigDecimal.ZERO;

        for (WorkshopPayment item : coisas) {
            WorkshopPayment outro = repository.fetchPaymentAgain(item.getId())
                    .orElseThrow(() -> new IllegalStateException("Pagamento não encontrado: " + item.getId()));
            if (outro.getStatus() == PaymentStatus.APPROVED) {
                x++;
                z = z.add(outro.getAmount());
                int posicao = -1;
                for (int i = 0; i < nomes.size(); i++) {
                    if (nomes.get(i).equals(outro.getCustomerId())) {
                        posicao = i;
                        break;
                    }
                }
                if (posicao == -1) {
                    nomes.add(outro.getCustomerId());
                    valores.add(outro.getAmount());
                } else {
                    valores.set(posicao, valores.get(posicao).add(outro.getAmount()));
                }
            } else {
                y++;
            }
        }

        Map<String, BigDecimal> resultado = new LinkedHashMap<>();
        for (int i = 0; i < nomes.size(); i++) {
            resultado.put(nomes.get(i), valores.get(i));
        }
        return new PaymentReport(coisas.size(), x, y, z, resultado);
    }
}
