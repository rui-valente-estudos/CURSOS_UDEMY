package pt.ecommerce.bean;

import pt.ecommerce.model.Funcionario;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class FuncionarioBean implements Serializable {

    private static final long serialVersionUID = 4138426390814024408L;

	@PersistenceContext(unitName = "EcommercePU")
    private EntityManager em;

    private List<Funcionario> funcionarios;
    private Funcionario funcionarioSelecionado;

    @PostConstruct
    public void init() {
        carregarFuncionarios();
        funcionarioSelecionado = new Funcionario();
    }

    private void carregarFuncionarios() {
        funcionarios = em.createQuery(
                "SELECT f FROM Funcionario f JOIN FETCH f.utilizador ORDER BY f.matricula", 
                Funcionario.class)
                .getResultList();
    }

    @Transactional
    public void atualizarDadosLaborais() {
        try {
            em.merge(funcionarioSelecionado);
            carregarFuncionarios();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Atualizado", "Dados laborais do funcionário atualizados."));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Não foi possível atualizar: " + e.getMessage()));
        }
    }

    // Getters e Setters
    public List<Funcionario> getFuncionarios() { return funcionarios; }
    public Funcionario getFuncionarioSelecionado() { return funcionarioSelecionado; }
    public void setFuncionarioSelecionado(Funcionario funcionarioSelecionado) { this.funcionarioSelecionado = funcionarioSelecionado; }
}
