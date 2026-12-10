package hu.nye.teamboard.controller;

import hu.nye.teamboard.service.NemTalalhatoException;
import hu.nye.teamboard.model.Felhasznalo;
import hu.nye.teamboard.model.Projekt;
import hu.nye.teamboard.service.ProjektService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({ProjektController.class, HibaKezelo.class})
class ProjektControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjektService projektService;

    @Test
    void projektekListaja_ok() throws Exception {
        Projekt p = new Projekt("TeamBoard");
        when(projektService.projektekListaja()).thenReturn(List.of(p));

        mockMvc.perform(get("/api/projektek"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nev").value("TeamBoard"));
    }

    @Test
    void projektLetrehozasa_201() throws Exception {
        Projekt p = new Projekt("TeamBoard");
        when(projektService.projektLetrehozasa("TeamBoard")).thenReturn(p);

        mockMvc.perform(post("/api/projektek")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nev\": \"TeamBoard\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nev").value("TeamBoard"));
    }

    @Test
    void projektLetrehozasa_uresNev_400() throws Exception {
        when(projektService.projektLetrehozasa(""))
                .thenThrow(new IllegalArgumentException("A projekt neve nem lehet ures"));

        mockMvc.perform(post("/api/projektek")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nev\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.hiba").value("A projekt neve nem lehet ures"));
    }

    @Test
    void felhasznalokListaja_ok() throws Exception {
        Felhasznalo f = new Felhasznalo("Anna", "anna@example.com");
        when(projektService.felhasznalokListaja()).thenReturn(List.of(f));

        mockMvc.perform(get("/api/felhasznalok"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nev").value("Anna"));
    }

    @Test
    void felhasznaloLetrehozasa_201() throws Exception {
        Felhasznalo f = new Felhasznalo("Anna", "anna@example.com");
        when(projektService.felhasznaloLetrehozasa("Anna", "anna@example.com")).thenReturn(f);

        mockMvc.perform(post("/api/felhasznalok")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nev\": \"Anna\", \"email\": \"anna@example.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("anna@example.com"));
    }

    @Test
    void felhasznaloLetrehozasa_hibas_400() throws Exception {
        when(projektService.felhasznaloLetrehozasa("", "rossz"))
                .thenThrow(new IllegalArgumentException("Hibas adat"));

        mockMvc.perform(post("/api/felhasznalok")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nev\": \"\", \"email\": \"rossz\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.hiba").value("Hibas adat"));
    }

    @Test
    void tagHozzaadasa_ok() throws Exception {
        Projekt p = new Projekt("TeamBoard");
        when(projektService.tagHozzaadasa(1L, 2L)).thenReturn(p);

        mockMvc.perform(post("/api/projektek/1/tagok")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"felhasznaloId\": 2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nev").value("TeamBoard"));
    }

    @Test
    void tagHozzaadasa_nemLetezo_404() throws Exception {
        when(projektService.tagHozzaadasa(99L, 2L))
                .thenThrow(new NemTalalhatoException("Projekt nem talalhato"));

        mockMvc.perform(post("/api/projektek/99/tagok")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"felhasznaloId\": 2}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.hiba").value("Projekt nem talalhato"));
    }
}
