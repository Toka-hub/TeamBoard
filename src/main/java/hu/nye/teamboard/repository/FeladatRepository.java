package hu.nye.teamboard.repository;

import java.util.List;

import hu.nye.teamboard.model.Feladat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeladatRepository extends JpaRepository<Feladat, Long> {

    List<Feladat> findByProjektId(Long projektId);
}
