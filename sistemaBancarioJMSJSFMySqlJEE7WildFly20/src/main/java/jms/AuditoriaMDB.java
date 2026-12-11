package jms;

import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageListener;
import javax.jms.TextMessage;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import model.Mensagem;


@MessageDriven(activationConfig = {
	    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/jms/topic/TransferenciaAltoValorTopic"),
	    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic")
})
public class AuditoriaMDB implements MessageListener {

	@PersistenceContext(unitName = "BancoPU")
	private EntityManager em;
	  
	@Override
	public void onMessage(Message message) {
		 try {
	            if (message instanceof TextMessage) {
	                String texto = ((TextMessage) message).getText();
	                Mensagem msgEntity = new Mensagem(texto);
	                em.persist(msgEntity); // Grava no MySQL
	                System.out.println("Mensagem salva no MySQL: " + texto);
	                System.out.println("[AUDITORIA BANCÁRIA] Registo obrigatório efetuado: " + texto);
	            }
	        } catch (JMSException e) {
	            e.printStackTrace();
	        }
	}

}
