package hu.nye.teamboard.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import hu.nye.teamboard.model.Felhasznalo;
import hu.nye.teamboard.model.Projekt;
import hu.nye.teamboard.repository.FelhasznaloRepository;
import hu.nye.teamboard.repository.ProjektRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProjektServiceTest {

    @Mock
    private ProjektRepository projektek;

    @Mock
    private FelhasznaloRepository felhasznalok;

    @InjectMocks
    private ProjektService service;

    @Test
    void projektLetrehozasaLevagjaASzokozoket() {
        when(projektek.save(any())).thenAnswer(hivas -> hivas.getArgument(0));
        assertEquals("TeamBoard", service.projektLetrehozasa("  TeamBoard ").getNev());
    }

    @Test
    void uresNevetNemFogadEl() {
        assertThrows(IllegalArgumentException.class, () -> service.projektLetrehozasa(" "));
        assertThrows(IllegalArgumentException.class, () -> service.felhasznaloLetrehozasa(null, "a@b.hu"));
        verify(projektek, never()).save(any());
    }

    @Test
    void felhasznaloLetrehozasa() {
        when(felhasznalok.save(any())).thenAnswer(hivas -> hivas.getArgument(0));
        Felhasznalo f = service.felhasznaloLetrehozasa("Bálint", "balint@example.com");
        assertEquals("balint@example.com", f.getEmail());
    }

    @Test
    void listazas() {
        when(projektek.findAll()).thenReturn(List.of(new Projekt("A")));
        when(felhasznalok.findAll()).thenReturn(List.of());
        assertEquals(1, service.projektekListaja().size());
        assertEquals(0, service.felhasznalokListaja().size());
    }

    @Test
    void tagHozzaadasa() {
        Projekt projekt = new Projekt("TeamBoard");
        Felhasznalo tag = new Felhasznalo("Bálint", "balint@example.com");
        when(projektek.findById(1L)).thenReturn(Optional.of(projekt));
        when(felhasznalok.findById(2L)).thenReturn(Optional.of(tag));
        when(projektek.save(projekt)).thenReturn(projekt);

        assertTrue(service.tagHozzaadasa(1L, 2L).tagE(tag));
    }

    @Test
    void nemLetezoProjektVagyFelhasznalo() {
        when(projektek.findById(9L)).thenReturn(Optional.empty());
        when(felhasznalok.findById(9L)).thenReturn(Optional.empty());
        assertThrows(NemTalalhatoException.class, () -> service.projekt(9L));
        assertThrows(NemTalalhatoException.class, () -> service.felhasznalo(9L));
    }
}
