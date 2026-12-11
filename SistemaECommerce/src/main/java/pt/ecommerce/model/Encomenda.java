package pt.ecommerce.model;

import javax.persistence.*;
import javax.xml.bind.annotation.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "encomenda")
@XmlRootElement(name = "encomenda")
@XmlAccessorType(XmlAccessType.FIELD)
public class Encomenda implements Serializable {


    private static final long serialVersionUID = -3494937207861473264L;

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_encomenda", nullable = false, unique = true)
    private String codigoEncomenda;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cliente_id", nullable = false)
    @XmlTransient
    private Utilizador cliente;

    @Column(name = "data_encomenda")
    private LocalDateTime dataEncomenda = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoEncomenda estado = EstadoEncomenda.PENDENTE;

    @Column(name = "valor_total", nullable = false)
    private BigDecimal valorTotal;

    @Column(name = "morada_entrega", nullable = false)
    private String moradaEntrega;

    @OneToMany(mappedBy = "encomenda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemEncomenda> itens = new ArrayList<>();

    @OneToOne(mappedBy = "encomenda", cascade = CascadeType.ALL)
    private Fatura fatura;

    @OneToOne(mappedBy = "encomenda", cascade = CascadeType.ALL)
    private Envio envio;

    public Encomenda() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigoEncomenda() { return codigoEncomenda; }
    public void setCodigoEncomenda(String codigoEncomenda) { this.codigoEncomenda = codigoEncomenda; }
    public Utilizador getCliente() { return cliente; }
    public void setCliente(Utilizador cliente) { this.cliente = cliente; }
    public LocalDateTime getDataEncomenda() { return dataEncomenda; }
    public void setDataEncomenda(LocalDateTime dataEncomenda) { this.dataEncomenda = dataEncomenda; }
    public EstadoEncomenda getEstado() { return estado; }
    public void setEstado(EstadoEncomenda estado) { this.estado = estado; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public String getMoradaEntrega() { return moradaEntrega; }
    public void setMoradaEntrega(String moradaEntrega) { this.moradaEntrega = moradaEntrega; }
    public List<ItemEncomenda> getItens() { return itens; }
    public void setItens(List<ItemEncomenda> itens) { this.itens = itens; }
    public Fatura getFatura() { return fatura; }
    public void setFatura(Fatura fatura) { this.fatura = fatura; }
    public Envio getEnvio() { return envio; }
    public void setEnvio(Envio envio) { this.envio = envio; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Encomenda encomenda = (Encomenda) o;
        return Objects.equals(id, encomenda.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
