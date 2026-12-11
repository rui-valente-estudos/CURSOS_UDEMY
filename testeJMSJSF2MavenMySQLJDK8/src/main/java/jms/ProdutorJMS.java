package jms;

import javax.annotation.Resource;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.jms.JMSContext;
import javax.jms.Queue;

@Stateless
public class ProdutorJMS {

    @Inject
    private JMSContext context;

    @Resource(lookup = "java:/jms/queue/MinhaFila")
    private Queue queue;

    public void enviarMensagem(String texto) {
        context.createProducer().send(queue, texto);
    }
}