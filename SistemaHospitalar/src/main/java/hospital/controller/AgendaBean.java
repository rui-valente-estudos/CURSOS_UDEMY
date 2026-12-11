package hospital.controller;


//Adicionar estas importações no topo do AgendaBean.java
import org.primefaces.event.ScheduleEntryMoveEvent;
import org.primefaces.event.ScheduleEntryResizeEvent;

import org.primefaces.event.SelectEvent;
import org.primefaces.model.DefaultScheduleEvent;
import org.primefaces.model.DefaultScheduleModel;
import org.primefaces.model.ScheduleEvent;
import org.primefaces.model.ScheduleModel;
import hospital.ejb.ConsultaService;
import hospital.exception.NegocioException;
import hospital.model.Consulta;
import hospital.model.Medico;
import hospital.model.Paciente;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Named
@ViewScoped
public class AgendaBean implements Serializable {

    private static final long serialVersionUID = -4620575708635398663L;

	@EJB
    private ConsultaService consultaService;
	
	@Inject
	private LoginBean loginBean;

    private ScheduleModel eventModel;
    private Consulta consultaSelecionada = new Consulta();
    private Long medicoId;
    private Long pacienteId;

    private List<Medico> medicos;
    private List<Paciente> pacientes;

    @PostConstruct
    public void init() {
        medicos = consultaService.listarMedicos();
        pacientes = consultaService.listarPacientes();
        carregarEventos();
    }

    public void carregarEventos() {
    	  eventModel = new DefaultScheduleModel();
    	    for (Consulta c : consultaService.listarTodas()) {
    	        String classeCss = "evento-agendada";
    	        if (c.getEstado() == Consulta.EstadoConsulta.CONCLUIDA) {
    	            classeCss = "evento-concluida";
    	        } else if (c.getEstado() == Consulta.EstadoConsulta.CANCELADA) {
    	            classeCss = "evento-cancelada";
    	        }

    	        DefaultScheduleEvent<?> event = DefaultScheduleEvent.builder()
    	            .title("[" + c.getEstado() + "] " + c.getPaciente().getNome() + " - Dr(a). " + c.getMedico().getNome())
    	            .startDate(toLocalDateTime(c.getDataInicio()))
    	            .endDate(toLocalDateTime(c.getDataFim()))
    	            .styleClass(classeCss)
    	            .data(c)
    	            .build();
    	        eventModel.addEvent(event);
    	    }
    }

    public void onDateSelect(SelectEvent<LocalDateTime> selectEvent) {
        consultaSelecionada = new Consulta();
        LocalDateTime inicio = selectEvent.getObject();
        consultaSelecionada.setDataInicio(toDate(inicio));
        consultaSelecionada.setDataFim(toDate(inicio.plusMinutes(30)));
    }

    public void onEventSelect(SelectEvent<ScheduleEvent<?>> selectEvent) {
        consultaSelecionada = (Consulta) selectEvent.getObject().getData();
        medicoId = consultaSelecionada.getMedico().getId();
        pacienteId = consultaSelecionada.getPaciente().getId();
    }

    public void salvarConsulta() {
        try {
            Medico m = medicos.stream().filter(x -> x.getId().equals(medicoId)).findFirst().orElse(null);
            Paciente p = pacientes.stream().filter(x -> x.getId().equals(pacienteId)).findFirst().orElse(null);
            consultaSelecionada.setMedico(m);
            consultaSelecionada.setPaciente(p);

            consultaService.agendar(consultaSelecionada);
            carregarEventos();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Consulta marcada e alerta JMS enviado!"));
        } catch (NegocioException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", e.getMessage()));
        }
    }
    
    
    public void cancelarConsulta() {
        if (!loginBean.isMedico()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Acesso Negado", "Apenas médicos podem cancelar consultas."));
            return;
        }
        try {
            consultaSelecionada.setEstado(Consulta.EstadoConsulta.CANCELADA);
            consultaService.agendar(consultaSelecionada);
            carregarEventos();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Cancelada", "A consulta foi cancelada com sucesso."));
        } catch (NegocioException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage()));
        }
    }


    public void concluirConsulta() {
        if (!loginBean.isMedico()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Acesso Negado", "Apenas médicos podem concluir consultas."));
            return;
        }
        try {
            Medico m = medicos.stream().filter(x -> x.getId().equals(medicoId)).findFirst().orElse(null);
            Paciente p = pacientes.stream().filter(x -> x.getId().equals(pacienteId)).findFirst().orElse(null);
            consultaSelecionada.setMedico(m);
            consultaSelecionada.setPaciente(p);
            consultaSelecionada.setEstado(Consulta.EstadoConsulta.CONCLUIDA);

            consultaService.agendar(consultaSelecionada);
            carregarEventos();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Concluída", "Consulta marcada como concluída."));
        } catch (NegocioException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage()));
        }
    }
    
    public void onEventMove(ScheduleEntryMoveEvent event) {
        Consulta c = (Consulta) event.getScheduleEvent().getData();
        try {
            // Bloqueia alteração de consultas já concluídas ou canceladas
            if (c.getEstado() != Consulta.EstadoConsulta.AGENDADA) {
                carregarEventos();
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "Ação Bloqueada", "Apenas consultas agendadas podem ser movidas."));
                return;
            }

            // O PrimeFaces 8 já atualiza as datas no ScheduleEvent; basta sincronizar com a entidade JPA
            c.setDataInicio(toDate(event.getScheduleEvent().getStartDate()));
            c.setDataFim(toDate(event.getScheduleEvent().getEndDate()));

            consultaService.agendar(c);
            carregarEventos();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Reagendada", "Novo horário guardado e alerta JMS enviado."));
        } catch (NegocioException e) {
            // Se houver conflito de horário do médico, repõe o evento na posição original
            carregarEventos();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Conflito de Horário", e.getMessage()));
        }
    }

    
    public void onEventResize(ScheduleEntryResizeEvent event) {
        Consulta c = (Consulta) event.getScheduleEvent().getData();
        try {
            if (c.getEstado() != Consulta.EstadoConsulta.AGENDADA) {
                carregarEventos();
                return;
            }

            c.setDataInicio(toDate(event.getScheduleEvent().getStartDate()));
            c.setDataFim(toDate(event.getScheduleEvent().getEndDate()));

            consultaService.agendar(c);
            carregarEventos();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Duração Atualizada", "Horário de fim atualizado com sucesso."));
        } catch (NegocioException e) {
            carregarEventos();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Conflito de Horário", e.getMessage()));
        }
    }
    
    private LocalDateTime toLocalDateTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    private Date toDate(LocalDateTime ldt) {
        return Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
    }

    // Getters e Setters
    public ScheduleModel getEventModel() { return eventModel; }
    public Consulta getConsultaSelecionada() { return consultaSelecionada; }
    public void setConsultaSelecionada(Consulta consultaSelecionada) { this.consultaSelecionada = consultaSelecionada; }
    public Long getMedicoId() { return medicoId; }
    public void setMedicoId(Long medicoId) { this.medicoId = medicoId; }
    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }
    public List<Medico> getMedicos() { return medicos; }
    public List<Paciente> getPacientes() { return pacientes; }
}