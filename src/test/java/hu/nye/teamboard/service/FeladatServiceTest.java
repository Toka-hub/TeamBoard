package hu.nye.teamboard.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import hu.nye.teamboard.model.Allapot;
import hu.nye.teamboard.model.Feladat;
import hu.nye.teamboard.model.Felhasznalo;
import hu.nye.teamboard.model.Projekt;
import hu.nye.teamboard.repository.FeladatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FeladatServiceTest {

    @Mock
    private FeladatRepository feladatok;

    @Mock
    private ProjektService projektService;

    @InjectMocks
    private FeladatService service;

    private Projekt projekt;
    private Feladat feladat;

    @BeforeEach
    void setUp() {
        projekt = new Projekt("TeamBoard");
        feladat = new Feladat(projekt, "Login oldal", "");
    }

    private void mentesVisszaadja() {
        when(feladatok.save(any())).thenAnswer(hivas -> hivas.getArgument(0));
    }

    @Test
    void ujFeladatTeendoAllapotbanIndul() {
        when(projektService.projekt(1L)).thenReturn(projekt);
        mentesVisszaadja();
        Feladat uj = service.feladatLetrehozasa(1L, " Adatbázis ", "H2");
        assertEquals("Adatbázis", uj.getCim());
        assertEquals(Allapot.TEENDO, uj.getAllapot());
        assertSame(projekt, uj.getProjekt());
    }

    @Test
    void uresCimetNemFogadEl() {
        assertThrows(IllegalArgumentException.class, () -> service.feladatLetrehozasa(1L, "  ", ""));
        verify(feladatok, never()).save(any());
    }

    @Test
    void projektFeladatai() {
        when(projektService.projekt(1L)).thenReturn(projekt);
        when(feladatok.findByProjektId(1L)).thenReturn(List.of(feladat));
        assertEquals(List.of(feladat), service.projektFeladatai(1L));
    }

    @Test
    void allapotCsakElorreEsEgyesevelValtozhat() {
        when(feladatok.findById(5L)).thenReturn(Optional.of(feladat));
        mentesVisszaadja();

        assertThrows(IllegalArgumentException.class, () -> service.allapotModositasa(5L, Allapot.KESZ));
        assertEquals(Allapot.FOLYAMATBAN, service.allapotModositasa(5L, Allapot.FOLYAMATBAN).getAllapot());
        assertThrows(IllegalArgumentException.class, () -> service.allapotModositasa(5L, Allapot.TEENDO));
        assertEquals(Allapot.KESZ, service.allapotModositasa(5L, Allapot.KESZ).getAllapot());
        assertThrows(IllegalArgumentException.class, () -> service.allapotModositasa(5L, Allapot.KESZ));
        assertThrows(IllegalArgumentException.class, () -> service.allapotModositasa(5L, null));
    }

    @Test
    void felelosCsakProjekttagLehet() {
        Felhasznalo tag = new Felhasznalo("Bálint", "balint@example.com");
        Felhasznalo kulsos = new Felhasznalo("Valaki", "valaki@example.com");
        projekt.getTagok().add(tag);
        when(feladatok.findById(5L)).thenReturn(Optional.of(feladat));
        when(projektService.felhasznalo(1L)).thenReturn(tag);
        when(projektService.felhasznalo(2L)).thenReturn(kulsos);
        mentesVisszaadja();

        assertSame(tag, service.felelosBeallitasa(5L, 1L).getFelelos());
        assertThrows(IllegalArgumentException.class, () -> service.felelosBeallitasa(5L, 2L));
    }

    @Test
    void nemLetezoFeladat() {
        when(feladatok.findById(9L)).thenReturn(Optional.empty());
        assertThrows(NemTalalhatoException.class, () -> service.feladat(9L));
    }
}
