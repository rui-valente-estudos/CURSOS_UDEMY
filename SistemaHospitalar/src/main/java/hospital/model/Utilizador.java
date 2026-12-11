package hospital.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "utilizador")
@Inheritance(strategy = InheritanceType.JOINED)
public class Utilizador implements Serializable {


    private static final long serialVersionUID = 5806001320153275595L;

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(name = "nome_completo", nullable = false, length = 100)
    private String nomeCompleto;

    @Column(nullable = false, length = 100)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Perfil perfil;

    @Column(nullable = false)
    private Boolean ativo = true;

    public Utilizador() {
    }

    public Utilizador(String username, String password, String nomeCompleto, String email, Perfil perfil) {
        this.username = username;
        this.password = password;
        this.nomeCompleto = nomeCompleto;
        this.email = email;
        this.perfil = perfil;
        this.ativo = true;
    }

    // Métodos auxiliares de verificação de perfil
    public boolean isAdmin() {
        return Perfil.ADMIN.equals(this.perfil);
    }

    public boolean isMedico() {
        return Perfil.MEDICO.equals(this.perfil);
    }

    public boolean isEnfermeiro() {
        return Perfil.ENFERMEIRO.equals(this.perfil);
    }

    public boolean isFuncionario() {
        return Perfil.FUNCIONARIO.equals(this.perfil);
    }

    
    

    public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getNomeCompleto() {
		return nomeCompleto;
	}

	public void setNomeCompleto(String nomeCompleto) {
		this.nomeCompleto = nomeCompleto;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Perfil getPerfil() {
		return perfil;
	}

	public void setPerfil(Perfil perfil) {
		this.perfil = perfil;
	}

	public Boolean getAtivo() {
		return ativo;
	}

	public void setAtivo(Boolean ativo) {
		this.ativo = ativo;
	}

	@Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Utilizador)) return false;
        Utilizador that = (Utilizador) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}