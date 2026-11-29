package fr.grouped.projet_assurance.controller.client;

import fr.grouped.projet_assurance.model.Contrat;
import fr.grouped.projet_assurance.model.Garantie;
import fr.grouped.projet_assurance.model.Utilisateur;
import fr.grouped.projet_assurance.model.enums.StatutContrat;
import fr.grouped.projet_assurance.repository.ContratRepository;
import fr.grouped.projet_assurance.repository.GarantieRepository;
import fr.grouped.projet_assurance.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

// Garanties couvertes et non couvertes du client connecté
@Controller
public class GarantieClientController {

    private final ContratRepository contratRepository;
    private final GarantieRepository garantieRepository;

    public GarantieClientController(ContratRepository contratRepository, GarantieRepository garantieRepository) {
        this.contratRepository = contratRepository;
        this.garantieRepository = garantieRepository;
    }

    @GetMapping("/client/garanties")
    public String afficher(HttpServletRequest req, Model model) {
        Utilisateur u = WebUtil.utilisateurConnecte(req);

        List<Contrat> contratsActifs = contratRepository.findByClientAvecDetails(u.getIdUtilisateur()).stream()
                .filter(c -> c.getStatut() == StatutContrat.ACTIF)
                .toList();

        // Garanties couvertes par au moins un contrat actif (sans doublon)
        Set<Integer> idsCouverts = contratsActifs.stream()
                .flatMap(c -> c.getGaranties().stream())
                .map(Garantie::getIdGarantie)
                .collect(Collectors.toSet());

        List<Garantie> nonCouvertes = garantieRepository.findAll().stream()
                .filter(g -> !idsCouverts.contains(g.getIdGarantie()))
                .toList();

        model.addAttribute("contratsActifs", contratsActifs);
        model.addAttribute("nbGarantiesCouvertes", idsCouverts.size());
        model.addAttribute("nonCouvertes", nonCouvertes);
        return "views/client/garanties";
    }
}
