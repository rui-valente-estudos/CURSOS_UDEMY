/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package testeJMSJSFMavenJDK8.jms;

/**
 *
 * @author rui
 */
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
    private Queue fila;

    public void enviarMensagem(String texto) {
        context.createProducer().send(fila, texto);
    }
}