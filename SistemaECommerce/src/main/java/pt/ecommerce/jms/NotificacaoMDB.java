package pt.ecommerce.jms;

import pt.ecommerce.model.Encomenda;
import pt.ecommerce.service.EmailService;
import pt.ecommerce.service.FaturacaoService;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.EJB;
import javax.ejb.MessageDriven;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageListener;
import java.util.logging.Level;
import java.util.logging.Logger;

@MessageDriven(activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/jms/queue/MinhaFila"),
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
    @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),
    @ActivationConfigProperty(propertyName = "maxSession", propertyValue = "5")
})
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class NotificacaoMDB implements MessageListener {

    private static final Logger LOGGER = Logger.getLogger(NotificacaoMDB.class.getName());

    @EJB
    private FaturacaoService faturacaoService;

    @EJB
    private EmailService emailService;

    @Override
    public void onMessage(Message message) {
        Long encomendaId = null;
        try {
            if (!message.isBodyAssignableTo(Long.class)) {
                LOGGER.warning("Mensagem JMS ignorada: tipo de payload inválido.");
                return;
            }

            encomendaId = message.getBody(Long.class);
            LOGGER.info("JMS [NotificacaoQueue] -> A processar encomenda ID: " + encomendaId);

            // 1. Emite e grava a fatura na base de dados (com transação JTA própria)
            Encomenda encomendaFaturada = faturacaoService.gerarFatura(encomendaId);

            // 2. Dispara o e-mail de confirmação via JavaMail SMTP
            emailService.enviarConfirmacaoEncomenda(encomendaFaturada);

            LOGGER.info("Processamento pós-encomenda concluído com sucesso para ID: " + encomendaId);

        } catch (JMSException jmsEx) {
            LOGGER.log(Level.SEVERE, "Falha ao extrair ID da mensagem JMS", jmsEx);
        } catch (Exception ex) {
            // Não relança RuntimeException para evitar redelivery loop infinito no ActiveMQ
            LOGGER.log(Level.SEVERE, "Erro no processamento assíncrono da encomenda ID=" + encomendaId + ": " + ex.getMessage(), ex);
        }
    }
}
