package fr.grouped.projet_assurance.repository;

import fr.grouped.projet_assurance.model.TypeAssurance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TypeAssuranceRepository extends JpaRepository<TypeAssurance, Integer> {

    @Query("SELECT DISTINCT t FROM TypeAssurance t LEFT JOIN FETCH t.garantiesDisponibles ORDER BY t.nom")
    List<TypeAssurance> findAllAvecGaranties();
}
