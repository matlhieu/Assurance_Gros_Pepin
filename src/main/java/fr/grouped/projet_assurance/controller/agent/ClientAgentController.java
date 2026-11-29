package fr.grouped.projet_assurance.controller.agent;

import fr.grouped.projet_assurance.model.Contrat;
import fr.grouped.projet_assurance.model.Paiement;
import fr.grouped.projet_assurance.model.Sinistre;
import fr.grouped.projet_assurance.model.Utilisateur;
import fr.grouped.projet_assurance.model.enums.StatutContrat;
import fr.grouped.projet_assurance.repository.ContratRepository;
import fr.grouped.projet_assurance.repository.PaiementRepository;
import fr.grouped.projet_assurance.repository.SinistreRepository;
import fr.grouped.projet_assurance.repository.UtilisateurRepository;
import fr.grouped.projet_assurance.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Liste et fiche des clients pour l'agent
@Controller
public class ClientAgentController {

    private final UtilisateurRepository utilisateurRepository;
    private final ContratRepository contratRepository;
    private final SinistreRepository sinistreRepository;
    private final PaiementRepository paiementRepository;

    public ClientAgentController(UtilisateurRepository utilisateurRepository,
                                 ContratRepository contratRepository,
                                 SinistreRepository sinistreRepository,
                                 PaiementRepository paiementRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.contratRepository = contratRepository;
        this.sinistreRepository = sinistreRepository;
        this.paiementRepository = paiementRepository;
    }

    public record LigneClient(Utilisateur client, long nbContrats, long nbActifs, long nbSinistresEnCours) {
        public Utilisateur getClient() { return client; }
        public long getNbContrats() { return nbContrats; }
        public long getNbActifs() { return nbActifs; }
        public long getNbSinistresEnCours() { return nbSinistresEnCours; }
    }

    @GetMapping("/agent/clients")
    public String afficher(HttpServletRequest req, HttpServletResponse resp, Model model) throws IOException {
        Integer id = WebUtil.parseId(req.getParameter("id"));
        if (id != null) {
            return afficherFiche(id, resp, model);
        }

        List<Contrat> contrats = contratRepository.findAllAvecDetails();
        List<Sinistre> sinistres = sinistreRepository.findAllAvecDetails();

        // Regroupement par id client (une seule requête par table au lieu d'une par client)
        Map<Integer, long[]> stats = new HashMap<>();   // [contrats, actifs, sinistres en cours]
        for (Contrat c : contrats) {
            long[] s = stats.computeIfAbsent(c.getUtilisateur().getIdUtilisateur(), k -> new long[3]);
            s[0]++;
            if (c.getStatut() == StatutContrat.ACTIF) s[1]++;
        }
        for (Sinistre s : sinistres) {
            if (!"REFUSE".equals(s.getStatut()) && !"INDEMNISE".equals(s.getStatut())) {
                stats.computeIfAbsent(s.getContrat().getUtilisateur().getIdUtilisateur(), k -> new long[3])[2]++;
            }
        }

        List<Utilisateur> clients = utilisateurRepository.findByRole("CLIENT");
        String q = req.getParameter("q");
        if (q != null && !q.isBlank()) {
            String r = q.trim().toLowerCase(Locale.ROOT);
            clients = clients.stream().filter(u ->
                    u.getNom().toLowerCase(Locale.ROOT).contains(r)
                 || u.getPrenom().toLowerCase(Locale.ROOT).contains(r)
                 || u.getEmail().toLowerCase(Locale.ROOT).contains(r))
                .toList();
        }

        List<LigneClient> lignes = clients.stream()
                .sorted(Comparator.comparing(Utilisateur::getNom, String.CASE_INSENSITIVE_ORDER))
                .map(u -> {
                    long[] s = stats.getOrDefault(u.getIdUtilisateur(), new long[3]);
                    return new LigneClient(u, s[0], s[1], s[2]);
                })
                .toList();

        model.addAttribute("lignes", lignes);
        model.addAttribute("nbClients", utilisateurRepository.findByRole("CLIENT").size());
        return "views/agent/clients/liste";
    }

    private String afficherFiche(Integer id, HttpServletResponse resp, Model model) throws IOException {
        Utilisateur client = utilisateurRepository.findById(id).orElse(null);
        if (client == null || !"CLIENT".equals(client.getRole())) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
        List<Paiement> paiements = paiementRepository.findByClientId(id);
        BigDecimal enAttente = paiements.stream().filter(p -> "EN_ATTENTE".equals(p.getStatut()))
                .map(Paiement::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal paye = paiements.stream().filter(p -> "EFFECTUE".equals(p.getStatut()))
                .map(Paiement::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("client", client);
        model.addAttribute("contrats", contratRepository.findByClientAvecDetails(id));
        model.addAttribute("sinistres", sinistreRepository.findByClientAvecDetails(id));
        model.addAttribute("paiements", paiements);
        model.addAttribute("totalEnAttente", enAttente);
        model.addAttribute("totalPaye", paye);
        return "views/agent/clients/fiche";
    }
}
