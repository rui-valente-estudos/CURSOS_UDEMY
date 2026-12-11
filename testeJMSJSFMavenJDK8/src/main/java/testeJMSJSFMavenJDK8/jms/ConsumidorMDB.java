
package testeJMSJSFMavenJDK8.jms;

/**
 *
 * @author rui
 */
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageListener;

@MessageDriven(activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/jms/queue/MinhaFila"),
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue")
})
public class ConsumidorMDB implements MessageListener {
//
    @Override
    public void onMessage(Message message) {
        try {
            String texto = message.getBody(String.class);
            System.out.println(">>> MENSAGEM RECEBIDA PELO MDB: " + texto);
        } catch (JMSException e) {
            e.printStackTrace();
        }
    }
}