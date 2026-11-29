package fr.grouped.projet_assurance.repository;

import fr.grouped.projet_assurance.model.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PaiementRepository extends JpaRepository<Paiement, Integer> {

    String FETCH_CONTRAT = "SELECT p FROM Paiement p JOIN FETCH p.contrat c JOIN FETCH c.utilisateur JOIN FETCH c.typeAssurance ";

    @Query(FETCH_CONTRAT + "WHERE c.idContrat = :cid ORDER BY p.datePaiement DESC")
    List<Paiement> findByContratId(@Param("cid") Integer contratId);

    @Query(FETCH_CONTRAT + "WHERE c.utilisateur.idUtilisateur = :cid ORDER BY p.datePaiement DESC")
    List<Paiement> findByClientId(@Param("cid") Integer clientId);

    @Query(FETCH_CONTRAT + "WHERE p.statut = 'EN_ATTENTE' ORDER BY p.datePaiement ASC")
    List<Paiement> findEnAttente();

    @Query(FETCH_CONTRAT + "ORDER BY p.datePaiement DESC")
    List<Paiement> findAllAvecContrat();

    @Query("SELECT COALESCE(SUM(p.montant), 0) FROM Paiement p WHERE p.statut = 'EFFECTUE'")
    BigDecimal sumMontantEffectue();

    @Query("SELECT COALESCE(SUM(p.montant), 0) FROM Paiement p WHERE p.statut = 'EN_ATTENTE'")
    BigDecimal sumMontantEnAttente();
}
