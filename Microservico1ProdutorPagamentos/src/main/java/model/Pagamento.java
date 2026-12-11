package model;


import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tb_pagamentos")
public class Pagamento implements Serializable {

    private static final long serialVersionUID = 1652811501928892267L;

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "idempotency_key", unique = true, nullable = false, length = 36)
    private String idempotencyKey;

    private String cliente;

    @Column(name = "email_cliente")
    private String emailCliente;

    private BigDecimal valor;
    private String status;

    @Column(name = "detalhe_processamento")
    private String detalheProcessamento;

    @Column(name = "data_criacao")
    private LocalDateTime dataCriacao;

    @PrePersist
    public void prePersist() {
        if (this.idempotencyKey == null) {
            this.idempotencyKey = UUID.randomUUID().toString();
        }
        this.dataCriacao = LocalDateTime.now();
        this.status = "PENDENTE";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }
    public String getEmailCliente() { return emailCliente; }
    public void setEmailCliente(String emailCliente) { this.emailCliente = emailCliente; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDetalheProcessamento() { return detalheProcessamento; }
    public void setDetalheProcessamento(String detalheProcessamento) { this.detalheProcessamento = detalheProcessamento; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
}
