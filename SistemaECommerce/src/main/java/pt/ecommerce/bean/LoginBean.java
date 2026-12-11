package pt.ecommerce.bean;

import pt.ecommerce.model.Utilizador;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import java.io.IOException;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Named("loginBean")
@SessionScoped
public class LoginBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String email;
    private String password;
    private Utilizador utilizadorLogado;

    @PersistenceContext(unitName = "EcommercePU")
    private EntityManager em;

    public void entrar() {
        FacesContext context = FacesContext.getCurrentInstance();

        try {
            String hashInserido = gerarHashSHA256(this.password);

            this.utilizadorLogado = em.createQuery(
                    "SELECT u FROM Utilizador u JOIN FETCH u.perfil " +
                    "WHERE u.email = :email AND u.passwordHash = :hash AND u.ativo = true",
                    Utilizador.class)
                    .setParameter("email", this.email.trim())
                    .setParameter("hash", hashInserido)
                    .getSingleResult();

            // Guarda o utilizador na sessão HTTP para o SegurancaRotaFilter
            context.getExternalContext().getSessionMap().put("utilizadorLogado", this.utilizadorLogado);

            // Redirecionamento inicial por perfil
            String rotaDestino = "/catalogo/produtos";
            if (isAdmin()) {
                rotaDestino = "/admin/utilizadores";
            } else if (isFuncionario()) {
                rotaDestino = "/vendas/encomendas";
            }

            String contextPath = context.getExternalContext().getRequestContextPath();
            context.getExternalContext().redirect(contextPath + rotaDestino);

        } catch (NoResultException e) {
            context.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR, "Falha no Login", "E-mail ou palavra-passe inválidos."));
        } catch (Exception e) {
            e.printStackTrace();
            context.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR, "Erro Técnico", e.getMessage()));
        }
    }

    public void sair() {
        FacesContext context = FacesContext.getCurrentInstance();
        try {
            this.utilizadorLogado = null;
            context.getExternalContext().invalidateSession();
            String contextPath = context.getExternalContext().getRequestContextPath();
            context.getExternalContext().redirect(contextPath + "/entrar");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String gerarHashSHA256(String texto) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = digest.digest(texto.getBytes(StandardCharsets.UTF_8));
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashBytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }

    // Permissões hierárquicas: ADMIN tem acesso a tudo!
    public boolean isLogado() {
        return utilizadorLogado != null;
    }

    public boolean isAdmin() {
        return isLogado() && "ADMIN".equalsIgnoreCase(utilizadorLogado.getPerfil().getNome());
    }

    public boolean isFuncionario() {
        return isAdmin() || (isLogado() && "FUNCIONARIO".equalsIgnoreCase(utilizadorLogado.getPerfil().getNome()));
    }

    public boolean isCliente() {
        return isAdmin() || isFuncionario() || (isLogado() && "CLIENTE".equalsIgnoreCase(utilizadorLogado.getPerfil().getNome()));
    }

    // Getters e Setters
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Utilizador getUtilizadorLogado() { return utilizadorLogado; }
}
