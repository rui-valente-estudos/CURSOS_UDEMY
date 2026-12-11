package pt.ecommerce.bean;

import pt.ecommerce.exception.NegocioException;
import pt.ecommerce.model.*;
import pt.ecommerce.service.EncomendaService;
import pt.ecommerce.service.LogisticaService;
import pt.ecommerce.service.UtilizadorService;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class LogisticaBean implements Serializable {

    private static final long serialVersionUID = -8407761763361759308L;

	@Inject
    private LogisticaService logisticaService;

    @Inject
    private EncomendaService encomendaService;

    @Inject
    private UtilizadorService utilizadorService;

    private List<Encomenda> encomendasProntasEnvio;
    private List<Envio> listaEnvios;
    private List<Entrega> listaEntregas;

    private Envio novoEnvio;
    private String codigoRastreioEntrega;
    private String recebidoPor;
    private String observacoesEntrega;

    @PostConstruct
    public void init() {
        carregarDados();
        novoEnvio = new Envio();
    }

    private void carregarDados() {
        encomendasProntasEnvio = encomendaService.listarPorEstado(EstadoEncomenda.PAGO);
        listaEnvios = logisticaService.listarTodosEnvios();
        listaEntregas = logisticaService.listarTodasEntregas();
    }

    public void registarEnvio() {
        try {
            String emailLogado = FacesContext.getCurrentInstance().getExternalContext().getRemoteUser();
            Funcionario func = utilizadorService.buscarFuncionarioPorEmail(emailLogado);
            if (func == null) {
                throw new NegocioException("O utilizador atual não possui ficha de funcionário associada.");
            }
            novoEnvio.setFuncionario(func);
            logisticaService.registarEnvio(novoEnvio);

            novoEnvio = new Envio();
            carregarDados();
            addMessage(FacesMessage.SEVERITY_INFO, "Envio Registado", "A encomenda foi marcada como ENVIADA.");
        } catch (NegocioException e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage());
        }
    }

    public void registarEntrega() {
        try {
            logisticaService.concluirEntrega(codigoRastreioEntrega, recebidoPor, observacoesEntrega);
            codigoRastreioEntrega = "";
            recebidoPor = "";
            observacoesEntrega = "";
            carregarDados();
            addMessage(FacesMessage.SEVERITY_INFO, "Entrega Confirmada", "Encomenda concluída com sucesso.");
        } catch (NegocioException e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage());
        }
    }

    private void addMessage(FacesMessage.Severity sev, String sum, String det) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(sev, sum, det));
    }

    // Getters e Setters
    public List<Encomenda> getEncomendasProntasEnvio() { return encomendasProntasEnvio; }
    public List<Envio> getListaEnvios() { return listaEnvios; }
    public List<Entrega> getListaEntregas() { return listaEntregas; }
    public Envio getNovoEnvio() { return novoEnvio; }
    public String getCodigoRastreioEntrega() { return codigoRastreioEntrega; }
    public void setCodigoRastreioEntrega(String codigoRastreioEntrega) { this.codigoRastreioEntrega = codigoRastreioEntrega; }
    public String getRecebidoPor() { return recebidoPor; }
    public void setRecebidoPor(String recebidoPor) { this.recebidoPor = recebidoPor; }
    public String getObservacoesEntrega() { return observacoesEntrega; }
    public void setObservacoesEntrega(String observacoesEntrega) { this.observacoesEntrega = observacoesEntrega; }
}
