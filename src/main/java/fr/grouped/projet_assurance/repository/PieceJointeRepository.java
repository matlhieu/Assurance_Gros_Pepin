package fr.grouped.projet_assurance.repository;

import fr.grouped.projet_assurance.model.PieceJointe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PieceJointeRepository extends JpaRepository<PieceJointe, Integer> {

    @Query("SELECT p FROM PieceJointe p JOIN FETCH p.sinistre si JOIN FETCH si.contrat c JOIN FETCH c.utilisateur WHERE p.idPiece = :id")
    PieceJointe findPieceJointeAvecProprietaire(@Param("id") Integer idPiece);
}
