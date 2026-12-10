package hu.nye.teamboard.controller;

import hu.nye.teamboard.controller.ApiDtos.TagHozzaadasKeres;
import hu.nye.teamboard.controller.ApiDtos.UjFelhasznalo;
import hu.nye.teamboard.controller.ApiDtos.UjProjekt;
import hu.nye.teamboard.model.Felhasznalo;
import hu.nye.teamboard.model.Projekt;
import hu.nye.teamboard.service.ProjektService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProjektController {

    private final ProjektService projektService;

    public ProjektController(ProjektService projektService) {
        this.projektService = projektService;
    }

    @GetMapping("/projektek")
    public List<Projekt> projektekListaja() {
        return projektService.projektekListaja();
    }

    @PostMapping("/projektek")
    public ResponseEntity<Projekt> projektLetrehozasa(@RequestBody UjProjekt request) {
        Projekt uj = projektService.projektLetrehozasa(request.nev());
        return ResponseEntity.status(HttpStatus.CREATED).body(uj);
    }

    @GetMapping("/felhasznalok")
    public List<Felhasznalo> felhasznalokListaja() {
        return projektService.felhasznalokListaja();
    }

    @PostMapping("/felhasznalok")
    public ResponseEntity<Felhasznalo> felhasznaloLetrehozasa(@RequestBody UjFelhasznalo request) {
        Felhasznalo uj = projektService.felhasznaloLetrehozasa(request.nev(), request.email());
        return ResponseEntity.status(HttpStatus.CREATED).body(uj);
    }

    @PostMapping("/projektek/{id}/tagok")
    public Projekt tagHozzaadasa(@PathVariable Long id, @RequestBody TagHozzaadasKeres request) {
        return projektService.tagHozzaadasa(id, request.felhasznaloId());
    }
}
