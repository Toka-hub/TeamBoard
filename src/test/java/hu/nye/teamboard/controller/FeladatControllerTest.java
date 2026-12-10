package hu.nye.teamboard.controller;

import hu.nye.teamboard.service.NemTalalhatoException;
import hu.nye.teamboard.model.Allapot;
import hu.nye.teamboard.model.Feladat;
import hu.nye.teamboard.model.Projekt;
import hu.nye.teamboard.service.FeladatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({FeladatController.class, HibaKezelo.class})
class FeladatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FeladatService feladatService;

    @Test
    void projektFeladatai_ok() throws Exception {
        Feladat f = new Feladat(new Projekt("TeamBoard"), "Login oldal", "Leiras");
        when(feladatService.projektFeladatai(1L)).thenReturn(List.of(f));

        mockMvc.perform(get("/api/projektek/1/feladatok"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cim").value("Login oldal"));
    }

    @Test
    void projektFeladatai_nemLetezoProjekt_404() throws Exception {
        when(feladatService.projektFeladatai(99L))
                .thenThrow(new NemTalalhatoException("Projekt nem talalhato"));

        mockMvc.perform(get("/api/projektek/99/feladatok"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.hiba").value("Projekt nem talalhato"));
    }

    @Test
    void feladatLetrehozasa_201() throws Exception {
        Feladat f = new Feladat(new Projekt("TeamBoard"), "Login oldal", "Leiras");
        when(feladatService.feladatLetrehozasa(1L, "Login oldal", "Leiras")).thenReturn(f);

        mockMvc.perform(post("/api/projektek/1/feladatok")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cim\": \"Login oldal\", \"leiras\": \"Leiras\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cim").value("Login oldal"));
    }

    @Test
    void feladatLetrehozasa_hibas_400() throws Exception {
        when(feladatService.feladatLetrehozasa(1L, "", "Leiras"))
                .thenThrow(new IllegalArgumentException("A cim nem lehet ures"));

        mockMvc.perform(post("/api/projektek/1/feladatok")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cim\": \"\", \"leiras\": \"Leiras\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.hiba").value("A cim nem lehet ures"));
    }

    @Test
    void allapotModositasa_ok() throws Exception {
        Feladat f = new Feladat(new Projekt("TeamBoard"), "Login oldal", "Leiras");
        f.setAllapot(Allapot.FOLYAMATBAN);
        when(feladatService.allapotModositasa(1L, Allapot.FOLYAMATBAN)).thenReturn(f);

        mockMvc.perform(put("/api/feladatok/1/allapot")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"allapot\": \"FOLYAMATBAN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.allapot").value("FOLYAMATBAN"));
    }

    @Test
    void allapotModositasa_nemLetezo_404() throws Exception {
        when(feladatService.allapotModositasa(9L, Allapot.FOLYAMATBAN))
                .thenThrow(new NemTalalhatoException("Feladat nem talalhato"));

        mockMvc.perform(put("/api/feladatok/9/allapot")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"allapot\": \"FOLYAMATBAN\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.hiba").value("Feladat nem talalhato"));
    }

    @Test
    void felelosBeallitasa_ok() throws Exception {
        Feladat f = new Feladat(new Projekt("TeamBoard"), "Login oldal", "Leiras");
        when(feladatService.felelosBeallitasa(1L, 1L)).thenReturn(f);

        mockMvc.perform(put("/api/feladatok/1/felelos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"felhasznaloId\": 1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cim").value("Login oldal"));
    }

    @Test
    void felelosBeallitasa_nemLetezo_404() throws Exception {
        when(feladatService.felelosBeallitasa(9L, 1L))
                .thenThrow(new NemTalalhatoException("Feladat nem talalhato"));

        mockMvc.perform(put("/api/feladatok/9/felelos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"felhasznaloId\": 1}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.hiba").value("Feladat nem talalhato"));
    }
}
