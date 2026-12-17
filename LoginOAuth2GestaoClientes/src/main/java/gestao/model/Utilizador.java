package gestao.model;


import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "utilizador")
public class Utilizador implements Serializable {
	
    private static final long serialVersionUID = -960960368683145882L;

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String perfil; // "ADMIN" ou "FUNCIONARIO"

    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(perfil); }
    public boolean isFuncionario() { return "FUNCIONARIO".equalsIgnoreCase(perfil); }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getPerfil() { return perfil; }
    public void setPerfil(String perfil) { this.perfil = perfil; }
}
