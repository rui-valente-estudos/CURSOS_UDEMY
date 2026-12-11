package hospital.controller;

import hospital.ejb.UtilizadorService;
import hospital.exception.NegocioException;
import hospital.model.Perfil;
import hospital.model.Utilizador;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import java.io.Serializable;

@Named
@SessionScoped
public class LoginBean implements Serializable {

    private static final long serialVersionUID = -1589949040228928571L;
	private String username;
    private String password;
    private Utilizador utilizadorLogado;

    @EJB
    private UtilizadorService utilizadorService;

    public String autenticar() {
        try {
            utilizadorLogado = utilizadorService.autenticar(username, password);
            return "pretty:dashboard";
        } catch (NegocioException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Acesso Negado", e.getMessage()));
            return null;
        }
    }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "pretty:login";
    }

    public boolean isLogado() { return utilizadorLogado != null; }
    
    public boolean isMedico() { 
    	return isLogado() && utilizadorLogado.getPerfil() == Perfil.MEDICO;
    }
    
    public boolean isEnfermeiro() { 
    	return isLogado() && utilizadorLogado.getPerfil() == Perfil.ENFERMEIRO;
    }

    // Getters e Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Utilizador getUtilizadorLogado() { return utilizadorLogado; }
}