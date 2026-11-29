package fr.grouped.projet_assurance.controller.client;

import fr.grouped.projet_assurance.model.Paiement;
import fr.grouped.projet_assurance.model.Utilisateur;
import fr.grouped.projet_assurance.repository.PaiementRepository;
import fr.grouped.projet_assurance.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

// Échéances à régler et historique des paiements du client
@Controller
public class PaiementClientController {

    private final PaiementRepository paiementRepository;

    public PaiementClientController(PaiementRepository paiementRepository) {
        this.paiementRepository = paiementRepository;
    }

    @GetMapping("/client/paiements")
    public String afficher(HttpServletRequest req, Model model) {
        Utilisateur utilisateur = WebUtil.utilisateurConnecte(req);
        List<Paiement> paiements = paiementRepository.findByClientId(utilisateur.getIdUtilisateur());

        // Échéances à régler, la plus proche d'abord
        List<Paiement> aRegler = paiements.stream()
                .filter(p -> "EN_ATTENTE".equalsIgnoreCase(p.getStatut()))
                .sorted(Comparator.comparing(Paiement::getDatePaiement))
                .toList();
        // Historique : tout le reste, le plus récent d'abord (déjà trié par la requête)
        List<Paiement> historique = paiements.stream()
                .filter(p -> !"EN_ATTENTE".equalsIgnoreCase(p.getStatut()))
                .toList();

        BigDecimal totalPaye = historique.stream()
                .filter(p -> "EFFECTUE".equalsIgnoreCase(p.getStatut()))
                .map(Paiement::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalEnAttente = aRegler.stream()
                .map(Paiement::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("paiements", paiements);
        model.addAttribute("aRegler", aRegler);
        model.addAttribute("historique", historique);
        model.addAttribute("totalPaye", totalPaye);
        model.addAttribute("totalEnAttente", totalEnAttente);
        model.addAttribute("prochaine", aRegler.isEmpty() ? null : aRegler.get(0));

        return "views/client/paiements";
    }
}
