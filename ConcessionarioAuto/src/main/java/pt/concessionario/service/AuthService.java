package pt.concessionario.service;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;

import pt.concessionario.model.Utilizador;

@Stateless
public class AuthService {

    @PersistenceContext(unitName = "CarSalesPU")
    private EntityManager em;

    public Utilizador autenticar(String username, String password) {
        try {
            return em.createQuery(
                    "SELECT u FROM Utilizador u WHERE u.username = :user AND u.password = :pass", Utilizador.class)
                    .setParameter("user", username)
                    .setParameter("pass", password)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}
