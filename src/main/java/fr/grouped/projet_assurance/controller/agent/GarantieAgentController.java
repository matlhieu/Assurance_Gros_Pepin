package fr.grouped.projet_assurance.controller.agent;

import fr.grouped.projet_assurance.model.Contrat;
import fr.grouped.projet_assurance.model.Garantie;
import fr.grouped.projet_assurance.model.TypeAssurance;
import fr.grouped.projet_assurance.model.enums.StatutContrat;
import fr.grouped.projet_assurance.repository.ContratRepository;
import fr.grouped.projet_assurance.repository.GarantieRepository;
import fr.grouped.projet_assurance.repository.TypeAssuranceRepository;
import fr.grouped.projet_assurance.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Catalogue et CRUD des garanties côté agent
@Controller
@RequestMapping("/agent/garanties")
public class GarantieAgentController {

    private final TypeAssuranceRepository typeAssuranceRepository;
    private final GarantieRepository garantieRepository;
    private final ContratRepository contratRepository;

    public GarantieAgentController(TypeAssuranceRepository typeAssuranceRepository,
                                   GarantieRepository garantieRepository,
                                   ContratRepository contratRepository) {
        this.typeAssuranceRepository = typeAssuranceRepository;
        this.garantieRepository = garantieRepository;
        this.contratRepository = contratRepository;
    }

    @GetMapping
    public String afficher(HttpServletRequest req, Model model) {
        WebUtil.consommerFlash(req);
        Integer idModif = WebUtil.parseId(req.getParameter("modifier"));
        if (idModif != null) {
            model.addAttribute("garantieModifiee", garantieRepository.findById(idModif).orElse(null));
        }
        return preparerVue(model);
    }

    private String preparerVue(Model model) {
        List<TypeAssurance> types = typeAssuranceRepository.findAllAvecGaranties();
        List<Contrat> contrats = contratRepository.findAllAvecDetails();

        Map<Integer, Long> actifs = new HashMap<>();     // contrats actifs qui incluent la garantie
        Map<Integer, Long> usages = new HashMap<>();     // tous contrats + produits (bloque la suppression)
        for (Contrat c : contrats) {
            for (Garantie g : c.getGaranties()) {
                usages.merge(g.getIdGarantie(), 1L, Long::sum);
                if (c.getStatut() == StatutContrat.ACTIF) actifs.merge(g.getIdGarantie(), 1L, Long::sum);
            }
        }
        for (TypeAssurance t : types) {
            for (Garantie g : t.getGarantiesDisponibles()) usages.merge(g.getIdGarantie(), 1L, Long::sum);
        }

        model.addAttribute("types", types);
        model.addAttribute("garanties", garantieRepository.findAll());
        model.addAttribute("utilisation", actifs);
        model.addAttribute("usages", usages);
        return "views/agent/garanties";
    }

    @PostMapping
    public String traiter(HttpServletRequest req, HttpServletResponse resp, Model model) throws IOException {
        String action = req.getParameter("action");
        Integer id = WebUtil.parseId(req.getParameter("id"));

        if ("supprimer".equals(action)) {
            try {
                if (id != null) garantieRepository.deleteById(id);
                WebUtil.flash(req, "succes", "Garantie supprimée.");
            } catch (RuntimeException e) {
                WebUtil.flash(req, "erreur", "Cette garantie est utilisée par un contrat ou un produit : retirez-la d'abord.");
            }
            return "redirect:/agent/garanties";
        }

        if (!"enregistrer".equals(action)) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }

        String nom = req.getParameter("nom") == null ? "" : req.getParameter("nom").trim();
        String description = req.getParameter("description") == null ? "" : req.getParameter("description").trim();
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (nom.isEmpty() || nom.length() > 50) erreurs.put("nom", "Nom obligatoire (50 caractères maximum).");
        if (description.length() > 500) erreurs.put("description", "Description trop longue (500 caractères maximum).");
        boolean doublon = garantieRepository.findAll().stream()
                .anyMatch(g -> g.getNom().equalsIgnoreCase(nom) && !g.getIdGarantie().equals(id));
        if (doublon) erreurs.put("nom", "Une garantie porte déjà ce nom.");

        if (!erreurs.isEmpty()) {
            model.addAttribute("erreurs", erreurs);
            if (id != null) model.addAttribute("garantieModifiee", garantieRepository.findById(id).orElse(null));
            return preparerVue(model);
        }

        Garantie g = (id == null) ? new Garantie() : garantieRepository.findById(id).orElse(null);
        if (g == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
        g.setNom(nom);
        g.setDescription(description.isEmpty() ? null : description);
        garantieRepository.save(g);
        if (id == null) {
            WebUtil.flash(req, "succes", "Garantie « " + nom + " » créée. Vous pouvez l'ajouter à un contrat depuis sa fiche.");
        } else {
            WebUtil.flash(req, "succes", "Garantie « " + nom + " » modifiée.");
        }
        return "redirect:/agent/garanties";
    }
}
