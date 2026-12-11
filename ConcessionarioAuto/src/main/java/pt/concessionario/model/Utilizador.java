package pt.concessionario.model;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "utilizadores")
public class Utilizador implements Serializable {

    private static final long serialVersionUID = 592585934753740950L;

	@Id
    @Column(length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 20)
    private String role; // VENDEDOR ou CLIENTE

    @OneToOne(mappedBy = "utilizador", cascade = CascadeType.ALL)
    private Cliente cliente;

    public Utilizador() {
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
}
