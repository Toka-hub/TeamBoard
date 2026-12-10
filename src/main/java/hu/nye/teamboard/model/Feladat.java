package hu.nye.teamboard.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/**
 * Egy projekt feladata. Új feladat mindig TEENDO állapotban, felelős nélkül indul.
 */
@Entity
public class Feladat {

    @Id
    @GeneratedValue
    private Long id;

    private String cim;

    private String leiras;

    @Enumerated(EnumType.STRING)
    private Allapot allapot = Allapot.TEENDO;

    @ManyToOne(optional = false)
    private Projekt projekt;

    @ManyToOne
    private Felhasznalo felelos;

    protected Feladat() {
    }

    public Feladat(Projekt projekt, String cim, String leiras) {
        this.projekt = projekt;
        this.cim = cim;
        this.leiras = leiras;
    }

    public Long getId() {
        return id;
    }

    public String getCim() {
        return cim;
    }

    public String getLeiras() {
        return leiras;
    }

    public Allapot getAllapot() {
        return allapot;
    }

    public void setAllapot(Allapot allapot) {
        this.allapot = allapot;
    }

    public Projekt getProjekt() {
        return projekt;
    }

    public Felhasznalo getFelelos() {
        return felelos;
    }

    public void setFelelos(Felhasznalo felelos) {
        this.felelos = felelos;
    }
}
