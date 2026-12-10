package hu.nye.teamboard.service;

import java.util.List;

import hu.nye.teamboard.model.Felhasznalo;
import hu.nye.teamboard.model.Projekt;
import hu.nye.teamboard.repository.FelhasznaloRepository;
import hu.nye.teamboard.repository.ProjektRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Projektek és csapattagok kezelése.
 * Hibás bemenetnél IllegalArgumentException (a controllerben: 400),
 * nem létező azonosítónál NemTalalhatoException (404).
 */
@Service
@Transactional
public class ProjektService {

    private final ProjektRepository projektek;
    private final FelhasznaloRepository felhasznalok;

    public ProjektService(ProjektRepository projektek, FelhasznaloRepository felhasznalok) {
        this.projektek = projektek;
        this.felhasznalok = felhasznalok;
    }

    public Projekt projektLetrehozasa(String nev) {
        return projektek.save(new Projekt(kotelezo(nev, "A projekt neve")));
    }

    public List<Projekt> projektekListaja() {
        return projektek.findAll();
    }

    public Felhasznalo felhasznaloLetrehozasa(String nev, String email) {
        return felhasznalok.save(new Felhasznalo(kotelezo(nev, "A név"), kotelezo(email, "Az e-mail")));
    }

    public List<Felhasznalo> felhasznalokListaja() {
        return felhasznalok.findAll();
    }

    public Projekt tagHozzaadasa(Long projektId, Long felhasznaloId) {
        Projekt projekt = projekt(projektId);
        projekt.getTagok().add(felhasznalo(felhasznaloId));
        return projektek.save(projekt);
    }

    public Projekt projekt(Long id) {
        return projektek.findById(id).orElseThrow(() -> new NemTalalhatoException("Nincs ilyen projekt: " + id));
    }

    public Felhasznalo felhasznalo(Long id) {
        return felhasznalok.findById(id)
                .orElseThrow(() -> new NemTalalhatoException("Nincs ilyen felhasználó: " + id));
    }

    private static String kotelezo(String ertek, String mezo) {
        if (ertek == null || ertek.isBlank()) {
            throw new IllegalArgumentException(mezo + " nem lehet üres.");
        }
        return ertek.strip();
    }
}
