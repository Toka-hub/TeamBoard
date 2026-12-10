package hu.nye.teamboard.repository;

import hu.nye.teamboard.model.Projekt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjektRepository extends JpaRepository<Projekt, Long> {
}
