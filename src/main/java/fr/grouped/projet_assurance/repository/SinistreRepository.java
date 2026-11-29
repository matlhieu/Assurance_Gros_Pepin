package fr.grouped.projet_assurance.repository;

import fr.grouped.projet_assurance.model.Sinistre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface SinistreRepository extends JpaRepository<Sinistre, Integer> {

    List<Sinistre> findByContratUtilisateurIdUtilisateurOrderByDateDeclarationDesc(Integer clientId);

    List<Sinistre> findByStatutOrderByDateDeclarationAsc(String statut);

    @Query("SELECT DISTINCT si FROM Sinistre si JOIN FETCH si.contrat c JOIN FETCH c.utilisateur JOIN FETCH c.typeAssurance LEFT JOIN FETCH si.piecesJointes ORDER BY si.dateDeclaration DESC, si.idSinistre DESC")
    List<Sinistre> findAllAvecDetails();

    @Query("SELECT DISTINCT si FROM Sinistre si JOIN FETCH si.contrat c JOIN FETCH c.utilisateur JOIN FETCH c.typeAssurance LEFT JOIN FETCH si.piecesJointes WHERE c.utilisateur.idUtilisateur = :cid ORDER BY si.dateDeclaration DESC, si.idSinistre DESC")
    List<Sinistre> findByClientAvecDetails(@Param("cid") Integer clientId);

    @Query("SELECT DISTINCT si FROM Sinistre si JOIN FETCH si.contrat c JOIN FETCH c.utilisateur JOIN FETCH c.typeAssurance LEFT JOIN FETCH si.piecesJointes WHERE si.idSinistre = :id")
    Sinistre findByIdAvecDetails(@Param("id") Integer idSinistre);

    @Query("SELECT COALESCE(SUM(s.montantIndemnise), 0) FROM Sinistre s WHERE s.statut = 'INDEMNISE'")
    BigDecimal sumMontantIndemnise();
}
