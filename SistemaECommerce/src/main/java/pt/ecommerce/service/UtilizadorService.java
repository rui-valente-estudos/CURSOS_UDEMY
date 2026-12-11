package pt.ecommerce.service;

import pt.ecommerce.exception.NegocioException;
import pt.ecommerce.model.Funcionario;
import pt.ecommerce.model.Perfil;
import pt.ecommerce.model.Utilizador;

import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@Stateless
public class UtilizadorService {

    @PersistenceContext(unitName = "EcommercePU")
    private EntityManager em;

    public List<Utilizador> listarTodos() {
        return em.createQuery("SELECT u FROM Utilizador u JOIN FETCH u.perfil ORDER BY u.nome ASC", Utilizador.class)
                 .getResultList();
    }

    public List<Perfil> listarPerfis() {
        return em.createQuery("SELECT p FROM Perfil p ORDER BY p.id ASC", Perfil.class)
                 .getResultList();
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void guardar(Utilizador utilizador, String novaPassword) throws NegocioException {
    	
    	if (utilizador == null) {
    	        throw new NegocioException("Dados do utilizador não fornecidos.");
    	}
    	if (utilizador.getEmail() == null || utilizador.getEmail().trim().isEmpty()) {
    	       throw new NegocioException("O e-mail é obrigatório.");
    	}
    	if (utilizador.getPerfil() == null || utilizador.getPerfil().getId() == null) {
    	      throw new NegocioException("O perfil de acesso é obrigatório.");
    	}

    	
        // Verifica se já existe outro utilizador com o mesmo e-mail
        Long countEmail = em.createQuery(
                "SELECT COUNT(u) FROM Utilizador u WHERE u.email = :email AND (:id IS NULL OR u.id <> :id)", Long.class)
                .setParameter("email", utilizador.getEmail().trim())
                .setParameter("id", utilizador.getId())
                .getSingleResult();

        if (countEmail > 0) {
            throw new NegocioException("Já existe um utilizador registado com este e-mail.");
        }

        // Associa a referência gerida do Perfil
        Perfil perfilGerido = em.find(Perfil.class, utilizador.getPerfil().getId());
        if (perfilGerido == null) {
            throw new NegocioException("Perfil selecionado inválido.");
        }
        utilizador.setPerfil(perfilGerido);

        if (utilizador.getId() == null) {
            // Novo Utilizador: password obrigatória
            if (novaPassword == null || novaPassword.trim().isEmpty()) {
                throw new NegocioException("A palavra-passe é obrigatória para novos utilizadores.");
            }
            utilizador.setPasswordHash(gerarHashSHA256(novaPassword));
            em.persist(utilizador);
        } else {
            // Edição: só altera o hash se o admin escreveu uma nova password
            if (novaPassword != null && !novaPassword.trim().isEmpty()) {
                utilizador.setPasswordHash(gerarHashSHA256(novaPassword));
            }
            em.merge(utilizador);
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void eliminar(Long id) throws NegocioException {
        Utilizador u = em.find(Utilizador.class, id);
        if (u != null) {
            try {
                em.remove(u);
                em.flush();
            } catch (Exception e) {
                throw new NegocioException("Não é possível eliminar este utilizador pois possui encomendas ou registos associados. Desative a conta em vez de eliminar.");
            }
        }
    }

 // Adicione este método dentro da classe UtilizadorService / UtilizadoresService
    public Funcionario buscarFuncionarioPorEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        try {
            return em.createQuery(
                    "SELECT f FROM Funcionario f JOIN FETCH f.utilizador u JOIN FETCH u.perfil " +
                    "WHERE u.email = :email", Funcionario.class)
                    .setParameter("email", email.trim())
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
    
    private String gerarHashSHA256(String texto) throws NegocioException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new NegocioException("Erro ao encriptar a palavra-passe.");
        }
    }
}
