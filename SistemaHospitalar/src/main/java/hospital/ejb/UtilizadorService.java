package hospital.ejb;

import hospital.exception.NegocioException;
import hospital.model.Enfermeiro;
import hospital.model.Medico;
import hospital.model.Perfil;
import hospital.model.Utilizador;

import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.List;

@Stateless
public class UtilizadorService {

    @PersistenceContext(unitName = "HospitalPU")
    private EntityManager em;

    /**
     * Autentica um utilizador verificando username, password e se a conta está ativa.
     */
    public Utilizador autenticar(String username, String password) throws NegocioException {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new NegocioException("O utilizador e a palavra-passe são obrigatórios.");
        }

        try {
            Utilizador utilizador = em.createQuery(
                "SELECT u FROM Utilizador u WHERE u.username = :username", Utilizador.class)
                .setParameter("username", username.trim())
                .getSingleResult();

            if (!utilizador.getAtivo()) {
                throw new NegocioException("Esta conta encontra-se desativada. Contacte a administração.");
            }

            // Valida tanto em texto simples (dados iniciais SQL) como em hash SHA-256
            String hashInput = gerarHashSHA256(password);
            if (!utilizador.getPassword().equals(password) && !utilizador.getPassword().equals(hashInput)) {
                throw new NegocioException("Credenciais inválidas.");
            }

            return utilizador;
        } catch (NoResultException e) {
            throw new NegocioException("Credenciais inválidas.");
        }
    }

    /**
     * Regista um novo Médico e cria automaticamente a sua conta de acesso.
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Medico registarMedico(Medico medico, String username, String password) throws NegocioException {
        validarUsernameDisponivel(username);

        Utilizador u = new Utilizador();
        u.setUsername(username.trim());
        u.setPassword(gerarHashSHA256(password));
        u.setPerfil(Perfil.MEDICO);
        u.setAtivo(true);
        em.persist(u);

        medico.setUtilizador(u);
        em.persist(medico);
        return medico;
    }

    /**
     * Regista um novo Enfermeiro e cria automaticamente a sua conta de acesso.
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Enfermeiro registarEnfermeiro(Enfermeiro enfermeiro, String username, String password) throws NegocioException {
        validarUsernameDisponivel(username);

        Utilizador u = new Utilizador();
        u.setUsername(username.trim());
        u.setPassword(gerarHashSHA256(password));
        u.setPerfil(Perfil.ENFERMEIRO);
        u.setAtivo(true);
        em.persist(u);

        enfermeiro.setUtilizador(u);
        em.persist(enfermeiro);
        return enfermeiro;
    }

    /**
     * Altera a palavra-passe de um utilizador validando a palavra-passe atual.
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void alterarPassword(Long utilizadorId, String passwordAtual, String novaPassword) throws NegocioException {
        Utilizador u = em.find(Utilizador.class, utilizadorId);
        if (u == null) {
            throw new NegocioException("Utilizador não encontrado.");
        }

        String hashAtual = gerarHashSHA256(passwordAtual);
        if (!u.getPassword().equals(passwordAtual) && !u.getPassword().equals(hashAtual)) {
            throw new NegocioException("A palavra-passe atual está incorreta.");
        }

        if (novaPassword == null || novaPassword.length() < 6) {
            throw new NegocioException("A nova palavra-passe deve ter pelo menos 6 caracteres.");
        }

        u.setPassword(gerarHashSHA256(novaPassword));
        em.merge(u);
    }

    /**
     * Ativa ou desativa o acesso de um utilizador ao sistema.
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void alterarEstadoAtivo(Long utilizadorId, boolean ativo) throws NegocioException {
        Utilizador u = em.find(Utilizador.class, utilizadorId);
        if (u == null) {
            throw new NegocioException("Utilizador não encontrado.");
        }
        u.setAtivo(ativo);
        em.merge(u);
    }

    /**
     * Obtém os dados clínicos do Médico associado a um Utilizador.
     */
    public Medico buscarMedicoPorUtilizador(Long utilizadorId) {
        try {
            return em.createQuery(
                "SELECT m FROM Medico m WHERE m.utilizador.id = :uid", Medico.class)
                .setParameter("uid", utilizadorId)
                .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    /**
     * Obtém os dados do Enfermeiro associado a um Utilizador.
     */
    public Enfermeiro buscarEnfermeiroPorUtilizador(Long utilizadorId) {
        try {
            return em.createQuery(
                "SELECT e FROM Enfermeiro e WHERE e.utilizador.id = :uid", Enfermeiro.class)
                .setParameter("uid", utilizadorId)
                .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public List<Utilizador> listarTodos() {
        return em.createQuery("SELECT u FROM Utilizador u ORDER BY u.username", Utilizador.class)
                 .getResultList();
    }

    public Utilizador buscarPorId(Long id) {
        return em.find(Utilizador.class, id);
    }

    private void validarUsernameDisponivel(String username) throws NegocioException {
        if (username == null || username.trim().isEmpty()) {
            throw new NegocioException("O nome de utilizador é obrigatório.");
        }
        Long count = em.createQuery(
            "SELECT COUNT(u) FROM Utilizador u WHERE u.username = :username", Long.class)
            .setParameter("username", username.trim())
            .getSingleResult();

        if (count > 0) {
            throw new NegocioException("O nome de utilizador '" + username + "' já se encontra em uso.");
        }
    }

    /**
     * Gera um hash SHA-256 codificado em Base64 usando apenas APIs nativas do JDK 8.
     */
    public String gerarHashSHA256(String texto) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(texto.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erro ao encriptar palavra-passe.", e);
        }
    }
}
