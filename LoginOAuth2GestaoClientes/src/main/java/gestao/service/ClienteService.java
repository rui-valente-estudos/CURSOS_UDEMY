package gestao.service;

import java.util.List;
import javax.annotation.Resource;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.jms.JMSContext;
import javax.jms.Queue;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import gestao.model.Cliente;
import gestao.model.Notificacao;

@Stateless
public class ClienteService {

    @PersistenceContext(unitName = "GestaoPU")
    private EntityManager em;

    @Inject
    private JMSContext jmsContext;

    @Resource(lookup = "java:/jms/queue/MinhaFila")
    private Queue clienteQueue;

    // A anotação @Stateless garante transação JTA automática (commit no final do método)
    public void criarCliente(Cliente cliente) {
        em.persist(cliente);
        em.flush(); // Garante que o ID foi gerado antes de enviar para a fila
        
        // Envia o objeto Cliente serializado para a fila JMS de forma assíncrona
        jmsContext.createProducer().send(clienteQueue, cliente);
    }

    public List<Cliente> listarTodos() {
        return em.createQuery("SELECT c FROM Cliente c ORDER BY c.dataCriacao DESC", Cliente.class)
                 .getResultList();
    }

    public List<Notificacao> listarNotificacoesNaoLidas() {
        return em.createQuery("SELECT n FROM Notificacao n WHERE n.lida = false ORDER BY n.dataCriacao DESC", Notificacao.class)
                 .getResultList();
    }

    public void marcarNotificacoesComoLidas() {
        em.createQuery("UPDATE Notificacao n SET n.lida = true WHERE n.lida = false")
          .executeUpdate();
    }
}
