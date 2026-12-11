package hospital.model;

public enum Perfil {
    ADMIN("ADMIN"),
    MEDICO("MEDICO"),
    ENFERMEIRO("ENFERMEIRO"),
    FUNCIONARIO("FUNCIONARIO");

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}