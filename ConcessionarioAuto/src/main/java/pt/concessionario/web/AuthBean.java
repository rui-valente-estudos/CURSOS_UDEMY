package pt.concessionario.web;


import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;

import pt.concessionario.model.Utilizador;
import pt.concessionario.service.AuthService;

import java.io.Serializable;

@Named
@SessionScoped
public class AuthBean implements Serializable {

    private static final long serialVersionUID = 2300611830215059500L;

	@Inject
    private AuthService authService;

    private String username;
    private String password;
    private Utilizador utilizadorLogado;

    public String login() {
    	FacesContext context = FacesContext.getCurrentInstance();
    	
        Utilizador user = authService.autenticar(username, password);
        if (user != null) {
            this.utilizadorLogado = user;
            this.password = null; // Limpa password da memória
            // Guarda o utilizador na sessão HTTP para o SegurancaRotaFilter
            context.getExternalContext().getSessionMap().put("utilizadorLogado", this.utilizadorLogado);
            return "/index.xhtml?faces-redirect=true";
        } else {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Acesso Negado", "Utilizador ou palavra-passe inválidos."));
            return null;
        }
    }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/login.xhtml?faces-redirect=true";
    }

    public boolean isLogado() {
        return utilizadorLogado != null;
    }

    public boolean isVendedor() {
        return isLogado() && "VENDEDOR".equalsIgnoreCase(utilizadorLogado.getRole());
    }

    public boolean isCliente() {
        return isLogado() && "CLIENTE".equalsIgnoreCase(utilizadorLogado.getRole());
    }

    // Getters e Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Utilizador getUtilizadorLogado() { return utilizadorLogado; }
}

