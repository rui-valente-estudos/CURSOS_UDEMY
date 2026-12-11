package hospital.jms;

import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageListener;
import javax.jms.TextMessage;
import java.util.logging.Logger;

@MessageDriven(activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/jms/queue/MinhaFila"),
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue")
})
public class NotificacaoMDB implements MessageListener {

    private static final Logger LOGGER = Logger.getLogger(NotificacaoMDB.class.getName());

    @Override
    public void onMessage(Message message) {
        try {
            if (message instanceof TextMessage) {
                String texto = ((TextMessage) message).getText();
                // Aqui integra-se com servidor SMTP (JavaMail) ou Gateway SMS
                LOGGER.info(">>> [JMS ASSÍNCRONO] Disparando email/SMS: " + texto);
            }
        } catch (JMSException e) {
            LOGGER.severe("Erro ao processar mensagem JMS: " + e.getMessage());
        }
    }
}