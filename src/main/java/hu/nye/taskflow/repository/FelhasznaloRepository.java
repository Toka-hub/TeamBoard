package hu.nye.taskflow.repository;

import hu.nye.taskflow.model.Felhasznalo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FelhasznaloRepository extends JpaRepository<Felhasznalo, Long> {
}
