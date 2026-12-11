package web;


import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

import model.DlqMensagem;
import service.PagamentoService;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class DlqBean implements Serializable {

    private static final long serialVersionUID = 964698430750521258L;

	@Inject
    private PagamentoService service;

    private List<DlqMensagem> mensagensFalhadas;
    private DlqMensagem mensagemSelecionada;

    @PostConstruct
    public void init() {
        carregarDlq();
    }

    public void carregarDlq() {
        mensagensFalhadas = service.listarDlqPendentes();
    }

    public void reprocessar() {
        if (mensagemSelecionada == null) return;
        service.reprocessarDlq(mensagemSelecionada);
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Reprocessado", "Mensagem corrigida reenviada via Outbox!"));
        carregarDlq();
    }

    public List<DlqMensagem> getMensagensFalhadas() { return mensagensFalhadas; }
    public DlqMensagem getMensagemSelecionada() { return mensagemSelecionada; }
    public void setMensagemSelecionada(DlqMensagem mensagemSelecionada) { this.mensagemSelecionada = mensagemSelecionada; }
}
