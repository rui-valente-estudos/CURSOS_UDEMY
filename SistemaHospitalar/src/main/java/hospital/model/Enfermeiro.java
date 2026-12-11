package hospital.model;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "enfermeiro")
public class Enfermeiro implements Serializable {
    private static final long serialVersionUID = -5389697237858476829L;

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @Column(name = "cedula_ordem", unique = true)
    private String cedulaOrdem;

    private String setor;

    @OneToOne
    @JoinColumn(name = "utilizador_id")
    private Utilizador utilizador;
    
    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCedulaOrdem() { return cedulaOrdem; }
    public void setCedulaOrdem(String cedulaOrdem) { this.cedulaOrdem = cedulaOrdem; }
    public String getSetor() { return setor; }
    public void setSetor(String setor) { this.setor = setor; }
    public Utilizador getUtilizador() { return utilizador; }
    public void setUtilizador(Utilizador utilizador) { this.utilizador = utilizador; }
     
    
}
