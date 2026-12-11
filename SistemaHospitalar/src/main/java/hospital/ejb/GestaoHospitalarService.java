package hospital.ejb;


import hospital.model.*;
import hospital.exception.NegocioException;

import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class GestaoHospitalarService {

    @PersistenceContext(unitName = "HospitalPU")
    private EntityManager em;

    // --- CRUD UTILIZADORES (Médicos, Enfermeiros, Funcionários, Admins) ---
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void salvarUtilizador(Utilizador u, Utilizador executor) throws NegocioException {
        if (executor == null || !"ADMIN".equals(executor.getPerfil())) {
            throw new NegocioException("Permissão negada: Apenas Administradores podem gerir utilizadores.");
        }
        if (u.getId() == null) {
            em.persist(u);
        } else {
            em.merge(u);
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void removerUtilizador(Long id, Utilizador executor) throws NegocioException {
        if (executor == null || !"ADMIN".equals(executor.getPerfil())) {
            throw new NegocioException("Permissão negada.");
        }
        Utilizador u = em.find(Utilizador.class, id);
        if (u != null) {
            u.setAtivo(false); // Soft delete para manter integridade do histórico clínico
            em.merge(u);
        }
    }

    public List<Utilizador> listarTodosUtilizadores() {
        return em.createQuery("SELECT u FROM Utilizador u WHERE u.ativo = true ORDER BY u.nomeCompleto", Utilizador.class).getResultList();
    }

    // --- CRUD PACIENTES ---
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void salvarPaciente(Paciente p) {
        if (p.getId() == null) {
            em.persist(p);
        } else {
            em.merge(p);
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void removerPaciente(Long id) throws NegocioException {
        Long qtdConsultas = em.createQuery("SELECT COUNT(c) FROM Consulta c WHERE c.paciente.id = :id", Long.class)
                .setParameter("id", id).getSingleResult();
        if (qtdConsultas > 0) {
            throw new NegocioException("Não é possível remover paciente com histórico de consultas.");
        }
        Paciente p = em.find(Paciente.class, id);
        if (p != null) em.remove(p);
    }

    // --- FILTRO DE CONSULTAS POR MÉDICO ---
    public List<Consulta> listarConsultasPorMedico(Long medicoId) {
        if (medicoId == null) {
            return em.createQuery("SELECT c FROM Consulta c JOIN FETCH c.paciente JOIN FETCH c.medico", Consulta.class).getResultList();
        }
        return em.createQuery("SELECT c FROM Consulta c JOIN FETCH c.paciente JOIN FETCH c.medico WHERE c.medico.id = :medId", Consulta.class)
                .setParameter("medId", medicoId)
                .getResultList();
    }
}
