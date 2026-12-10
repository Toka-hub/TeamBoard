package hu.nye.teamboard.repository;

import hu.nye.teamboard.model.Felhasznalo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FelhasznaloRepository extends JpaRepository<Felhasznalo, Long> {
}
