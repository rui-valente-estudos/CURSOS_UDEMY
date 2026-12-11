package hospital.controller;

import hospital.ejb.UtilizadorService;
import hospital.exception.NegocioException;
import hospital.model.Enfermeiro;
import hospital.model.Medico;
import hospital.model.Utilizador;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class UtilizadorBean implements Serializable {

    private static final long serialVersionUID = -8710160786359779634L;

	@EJB
    private UtilizadorService utilizadorService;

    private List<Utilizador> utilizadores;
    
    private Medico novoMedico = new Medico();
    private String usernameMedico;
    private String passwordMedico;

    private Enfermeiro novoEnfermeiro = new Enfermeiro();
    private String usernameEnfermeiro;
    private String passwordEnfermeiro;

    @PostConstruct
    public void init() {
        carregarUtilizadores();
    }

    public void carregarUtilizadores() {
        utilizadores = utilizadorService.listarTodos();
    }

    public void prepararNovoMedico() {
        novoMedico = new Medico();
        usernameMedico = "";
        passwordMedico = "";
    }

    public void prepararNovoEnfermeiro() {
        novoEnfermeiro = new Enfermeiro();
        usernameEnfermeiro = "";
        passwordEnfermeiro = "";
    }

    public void salvarMedico() {
        try {
            utilizadorService.registarMedico(novoMedico, usernameMedico, passwordMedico);
            carregarUtilizadores();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Médico e conta de acesso registados."));
        } catch (NegocioException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage()));
            FacesContext.getCurrentInstance().validationFailed();
        }
    }

    public void salvarEnfermeiro() {
        try {
            utilizadorService.registarEnfermeiro(novoEnfermeiro, usernameEnfermeiro, passwordEnfermeiro);
            carregarUtilizadores();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Enfermeiro e conta de acesso registados."));
        } catch (NegocioException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage()));
            FacesContext.getCurrentInstance().validationFailed();
        }
    }

    public void alternarEstado(Utilizador u) {
        try {
            utilizadorService.alterarEstadoAtivo(u.getId(), !u.getAtivo());
            carregarUtilizadores();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Estado Atualizado", 
                "Utilizador " + u.getUsername() + " agora está " + (!u.getAtivo() ? "Ativo" : "Inativo") + "."));
        } catch (NegocioException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage()));
        }
    }

    // Getters e Setters
    public List<Utilizador> getUtilizadores() { return utilizadores; }
    public Medico getNovoMedico() { return novoMedico; }
    public void setNovoMedico(Medico novoMedico) { this.novoMedico = novoMedico; }
    public String getUsernameMedico() { return usernameMedico; }
    public void setUsernameMedico(String usernameMedico) { this.usernameMedico = usernameMedico; }
    public String getPasswordMedico() { return passwordMedico; }
    public void setPasswordMedico(String passwordMedico) { this.passwordMedico = passwordMedico; }
    public Enfermeiro getNovoEnfermeiro() { return novoEnfermeiro; }
    public void setNovoEnfermeiro(Enfermeiro novoEnfermeiro) { this.novoEnfermeiro = novoEnfermeiro; }
    public String getUsernameEnfermeiro() { return usernameEnfermeiro; }
    public void setUsernameEnfermeiro(String usernameEnfermeiro) { this.usernameEnfermeiro = usernameEnfermeiro; }
    public String getPasswordEnfermeiro() { return passwordEnfermeiro; }
    public void setPasswordEnfermeiro(String passwordEnfermeiro) { this.passwordEnfermeiro = passwordEnfermeiro; }
}