package kafka;


import javax.ejb.Schedule;
import javax.ejb.Singleton;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import model.OutboxEvent;

import java.util.List;

@Singleton
public class OutboxRelayScheduler {

    @PersistenceContext(unitName = "PagamentosPU")
    private EntityManager em;

    @Inject
    private KafkaProducerService kafkaProducer;

    @Schedule(second = "*/1", minute = "*", hour = "*", persistent = false)
    public void processarOutbox() {
        List<OutboxEvent> pendentes = em.createQuery(
                "SELECT o FROM OutboxEvent o WHERE o.enviado = false ORDER BY o.id ASC", OutboxEvent.class)
                .setMaxResults(50)
                .getResultList();

        for (OutboxEvent evento : pendentes) {
            try {
                kafkaProducer.enviarSincrono(evento.getTopico(), evento.getChave(), evento.getPayload());
                evento.setEnviado(true);
                em.merge(evento);
            } catch (Exception e) {
                System.err.println("[OUTBOX] Broker indisponível: " + e.getMessage());
                break;
            }
        }
    }
}
