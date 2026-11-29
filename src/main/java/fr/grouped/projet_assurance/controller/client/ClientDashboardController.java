package fr.grouped.projet_assurance.controller.client;

import fr.grouped.projet_assurance.model.Contrat;
import fr.grouped.projet_assurance.model.Paiement;
import fr.grouped.projet_assurance.model.Sinistre;
import fr.grouped.projet_assurance.model.Utilisateur;
import fr.grouped.projet_assurance.model.enums.StatutContrat;
import fr.grouped.projet_assurance.repository.ContratRepository;
import fr.grouped.projet_assurance.repository.PaiementRepository;
import fr.grouped.projet_assurance.repository.SinistreRepository;
import fr.grouped.projet_assurance.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Controller
public class ClientDashboardController {

    private final ContratRepository contratRepository;
    private final SinistreRepository sinistreRepository;
    private final PaiementRepository paiementRepository;

    public ClientDashboardController(ContratRepository contratRepository,
                                     SinistreRepository sinistreRepository,
                                     PaiementRepository paiementRepository) {
        this.contratRepository = contratRepository;
        this.sinistreRepository = sinistreRepository;
        this.paiementRepository = paiementRepository;
    }

    @GetMapping("/client/dashboard")
    public String afficher(HttpServletRequest req, Model model) {
        Utilisateur u = WebUtil.utilisateurConnecte(req);
        int clientId = u.getIdUtilisateur();

        List<Contrat> contrats = contratRepository.findByClientAvecDetails(clientId);
        List<Sinistre> sinistres = sinistreRepository.findByClientAvecDetails(clientId);
        List<Paiement> paiements = paiementRepository.findByClientId(clientId);

        long contratsActifs = contrats.stream().filter(c -> c.getStatut() == StatutContrat.ACTIF).count();
        long sinistresEnCours = sinistres.stream()
                .filter(s -> !"REFUSE".equals(s.getStatut()) && !"INDEMNISE".equals(s.getStatut()))
                .count();
        BigDecimal montantEnAttente = paiements.stream()
                .filter(p -> "EN_ATTENTE".equals(p.getStatut()))
                .map(Paiement::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Échéance en attente la plus proche (pour la carte "Prochaine échéance")
        paiements.stream()
                .filter(p -> "EN_ATTENTE".equals(p.getStatut()) && p.getDatePaiement() != null)
                .min(Comparator.comparing(Paiement::getDatePaiement))
                .ifPresent(p -> {
                    model.addAttribute("prochaineEcheanceDate", p.getDatePaiement());
                    model.addAttribute("prochaineEcheanceMontant", p.getMontant());
                });

        model.addAttribute("contratsActifs", contratsActifs);
        model.addAttribute("sinistresEnCours", sinistresEnCours);
        model.addAttribute("montantEnAttente", montantEnAttente);
        model.addAttribute("nbContrats", contrats.size());
        model.addAttribute("nbSinistres", sinistres.size());

        return "views/client/dashboard";
    }
}
