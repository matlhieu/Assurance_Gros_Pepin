package fr.grouped.projet_assurance.service;

import fr.grouped.projet_assurance.model.Contrat;
import fr.grouped.projet_assurance.model.Paiement;
import fr.grouped.projet_assurance.repository.ContratRepository;
import fr.grouped.projet_assurance.repository.PaiementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
public class PaiementService {

    private final PaiementRepository paiementRepository;
    private final ContratRepository contratRepository;

    public PaiementService(PaiementRepository paiementRepository, ContratRepository contratRepository) {
        this.paiementRepository = paiementRepository;
        this.contratRepository = contratRepository;
    }

    @Transactional
    public void genererEcheances(Integer contratId, BigDecimal primeTotale, int nbMois) {
        BigDecimal montantMensuel = primeTotale.divide(BigDecimal.valueOf(nbMois), 2, RoundingMode.HALF_UP);
        Contrat c = contratRepository.getReferenceById(contratId);

        for (int i = 1; i <= nbMois; i++) {
            Paiement p = new Paiement();
            p.setMontant(montantMensuel);
            p.setStatut("EN_ATTENTE");
            p.setModePaiement("VIREMENT");
            p.setDatePaiement(LocalDate.now().plusMonths(i));
            p.setContrat(c);
            paiementRepository.save(p);
        }
    }

    @Transactional
    public void encaisserPaiement(Integer paiementId, String modePaiement) throws Exception {
        Paiement p = paiementRepository.findById(paiementId).orElse(null);
        if (p == null) throw new Exception("Paiement introuvable");

        if ("EFFECTUE".equals(p.getStatut())) {
            throw new Exception("Ce paiement a déjà été enregistré.");
        }

        p.setStatut("EFFECTUE");
        p.setModePaiement(modePaiement);
        p.setDatePaiement(LocalDate.now());
        paiementRepository.save(p);
    }

    // Répartit la prime en nbEcheances paiements EN_ATTENTE sans doublon
    @Transactional
    public int genererEcheancier(Contrat contrat, int nbEcheances, LocalDate debut) {
        if (contrat == null || contrat.getIdContrat() == null || contrat.getPrime() == null) return 0;
        if (nbEcheances != 1 && nbEcheances != 4 && nbEcheances != 12) nbEcheances = 12;

        boolean dejaEnAttente = paiementRepository.findByContratId(contrat.getIdContrat()).stream()
                .anyMatch(p -> "EN_ATTENTE".equals(p.getStatut()));
        if (dejaEnAttente) return 0;

        BigDecimal montant = contrat.getPrime().divide(BigDecimal.valueOf(nbEcheances), 2, RoundingMode.HALF_UP);
        BigDecimal derniere = contrat.getPrime().subtract(montant.multiply(BigDecimal.valueOf(nbEcheances - 1)));
        int pasEnMois = 12 / nbEcheances;

        for (int i = 0; i < nbEcheances; i++) {
            Paiement p = new Paiement();
            p.setContrat(contrat);
            p.setMontant(i == nbEcheances - 1 ? derniere : montant);
            p.setStatut("EN_ATTENTE");
            p.setModePaiement("PRELEVEMENT");
            p.setDatePaiement(debut.plusMonths((long) i * pasEnMois));
            paiementRepository.save(p);
        }
        return nbEcheances;
    }
}
