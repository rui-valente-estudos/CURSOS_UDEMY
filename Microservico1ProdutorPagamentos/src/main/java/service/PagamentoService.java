package service;

import javax.ejb.Stateless;
import javax.json.bind.JsonbBuilder;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import model.DlqMensagem;
import model.OutboxEvent;
import model.Pagamento;

import java.util.List;

@Stateless
public class PagamentoService {

    @PersistenceContext(unitName = "PagamentosPU")
    private EntityManager em;

    public void submeterPagamento(Pagamento pagamento) {
        em.persist(pagamento);
        // 1. Persiste o pagamento no MySQL
        em.persist(pagamento);
        em.flush();

        // 2. Grava na tabela Outbox NA MESMA TRANSAÇÃO JTA (Atomicidade Garantida)
        String payload = JsonbBuilder.create().toJson(pagamento);
        OutboxEvent evento = new OutboxEvent("topico-pagamentos", pagamento.getIdempotencyKey(), payload);
        em.persist(evento);
    }

    public void reenviarDuplicadoParaTeste(Pagamento p) {
        String payload = JsonbBuilder.create().toJson(p);
        em.persist(new OutboxEvent("topico-pagamentos", p.getIdempotencyKey(), payload));
    }

    public List<Pagamento> listarTodos() {
        return em.createQuery("SELECT p FROM Pagamento p ORDER BY p.id DESC", Pagamento.class).getResultList();
    }

    public List<DlqMensagem> listarDlqPendentes() {
        return em.createQuery("SELECT d FROM DlqMensagem d WHERE d.reprocessada = false ORDER BY d.id DESC", DlqMensagem.class)
                .getResultList();
    }

    public void reprocessarDlq(DlqMensagem dlq) {
        em.persist(new OutboxEvent("topico-pagamentos", dlq.getChaveMensagem(), dlq.getPayloadJson()));
        dlq.setReprocessada(true);
        em.merge(dlq);
    }
}
