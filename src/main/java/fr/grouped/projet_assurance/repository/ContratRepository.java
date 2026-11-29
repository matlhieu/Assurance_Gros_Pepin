package fr.grouped.projet_assurance.repository;

import fr.grouped.projet_assurance.model.Contrat;
import fr.grouped.projet_assurance.model.enums.StatutContrat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

public interface ContratRepository extends JpaRepository<Contrat, Integer> {

    List<Contrat> findByUtilisateurIdUtilisateur(Integer idClient);

    List<Contrat> findByStatut(StatutContrat statut);

    @Query("FROM Contrat c WHERE c.numContrat LIKE CONCAT('%', :kw, '%') OR c.utilisateur.nom LIKE CONCAT('%', :kw, '%')")
    List<Contrat> search(@Param("kw") String keyword);

    @Query("SELECT DISTINCT c FROM Contrat c JOIN FETCH c.utilisateur JOIN FETCH c.typeAssurance LEFT JOIN FETCH c.garanties ORDER BY c.dateDebut DESC")
    List<Contrat> findAllAvecDetails();

    @Query("SELECT DISTINCT c FROM Contrat c JOIN FETCH c.utilisateur JOIN FETCH c.typeAssurance LEFT JOIN FETCH c.garanties WHERE c.utilisateur.idUtilisateur = :idClient ORDER BY c.dateDebut DESC")
    List<Contrat> findByClientAvecDetails(@Param("idClient") Integer idClient);

    @Query("SELECT DISTINCT c FROM Contrat c JOIN FETCH c.utilisateur JOIN FETCH c.typeAssurance LEFT JOIN FETCH c.garanties WHERE c.idContrat = :id")
    Contrat findByIdAvecDetails(@Param("id") Integer idContrat);

    @Modifying
    @Transactional
    @Query("UPDATE Contrat c SET c.statut = :expire WHERE c.statut = :actif AND c.dateFin < :aujourdhui")
    int expirerContratsEchus(@Param("expire") StatutContrat expire, @Param("actif") StatutContrat actif, @Param("aujourdhui") LocalDate aujourdhui);

    @Query("SELECT c.statut, COUNT(c) FROM Contrat c GROUP BY c.statut")
    List<Object[]> countContratsParStatut();
}
