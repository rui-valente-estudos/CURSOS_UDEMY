package hospital.controller;

import hospital.ejb.ConsultaService;
import hospital.model.Paciente;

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
public class PacienteBean implements Serializable {

    private static final long serialVersionUID = 8914481521776653267L;

	@EJB
    private ConsultaService consultaService;

    private List<Paciente> pacientes;
    private Paciente pacienteSelecionado = new Paciente();

    @PostConstruct
    public void init() {
        carregarPacientes();
    }

    public void carregarPacientes() {
        pacientes = consultaService.listarPacientes();
    }

    public void novoPaciente() {
        pacienteSelecionado = new Paciente();
    }

    public void salvar() {
        consultaService.salvarPaciente(pacienteSelecionado);
        carregarPacientes();
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Ficha do paciente guardada."));
    }

    // Getters e Setters
    public List<Paciente> getPacientes() { return pacientes; }
    public Paciente getPacienteSelecionado() { return pacienteSelecionado; }
    public void setPacienteSelecionado(Paciente pacienteSelecionado) { this.pacienteSelecionado = pacienteSelecionado; }
}
