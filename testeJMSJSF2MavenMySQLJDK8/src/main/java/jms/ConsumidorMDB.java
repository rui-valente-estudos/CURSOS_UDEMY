package jms;


import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.jms.*;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import model.Mensagem;

@MessageDriven(activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/jms/queue/MinhaFila"),
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue")
})
public class ConsumidorMDB implements MessageListener {

    @PersistenceContext(unitName = "MeuPU")
    private EntityManager em;

    @Override
    public void onMessage(Message message) {
        try {
            if (message instanceof TextMessage) {
                String texto = ((TextMessage) message).getText();
                Mensagem msgEntity = new Mensagem(texto);
                em.persist(msgEntity); // Grava no MySQL
                System.out.println("Mensagem salva no MySQL: " + texto);
            }
        } catch (JMSException e) {
            e.printStackTrace();
        }
    }
}