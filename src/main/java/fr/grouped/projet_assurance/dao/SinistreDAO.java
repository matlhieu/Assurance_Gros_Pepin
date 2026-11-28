package fr.grouped.projet_assurance.dao;

import java.util.List;

import fr.grouped.projet_assurance.model.PieceJointe;
import fr.grouped.projet_assurance.model.Sinistre;

public interface SinistreDAO extends GenericDAO<Sinistre, Integer> {
    List<Sinistre> findByClient(Integer clientId);
    List<Sinistre> findByStatut(String statut);

    // Chargement complet pour les JSP
    List<Sinistre> findAllAvecDetails();
    List<Sinistre> findByClientAvecDetails(Integer clientId);
    Sinistre findByIdAvecDetails(Integer idSinistre);

    // Pièce jointe avec son propriétaire pour vérifier les droits
    PieceJointe findPieceJointeAvecProprietaire(Integer idPiece);

    void ajouterPiecesJointes(List<PieceJointe> pieces);
}
