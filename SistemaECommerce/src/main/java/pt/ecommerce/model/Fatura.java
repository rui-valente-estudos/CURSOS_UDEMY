package pt.ecommerce.model;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "fatura")
public class Fatura implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_fatura", nullable = false, unique = true, length = 30)
    private String numeroFatura;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "encomenda_id", nullable = false, unique = true)
    private Encomenda encomenda;

    @Column(name = "data_emissao")
    private LocalDateTime dataEmissao = LocalDateTime.now();

    @Column(name = "valor_sem_iva", nullable = false)
    private BigDecimal valorSemIva;

    @Column(name = "valor_iva", nullable = false)
    private BigDecimal valorIva;

    @Column(name = "valor_total", nullable = false)
    private BigDecimal valorTotal;

    @Column(name = "nif_cliente", length = 20)
    private String nifCliente;

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumeroFatura() { return numeroFatura; }
    public void setNumeroFatura(String numeroFatura) { this.numeroFatura = numeroFatura; }
    public Encomenda getEncomenda() { return encomenda; }
    public void setEncomenda(Encomenda encomenda) { this.encomenda = encomenda; }
    public LocalDateTime getDataEmissao() { return dataEmissao; }
    public void setDataEmissao(LocalDateTime dataEmissao) { this.dataEmissao = dataEmissao; }
    public BigDecimal getValorSemIva() { return valorSemIva; }
    public void setValorSemIva(BigDecimal valorSemIva) { this.valorSemIva = valorSemIva; }
    public BigDecimal getValorIva() { return valorIva; }
    public void setValorIva(BigDecimal valorIva) { this.valorIva = valorIva; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public String getNifCliente() { return nifCliente; }
    public void setNifCliente(String nifCliente) { this.nifCliente = nifCliente; }
}
