package model;


import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_dlq_mensagens")
public class DlqMensagem implements Serializable {

    private static final long serialVersionUID = 6560804002521921037L;

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "topico_origem")
    private String topicoOrigem;

    @Column(name = "chave_mensagem")
    private String chaveMensagem;

    @Column(name = "payload_json", columnDefinition = "TEXT")
    private String payloadJson;

    @Column(name = "motivo_erro")
    private String motivoErro;

    private boolean reprocessada = false;

    @Column(name = "data_falha")
    private LocalDateTime dataFalha = LocalDateTime.now();

    public Long getId() { return id; }
    public String getTopicoOrigem() { return topicoOrigem; }
    public void setTopicoOrigem(String topicoOrigem) { this.topicoOrigem = topicoOrigem; }
    public String getChaveMensagem() { return chaveMensagem; }
    public void setChaveMensagem(String chaveMensagem) { this.chaveMensagem = chaveMensagem; }
    public String getPayloadJson() { return payloadJson; }
    public void setPayloadJson(String payloadJson) { this.payloadJson = payloadJson; }
    public String getMotivoErro() { return motivoErro; }
    public void setMotivoErro(String motivoErro) { this.motivoErro = motivoErro; }
    public boolean isReprocessada() { return reprocessada; }
    public void setReprocessada(boolean reprocessada) { this.reprocessada = reprocessada; }
    public LocalDateTime getDataFalha() { return dataFalha; }
}
