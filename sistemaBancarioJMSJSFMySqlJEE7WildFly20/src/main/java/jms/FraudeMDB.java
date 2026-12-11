package jms;

import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageListener;
import javax.jms.TextMessage;


@MessageDriven(activationConfig = {
	    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/jms/topic/TransferenciaAltoValorTopic"),
	    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic")
})
public class FraudeMDB implements MessageListener {

	@Override
	public void onMessage(Message message) {
		   try {
	            if (message instanceof TextMessage) {
	                String texto = ((TextMessage) message).getText();
	               
	                // Lógica de análise de risco em segundo plano
	                System.out.println("[PREVENÇÃO DE FRAUDES] A analisar operação suspeita: " + texto);
	            }
	        } catch (JMSException e) {
	            e.printStackTrace();
	        }
		
	}

}
