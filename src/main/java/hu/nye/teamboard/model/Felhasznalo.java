package hu.nye.teamboard.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

/**
 * Csapattag. A bejelentkezés (jelszó) nem része ennek a verziónak, lásd ADR-002.
 */
@Entity
public class Felhasznalo {

    @Id
    @GeneratedValue
    private Long id;

    private String nev;

    private String email;

    protected Felhasznalo() {
    }

    public Felhasznalo(String nev, String email) {
        this.nev = nev;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getNev() {
        return nev;
    }

    public String getEmail() {
        return email;
    }
}
