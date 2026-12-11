package model;

import java.io.Serializable;
import javax.persistence.*;

@Entity
public class Mensagem implements Serializable {
    private static final long serialVersionUID = 7940067282574845127L;
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String texto;

    public Mensagem() {}
    public Mensagem(String texto) { this.texto = texto; }
    
    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
}