package model;


import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_outbox")
public class OutboxEvent implements Serializable {

    private static final long serialVersionUID = 8827110797214431409L;

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String topico;
    private String chave;

    @Column(columnDefinition = "TEXT")
    private String payload;

    private boolean enviado = false;

    @Column(name = "data_criacao")
    private LocalDateTime dataCriacao = LocalDateTime.now();

    public OutboxEvent() {}

    public OutboxEvent(String topico, String chave, String payload) {
        this.topico = topico;
        this.chave = chave;
        this.payload = payload;
    }

    public Long getId() { return id; }
    public String getTopico() { return topico; }
    public String getChave() { return chave; }
    public String getPayload() { return payload; }
    public boolean isEnviado() { return enviado; }
    public void setEnviado(boolean enviado) { this.enviado = enviado; }
}
