package fr.grouped.projet_assurance.service;

import fr.grouped.projet_assurance.model.Sinistre;
import fr.grouped.projet_assurance.repository.SinistreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class SinistreService {

    private final SinistreRepository sinistreRepository;

    public SinistreService(SinistreRepository sinistreRepository) {
        this.sinistreRepository = sinistreRepository;
    }

    @Transactional
    public void declarerSinistre(Sinistre s) throws Exception {
        if (s.getMontantEstime() == null || s.getMontantEstime().compareTo(BigDecimal.ZERO) <= 0) {
            throw new Exception("Le montant estimé doit être supérieur à 0.");
        }
        if (s.getPiecesJointes() == null || s.getPiecesJointes().isEmpty()) {
            throw new Exception("Au moins une pièce justificative est obligatoire.");
        }

        s.setStatut("DECLARE");
        s.setDateDeclaration(LocalDate.now());
        sinistreRepository.save(s);
    }

    @Transactional
    public void changerStatut(Integer sinistreId, String nouveauStatut, String commentaire) throws Exception {
        Sinistre s = sinistreRepository.findById(sinistreId).orElse(null);
        if (s == null) throw new Exception("Sinistre introuvable");

        String statutActuel = s.getStatut();
        if ("REFUSE".equals(statutActuel) || "INDEMNISE".equals(statutActuel)) {
            throw new Exception("Ce sinistre est clos. Aucune modification n'est possible.");
        }
        if ("DECLARE".equals(statutActuel) && !"EN_ANALYSE".equals(nouveauStatut)) {
            throw new Exception("Un sinistre DECLARE ne peut passer qu'en EN_ANALYSE.");
        }
        if ("EN_ANALYSE".equals(statutActuel) && !"ACCEPTE".equals(nouveauStatut) && !"REFUSE".equals(nouveauStatut)) {
            throw new Exception("Un sinistre EN_ANALYSE ne peut passer qu'en ACCEPTE ou REFUSE.");
        }

        s.setStatut(nouveauStatut);
        if (commentaire != null && !commentaire.trim().isEmpty()) {
            s.setCommentaireAgent(commentaire);
        }
        sinistreRepository.save(s);
    }

    @Transactional
    public void indemniserSinistre(Integer sinistreId, BigDecimal montant) throws Exception {
        Sinistre s = sinistreRepository.findById(sinistreId).orElse(null);
        if (s == null) throw new Exception("Sinistre introuvable");

        if (!"ACCEPTE".equals(s.getStatut())) {
            throw new Exception("Seul un sinistre ACCEPTE peut être indemnisé.");
        }
        if (montant == null || montant.compareTo(s.getMontantEstime()) > 0) {
            throw new Exception("Le montant indemnisé ne peut pas dépasser le montant estimé.");
        }

        s.setMontantIndemnise(montant);
        s.setStatut("INDEMNISE");
        sinistreRepository.save(s);
    }
}
