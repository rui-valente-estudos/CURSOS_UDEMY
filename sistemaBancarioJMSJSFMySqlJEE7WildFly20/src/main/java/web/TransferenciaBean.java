package web;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;

import model.Conta;
import model.Transferencia;
import service.TransferenciaService;

@Named
@ViewScoped
public class TransferenciaBean implements Serializable {

	private static final long serialVersionUID = -1776912096752168661L;

	@EJB
    private TransferenciaService transferenciaService;

    private Long idContaOrigem;
    private Long idContaDestino;
    private BigDecimal valor;
    private LocalDate dataAgendamento;
    private List<Transferencia> historico;
    private List<Conta> contasDisponiveis;
    private String novoNumeroConta;
    private String novoTitular;
    private BigDecimal novoSaldo;
    private String dataToStringAgendamento;
    
    @PostConstruct
    public void init() {
        dataAgendamento = LocalDate.now();
        carregarDados();
        inicializarFormulario();
    }

 // Método centralizado para definir os valores iniciais do formulário
    private void inicializarFormulario() {
        this.dataAgendamento = LocalDate.now();
        this.valor = new BigDecimal(1); // Ou defina um valor padrão, ex: new BigDecimal("100.00")

        // Pré-seleciona a 1.ª conta como origem e a 2.ª como destino (se existirem na base de dados)
        if (contasDisponiveis != null && !contasDisponiveis.isEmpty()) {
            this.idContaOrigem = contasDisponiveis.get(0).getId();

            if (contasDisponiveis.size() > 1) {
                this.idContaDestino = contasDisponiveis.get(1).getId();
            } else {
                this.idContaDestino = null;
            }
        } else {
            this.idContaOrigem = null;
            this.idContaDestino = null;
        }
    }
    
    public void carregarDados() {
        contasDisponiveis = transferenciaService.listarContas();
        historico = transferenciaService.listarTodas();
    }

    public void executar() {
        try {
            if (idContaOrigem != null && idContaOrigem.equals(idContaDestino)) {
                throw new Exception("A conta de origem e destino não podem ser iguais.");
            }
            if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
                throw new Exception("O valor da transferência deve ser superior a zero.");
            }
            transferenciaService.solicitarTransferencia(idContaOrigem, idContaDestino, valor, dataAgendamento);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Operação registada com sucesso."));
            
            valor = null;
            dataAgendamento = LocalDate.now();
            // 2. Atualiza os saldos das contas e o histórico
            carregarDados();
            // 3. Reinicializa os campos do formulário (idContaOrigem, idContaDestino, valor e data)
            inicializarFormulario();
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro na operação", e.getMessage()));
        }
    }
    
    public void cancelar(Long transferenciaId) {
    	if(transferenciaId == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
    		   FacesContext.getCurrentInstance().addMessage(null,
    	                new FacesMessage(FacesMessage.SEVERITY_WARN, "Cancelada", "A transferência agendada foi cancelada."));
    	            carregarDados();
    	}else {
            try {
                transferenciaService.cancelarTransferencia(transferenciaId);
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "Cancelada", "A transferência agendada foi cancelada."));
                carregarDados();
            } catch (Exception e) {
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage()));
            }	
    	}
    }
    
    

    // Atualize o switch de cores para incluir o estado CANCELADA
    public String obterCorEstado(String status) {
        switch (status) {
            case "CONCLUIDA": return "success";
            case "AGENDADA": return "info";
            case "EM_ANALISE_FRAUDE": return "warning";
            case "FALHA_SALDO_INSUFICIENTE": return "danger";
            case "CANCELADA": return "secondary";
            default: return "secondary";
        }
    }

    
    public void salvarNovaConta() {
        try {
            transferenciaService.criarConta(novoNumeroConta, novoTitular, novoSaldo);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Conta Criada", "A nova conta bancária está pronta a utilizar."));

            // Limpa os campos do modal e recarrega os menus suspensos
            novoNumeroConta = null;
            novoTitular = null;
            novoSaldo = null;
            carregarDados();
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro ao criar conta", e.getMessage()));
        }
    }
    
    // Getters e Setters para idContaOrigem, idContaDestino, valor, dataAgendamento e historico
    
	public TransferenciaService getTransferenciaService() {
		return transferenciaService;
	}

	public void setTransferenciaService(TransferenciaService transferenciaService) {
		this.transferenciaService = transferenciaService;
	}

	public Long getIdContaOrigem() {
		return idContaOrigem;
	}

	public void setIdContaOrigem(Long idContaOrigem) {
		this.idContaOrigem = idContaOrigem;
	}

	public Long getIdContaDestino() {
		return idContaDestino;
	}

	public void setIdContaDestino(Long idContaDestino) {
		this.idContaDestino = idContaDestino;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public void setValor(BigDecimal valor) {
		this.valor = valor;
	}

	public LocalDate getDataAgendamento() {
		return dataAgendamento;
	}
	

	public void setDataAgendamento(LocalDate dataAgendamento) {
		this.dataAgendamento = dataAgendamento;
		setDataToStringAgendamento(dataAgendamento.toString());
	}

	public List<Transferencia> getHistorico() {
		return historico;
	}

	public void setHistorico(List<Transferencia> historico) {
		this.historico = historico;
	}

	public List<Conta> getContasDisponiveis() {
		return contasDisponiveis;
	}

	public void setContasDisponiveis(List<Conta> contasDisponiveis) {
		this.contasDisponiveis = contasDisponiveis;
	}

	public String getNovoNumeroConta() {
		return novoNumeroConta;
	}

	public void setNovoNumeroConta(String novoNumeroConta) {
		this.novoNumeroConta = novoNumeroConta;
	}

	public String getNovoTitular() {
		return novoTitular;
	}

	public void setNovoTitular(String novoTitular) {
		this.novoTitular = novoTitular;
	}

	public BigDecimal getNovoSaldo() {
		return novoSaldo;
	}

	public void setNovoSaldo(BigDecimal novoSaldo) {
		this.novoSaldo = novoSaldo;
	}

	public String getDataToStringAgendamento() {
		return dataToStringAgendamento;
	}

	public void setDataToStringAgendamento(String dataToStringAgendamento) {
		this.dataToStringAgendamento = dataToStringAgendamento;
	}
    
}
