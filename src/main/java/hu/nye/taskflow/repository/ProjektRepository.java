package hu.nye.taskflow.repository;

import hu.nye.taskflow.model.Projekt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjektRepository extends JpaRepository<Projekt, Long> {
}
