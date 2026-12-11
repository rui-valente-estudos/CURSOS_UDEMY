package hospital.model;

import javax.persistence.*;
import javax.xml.bind.annotation.*;
import java.io.Serializable;

@Entity
@Table(name = "medico")
@XmlRootElement(name = "medico")
@XmlAccessorType(XmlAccessType.FIELD)
public class Medico implements Serializable {
	
    private static final long serialVersionUID = 4284569652740136706L;
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    @Column(name = "cedula_profissional")
    private String cedulaProfissional;
    private String especialidade;
    private String email;

    @OneToOne
    @JoinColumn(name = "utilizador_id")
    @XmlTransient
    private Utilizador utilizador;

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCedulaProfissional() { return cedulaProfissional; }
    public void setCedulaProfissional(String cedulaProfissional) { this.cedulaProfissional = cedulaProfissional; }
    public String getEspecialidade() { return especialidade; }
    public void setEspecialidade(String especialidade) { this.especialidade = especialidade; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Utilizador getUtilizador() { return utilizador; }
    public void setUtilizador(Utilizador utilizador) { this.utilizador = utilizador; }
}