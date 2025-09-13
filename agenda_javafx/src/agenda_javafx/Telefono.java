/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package agenda_javafx;

/**
 *
 * @author Asus TUF
 */
import java.util.Objects;

public class Telefono {
    private Integer id;
    private Integer personaId;
    private String telefono;

    public Telefono() {}

    public Telefono(Integer id, Integer personaId, String telefono) {
        this.id = id;
        this.personaId = personaId;
        this.telefono = telefono;
    }

    public Telefono(Integer personaId, String telefono) {
        this(null, personaId, telefono);
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getPersonaId() { return personaId; }
    public void setPersonaId(Integer personaId) { this.personaId = personaId; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Telefono)) return false;
        Telefono telefono1 = (Telefono) o;
        return Objects.equals(id, telefono1.id) &&
               Objects.equals(personaId, telefono1.personaId) &&
               Objects.equals(telefono, telefono1.telefono);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, personaId, telefono);
    }

    @Override
    public String toString() {
        return "Telefono{" + "id=" + id + ", personaId=" + personaId + ", telefono='" + telefono + '\'' + '}';
    }
}
