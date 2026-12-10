package hu.nye.teamboard.service;

import java.util.List;

import hu.nye.teamboard.model.Allapot;
import hu.nye.teamboard.model.Feladat;
import hu.nye.teamboard.model.Felhasznalo;
import hu.nye.teamboard.model.Projekt;
import hu.nye.teamboard.repository.FeladatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Feladatok kezelése. Szabályok:
 * az állapot csak előre, egyesével változhat (TEENDO → FOLYAMATBAN → KESZ),
 * felelős csak a projekt tagja lehet.
 */
@Service
@Transactional
public class FeladatService {

    private final FeladatRepository feladatok;
    private final ProjektService projektService;

    public FeladatService(FeladatRepository feladatok, ProjektService projektService) {
        this.feladatok = feladatok;
        this.projektService = projektService;
    }

    public Feladat feladatLetrehozasa(Long projektId, String cim, String leiras) {
        if (cim == null || cim.isBlank()) {
            throw new IllegalArgumentException("A feladat címe nem lehet üres.");
        }
        Projekt projekt = projektService.projekt(projektId);
        return feladatok.save(new Feladat(projekt, cim.strip(), leiras));
    }

    public List<Feladat> projektFeladatai(Long projektId) {
        projektService.projekt(projektId);
        return feladatok.findByProjektId(projektId);
    }

    public Feladat allapotModositasa(Long feladatId, Allapot uj) {
        Feladat feladat = feladat(feladatId);
        if (uj == null || uj.ordinal() != feladat.getAllapot().ordinal() + 1) {
            throw new IllegalArgumentException(
                    "Nem lehet " + feladat.getAllapot() + " állapotból " + uj + " állapotba lépni.");
        }
        feladat.setAllapot(uj);
        return feladatok.save(feladat);
    }

    public Feladat felelosBeallitasa(Long feladatId, Long felhasznaloId) {
        Feladat feladat = feladat(feladatId);
        Felhasznalo felelos = projektService.felhasznalo(felhasznaloId);
        if (!feladat.getProjekt().tagE(felelos)) {
            throw new IllegalArgumentException("Felelős csak a projekt tagja lehet.");
        }
        feladat.setFelelos(felelos);
        return feladatok.save(feladat);
    }

    public Feladat feladat(Long id) {
        return feladatok.findById(id).orElseThrow(() -> new NemTalalhatoException("Nincs ilyen feladat: " + id));
    }
}
