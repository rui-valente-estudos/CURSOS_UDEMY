package service;

import java.time.LocalDate;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Schedule;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import model.Transferencia;

@Singleton
@Startup
public class AgendamentoTimerEJB {
	/*
	 * Este EJB Singleton utiliza a anotação @Schedule do container Java EE. 
	 * Como cada transferência é liquidada com TransactionAttributeType.REQUIRES_NEW, 
	 * a falha de saldo numa transferência agendada não cancela o processamento das restantes.
	 * */

    @PersistenceContext(unitName = "BancoPU")
    private EntityManager em;

    @EJB
    private TransferenciaService transferenciaService;

    // Executa todos os dias à 01:00 da manhã (persistent = true recupera execuções perdidas se o servidor reiniciar)
    @Schedule(hour = "1", minute = "0", second = "0", persistent = true)
    public void processarTransferenciasAgendadas() {
        List<Transferencia> pendentes = em.createQuery(
                "SELECT t FROM Transferencia t WHERE t.status = :status AND t.dataAgendamento <= :hoje",
                Transferencia.class)
                .setParameter("status", "AGENDADA")
                .setParameter("hoje", LocalDate.now())
                .getResultList();

        for (Transferencia t : pendentes) {
            try {
                transferenciaService.liquidarTransferencia(t.getId());
            } catch (Exception e) {
                System.err.println("Erro ao processar transferência agendada ID " + t.getId() + ": " + e.getMessage());
            }
        }
    }
}
