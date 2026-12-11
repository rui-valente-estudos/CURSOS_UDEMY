package model;


import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_eventos_idempotencia")
public class EventoProcessado implements Serializable {

    private static final long serialVersionUID = -5339968464868920946L;

	@Id
    @Column(name = "idempotency_key", length = 36)
    private String idempotencyKey;

    @Column(name = "data_processamento")
    private LocalDateTime dataProcessamento;

    public EventoProcessado() {}

    public EventoProcessado(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
        this.dataProcessamento = LocalDateTime.now();
    }

    public String getIdempotencyKey() { return idempotencyKey; }
}
