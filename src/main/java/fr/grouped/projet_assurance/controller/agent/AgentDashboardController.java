package fr.grouped.projet_assurance.controller.agent;

import fr.grouped.projet_assurance.model.Paiement;
import fr.grouped.projet_assurance.model.Sinistre;
import fr.grouped.projet_assurance.model.enums.StatutContrat;
import fr.grouped.projet_assurance.repository.ContratRepository;
import fr.grouped.projet_assurance.repository.PaiementRepository;
import fr.grouped.projet_assurance.repository.SinistreRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Controller
public class AgentDashboardController {

    private final SinistreRepository sinistreRepository;
    private final PaiementRepository paiementRepository;
    private final ContratRepository contratRepository;

    public AgentDashboardController(SinistreRepository sinistreRepository,
                                    PaiementRepository paiementRepository,
                                    ContratRepository contratRepository) {
        this.sinistreRepository = sinistreRepository;
        this.paiementRepository = paiementRepository;
        this.contratRepository = contratRepository;
    }

    @GetMapping("/agent/dashboard")
    public String afficher(Model model) {
        List<Sinistre> sinistres = sinistreRepository.findAllAvecDetails();
        List<Paiement> paiementsEnAttente = paiementRepository.findEnAttente();

        model.addAttribute("nbDeclares", compter(sinistres, "DECLARE"));
        model.addAttribute("nbEnAnalyse", compter(sinistres, "EN_ANALYSE"));
        model.addAttribute("nbAcceptes", compter(sinistres, "ACCEPTE"));
        model.addAttribute("nbRefuses", compter(sinistres, "REFUSE"));
        model.addAttribute("nbIndemnises", compter(sinistres, "INDEMNISE"));
        model.addAttribute("nbSinistres", sinistres.size());
        model.addAttribute("nbPaiementsEnAttente", paiementsEnAttente.size());
        model.addAttribute("montantPaiementsEnAttente", paiementsEnAttente.stream()
                .map(Paiement::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("nbContratsEnAttente", contratRepository.findByStatut(StatutContrat.EN_ATTENTE).size());

        // Sinistres qui demandent une action de l'agent, les plus anciens d'abord
        List<Sinistre> aTraiter = sinistres.stream()
                .filter(s -> "DECLARE".equals(s.getStatut()) || "EN_ANALYSE".equals(s.getStatut())
                          || "ACCEPTE".equals(s.getStatut()))
                .sorted(Comparator.comparing(Sinistre::getDateDeclaration))
                .limit(8)
                .toList();
        model.addAttribute("sinistresATraiter", aTraiter);

        return "views/agent/dashboard";
    }

    private static long compter(List<Sinistre> sinistres, String statut) {
        return sinistres.stream().filter(s -> statut.equals(s.getStatut())).count();
    }
}
