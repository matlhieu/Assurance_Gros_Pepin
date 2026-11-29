package fr.grouped.projet_assurance.repository;

import fr.grouped.projet_assurance.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Integer> {
    Utilisateur findByEmail(String email);
    boolean existsByEmail(String email);
    List<Utilisateur> findByRole(String role);
}
