package fr.grouped.projet_assurance.controller.admin;

import fr.grouped.projet_assurance.model.Contrat;
import fr.grouped.projet_assurance.model.enums.StatutContrat;
import fr.grouped.projet_assurance.repository.ContratRepository;
import fr.grouped.projet_assurance.service.PaiementService;
import fr.grouped.projet_assurance.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;

// Cycle de vie d'un contrat (POST uniquement)
@Controller
public class ContratActionController {

    private final ContratRepository contratRepository;
    private final PaiementService paiementService;

    public ContratActionController(ContratRepository contratRepository, PaiementService paiementService) {
        this.contratRepository = contratRepository;
        this.paiementService = paiementService;
    }

    @PostMapping({"/admin/contrats/action", "/agent/contrats/action"})
    public String executer(HttpServletRequest request) {
        // /agent/contrats/action -> /agent/contrats
        String base = request.getServletPath().replace("/action", "");
        Integer id = WebUtil.parseId(request.getParameter("id"));
        String action = request.getParameter("action");
        Contrat contrat = (id == null) ? null : contratRepository.findById(id).orElse(null);

        if (contrat == null || action == null) {
            return "redirect:" + base;
        }

        switch (action) {
            case "activer" -> {
                contrat.setStatut(StatutContrat.ACTIF);
                contrat = contratRepository.save(contrat);
                LocalDate debut = contrat.getDateDebut().isAfter(LocalDate.now()) ? contrat.getDateDebut() : LocalDate.now();
                int n = paiementService.genererEcheancier(contrat, ContratController.nbEcheances(request), debut);
                WebUtil.flash(request, "succes", "Contrat activé : le client est couvert."
                        + (n > 0 ? " " + n + " échéance(s) de paiement générée(s)." : ""));
                return "redirect:" + base + "?action=detail&id=" + id;
            }
            case "suspendre" -> {
                contrat.setStatut(StatutContrat.SUSPENDU);
                WebUtil.flash(request, "succes", "Contrat suspendu.");
            }
            case "resilier" -> {
                contrat.setStatut(StatutContrat.RESILIE);
                WebUtil.flash(request, "succes", "Contrat résilié.");
            }
            case "renouveler" -> {
                LocalDate debutNouvellePeriode = contrat.getDateFin();
                contrat.setStatut(StatutContrat.ACTIF);
                contrat.setDateFin(contrat.getDateFin().plusYears(1));
                contrat = contratRepository.save(contrat);
                int n = paiementService.genererEcheancier(contrat, ContratController.nbEcheances(request),
                        debutNouvellePeriode.isAfter(LocalDate.now()) ? debutNouvellePeriode : LocalDate.now());
                WebUtil.flash(request, "succes", "Contrat renouvelé jusqu'au " + WebUtil.date(contrat.getDateFin()) + "."
                        + (n > 0 ? " " + n + " échéance(s) générée(s)." : ""));
                return "redirect:" + base + "?action=detail&id=" + id;
            }
            default -> {
                return "redirect:" + base + "?action=detail&id=" + id;
            }
        }
        contratRepository.save(contrat);
        return "redirect:" + base + "?action=detail&id=" + id;
    }
}
