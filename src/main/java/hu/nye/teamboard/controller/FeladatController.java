package hu.nye.teamboard.controller;

import hu.nye.teamboard.controller.ApiDtos.AllapotModositasKeres;
import hu.nye.teamboard.controller.ApiDtos.FelelosBeallitasKeres;
import hu.nye.teamboard.controller.ApiDtos.UjFeladat;
import hu.nye.teamboard.model.Feladat;
import hu.nye.teamboard.service.FeladatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class FeladatController {

    private final FeladatService feladatService;

    public FeladatController(FeladatService feladatService) {
        this.feladatService = feladatService;
    }

    @GetMapping("/projektek/{id}/feladatok")
    public List<Feladat> projektFeladatai(@PathVariable Long id) {
        return feladatService.projektFeladatai(id);
    }

    @PostMapping("/projektek/{id}/feladatok")
    public ResponseEntity<Feladat> feladatLetrehozasa(@PathVariable Long id, @RequestBody UjFeladat request) {
        Feladat uj = feladatService.feladatLetrehozasa(id, request.cim(), request.leiras());
        return ResponseEntity.status(HttpStatus.CREATED).body(uj);
    }

    @PutMapping("/feladatok/{id}/allapot")
    public Feladat allapotModositasa(@PathVariable Long id, @RequestBody AllapotModositasKeres request) {
        return feladatService.allapotModositasa(id, request.allapot());
    }

    @PutMapping("/feladatok/{id}/felelos")
    public Feladat felelosBeallitasa(@PathVariable Long id, @RequestBody FelelosBeallitasKeres request) {
        return feladatService.felelosBeallitasa(id, request.felhasznaloId());
    }
}
