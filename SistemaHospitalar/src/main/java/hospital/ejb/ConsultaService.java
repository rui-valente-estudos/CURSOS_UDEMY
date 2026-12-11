package hospital.ejb;

import hospital.exception.NegocioException;
import hospital.model.Consulta;
import hospital.model.Medico;
import hospital.model.Paciente;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class ConsultaService {

    @PersistenceContext(unitName = "HospitalPU")
    private EntityManager em;

    @EJB
    private NotificacaoProducer notificacaoProducer;

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Consulta agendar(Consulta consulta) throws NegocioException {
        if (consulta.getDataInicio().after(consulta.getDataFim())) {
            throw new NegocioException("A data de início deve ser anterior à data de fim.");
        }

        // Verificar conflito de horário do médico
        Long conflitos = em.createQuery(
        	    "SELECT COUNT(c) FROM Consulta c WHERE c.medico.id = :medicoId " +
        	    "AND c.estado <> 'CANCELADA' " +
        	    "AND (:id IS NULL OR c.id <> :id) " +
        	    "AND (:inicio < c.dataFim AND :fim > c.dataInicio)", Long.class)
        	    .setParameter("medicoId", consulta.getMedico().getId())
        	    .setParameter("id", consulta.getId())
        	    .setParameter("inicio", consulta.getDataInicio())
        	    .setParameter("fim", consulta.getDataFim())
        	    .getSingleResult();

        if (conflitos > 0) {
            throw new NegocioException("O médico já possui uma consulta marcada neste horário.");
        }

        if (consulta.getId() == null) {
            em.persist(consulta);
        } else {
            consulta = em.merge(consulta);
        }

        // Dispara alerta assíncrono via JMS
        notificacaoProducer.enviarAlertaConsulta(consulta);
        return consulta;
    }
    
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void salvarPaciente(Paciente paciente) {
        if (paciente.getId() == null) {
            em.persist(paciente);
        } else {
            em.merge(paciente);
        }
    }

    public List<Consulta> listarTodas() {
        return em.createQuery("SELECT c FROM Consulta c JOIN FETCH c.medico JOIN FETCH c.paciente", Consulta.class)
                 .getResultList();
    }

    public List<Medico> listarMedicos() {
        return em.createQuery("SELECT m FROM Medico m", Medico.class).getResultList();
    }

    public List<Paciente> listarPacientes() {
        return em.createQuery("SELECT p FROM Paciente p", Paciente.class).getResultList();
    }
    
    public Consulta buscarPorId(Long id) {
        return em.find(Consulta.class, id);
    }
    
    public Paciente buscarPacientePorId(Long id) {
        return em.find(Paciente.class, id);
    }
}
