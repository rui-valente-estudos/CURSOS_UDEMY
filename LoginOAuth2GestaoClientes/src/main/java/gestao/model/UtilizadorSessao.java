package gestao.model;


import java.io.Serializable;

public class UtilizadorSessao implements Serializable {

	
	private static final long serialVersionUID = 6202861189434057637L;
	private String nome;
    private String email;
    private String perfil; // "ADMIN" ou "FUNCIONARIO"

    public UtilizadorSessao(String nome, String email, String perfil) {
        this.nome = nome;
        this.email = email;
        this.perfil = perfil;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(this.perfil);
    }

    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getPerfil() { return perfil; }
}
