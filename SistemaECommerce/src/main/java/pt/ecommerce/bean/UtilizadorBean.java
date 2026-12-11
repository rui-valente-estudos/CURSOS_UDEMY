package pt.ecommerce.bean;

import pt.ecommerce.exception.NegocioException;
import pt.ecommerce.model.Perfil;
import pt.ecommerce.model.Utilizador;
import pt.ecommerce.service.UtilizadorService;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named("utilizadorBean")
@ViewScoped
public class UtilizadorBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private UtilizadorService utilizadorService;

    private List<Utilizador> utilizadores;
    private List<Utilizador> utilizadoresFiltrados;
    private List<Perfil> perfis;

    private Utilizador utilizadorSelecionado;
    private String novaPassword;

    @PostConstruct
    public void init() {
        carregarDados();
        prepararNovo(); // Garante que utilizadorSelecionado e o seu Perfil nunca são null
    }


    public void carregarDados() {
        this.utilizadores = utilizadorService.listarTodos();
        this.perfis = utilizadorService.listarPerfis();
    }

    public void prepararNovo() {
        this.utilizadorSelecionado = new Utilizador();
        this.utilizadorSelecionado.setAtivo(true);
        this.utilizadorSelecionado.setPerfil(new Perfil());
        this.novaPassword = null;
    }

    public void prepararEdicao(Utilizador u) {
    	 this.utilizadorSelecionado = u;
    	 
    	 if(utilizadorSelecionado != null) {
     	    if (this.utilizadorSelecionado.getPerfil() == null) {
    	        this.utilizadorSelecionado.setPerfil(new Perfil());
    	    }    		 
    	 }

        this.novaPassword = null; // Fica vazio para manter a atual caso não seja alterada
        this.utilizadorSelecionado = u;

    }

    public void guardar() {
        try {
            utilizadorService.guardar(utilizadorSelecionado, novaPassword);
            carregarDados();
            adicionarMensagem(FacesMessage.SEVERITY_INFO, "Sucesso", "Utilizador guardado com sucesso!");
        } catch (NegocioException e) {
            adicionarMensagem(FacesMessage.SEVERITY_WARN, "Validação", e.getMessage());
            FacesContext.getCurrentInstance().validationFailed();
        } catch (Exception e) {
            adicionarMensagem(FacesMessage.SEVERITY_ERROR, "Erro", "Erro inesperado ao guardar utilizador.");
            FacesContext.getCurrentInstance().validationFailed();
        }
    }

    public void eliminar(Utilizador u) {
    	if(u != null) {
            try {
                utilizadorService.eliminar(u.getId());
                carregarDados();
                adicionarMensagem(FacesMessage.SEVERITY_INFO, "Eliminado", "Utilizador removido com sucesso.");
            } catch (NegocioException e) {
                adicionarMensagem(FacesMessage.SEVERITY_ERROR, "Operação Bloqueada", e.getMessage());
            }	
    	}
    }

    private void adicionarMensagem(FacesMessage.Severity severidade, String resumo, String detalhe) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severidade, resumo, detalhe));
    }

    // Getters e Setters
    public List<Utilizador> getUtilizadores() { return utilizadores; }
    public List<Utilizador> getUtilizadoresFiltrados() { return utilizadoresFiltrados; }
    public void setUtilizadoresFiltrados(List<Utilizador> utilizadoresFiltrados) { this.utilizadoresFiltrados = utilizadoresFiltrados; }
    public List<Perfil> getPerfis() { return perfis; }
    public Utilizador getUtilizadorSelecionado() { return utilizadorSelecionado; }
    public void setUtilizadorSelecionado(Utilizador utilizadorSelecionado) { this.utilizadorSelecionado = utilizadorSelecionado; }
    public String getNovaPassword() { return novaPassword; }
    public void setNovaPassword(String novaPassword) { this.novaPassword = novaPassword; }
}
