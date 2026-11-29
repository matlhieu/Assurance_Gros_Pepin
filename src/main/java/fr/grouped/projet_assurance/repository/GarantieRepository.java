package fr.grouped.projet_assurance.repository;

import fr.grouped.projet_assurance.model.Garantie;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GarantieRepository extends JpaRepository<Garantie, Integer> {
}
