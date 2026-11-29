package fr.grouped.projet_assurance.controller.client;

import fr.grouped.projet_assurance.model.Contrat;
import fr.grouped.projet_assurance.model.Utilisateur;
import fr.grouped.projet_assurance.repository.ContratRepository;
import fr.grouped.projet_assurance.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;

// Contrats du client connecté
@Controller
public class ContratClientController {

    private final ContratRepository contratRepository;

    public ContratClientController(ContratRepository contratRepository) {
        this.contratRepository = contratRepository;
    }

    @GetMapping("/client/contrats")
    public String afficher(HttpServletRequest req, HttpServletResponse resp, Model model) throws IOException {
        Utilisateur u = WebUtil.utilisateurConnecte(req);
        Integer id = WebUtil.parseId(req.getParameter("id"));

        if (id == null) {
            model.addAttribute("contrats", contratRepository.findByClientAvecDetails(u.getIdUtilisateur()));
            return "views/client/contrats/liste";
        }

        Contrat contrat = contratRepository.findByIdAvecDetails(id);
        // Un client ne voit que SES contrats (sinon 404, pour ne pas révéler qu'il existe)
        if (contrat == null || contrat.getUtilisateur().getIdUtilisateur() != u.getIdUtilisateur()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
        model.addAttribute("contrat", contrat);
        return "views/client/contrats/detail";
    }
}
