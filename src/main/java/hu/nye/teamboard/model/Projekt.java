package hu.nye.teamboard.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;

/**
 * Projekt, a tagjaival. Egy felhasználó több projektnek is tagja lehet.
 */
@Entity
public class Projekt {

    @Id
    @GeneratedValue
    private Long id;

    private String nev;

    @ManyToMany
    private Set<Felhasznalo> tagok = new HashSet<>();

    protected Projekt() {
    }

    public Projekt(String nev) {
        this.nev = nev;
    }

    public Long getId() {
        return id;
    }

    public String getNev() {
        return nev;
    }

    public Set<Felhasznalo> getTagok() {
        return tagok;
    }

    public boolean tagE(Felhasznalo felhasznalo) {
        return tagok.contains(felhasznalo);
    }
}
