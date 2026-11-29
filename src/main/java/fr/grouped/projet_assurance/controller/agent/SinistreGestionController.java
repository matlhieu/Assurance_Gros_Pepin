package fr.grouped.projet_assurance.controller.agent;

import fr.grouped.projet_assurance.model.Sinistre;
import fr.grouped.projet_assurance.repository.SinistreRepository;
import fr.grouped.projet_assurance.service.SinistreService;
import fr.grouped.projet_assurance.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Traitement des sinistres côté agent et admin
@Controller
public class SinistreGestionController {

    public static final List<String> STATUTS = List.of("DECLARE", "EN_ANALYSE", "ACCEPTE", "REFUSE", "INDEMNISE");

    // Transitions autorisées entre statuts (doit correspondre à SinistreService)
    private static final Map<String, List<String>> TRANSITIONS = Map.of(
            "DECLARE", List.of("EN_ANALYSE"),
            "EN_ANALYSE", List.of("ACCEPTE", "REFUSE"));

    private final SinistreRepository sinistreRepository;
    private final SinistreService sinistreService;

    public SinistreGestionController(SinistreRepository sinistreRepository, SinistreService sinistreService) {
        this.sinistreRepository = sinistreRepository;
        this.sinistreService = sinistreService;
    }

    @GetMapping({"/agent/sinistres", "/admin/sinistres"})
    public String afficher(HttpServletRequest req, HttpServletResponse resp, Model model) throws IOException {
        WebUtil.consommerFlash(req);
        model.addAttribute("baseUrl", req.getContextPath() + req.getServletPath());

        Integer id = WebUtil.parseId(req.getParameter("id"));
        if (id != null) {
            Sinistre s = sinistreRepository.findByIdAvecDetails(id);
            if (s == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return null;
            }
            model.addAttribute("sinistre", s);
            model.addAttribute("transitionsPossibles", TRANSITIONS.getOrDefault(s.getStatut(), List.of()));
            return "views/gestion/sinistres/detail";
        }

        List<Sinistre> sinistres = sinistreRepository.findAllAvecDetails();

        // Nombre de dossiers par statut (affiché sur les onglets de filtre)
        Map<String, Long> compteurs = new LinkedHashMap<>();
        for (String st : STATUTS) {
            compteurs.put(st, sinistres.stream().filter(x -> st.equals(x.getStatut())).count());
        }
        model.addAttribute("compteurs", compteurs);
        model.addAttribute("nbTotal", sinistres.size());

        String filtre = req.getParameter("statut");
        if (filtre != null && STATUTS.contains(filtre)) {
            sinistres = sinistres.stream().filter(s -> filtre.equals(s.getStatut())).toList();
            model.addAttribute("filtreStatut", filtre);
        }
        String recherche = req.getParameter("q");
        if (recherche != null && !recherche.isBlank()) {
            String q = recherche.trim().toLowerCase(Locale.ROOT);
            sinistres = sinistres.stream().filter(s ->
                    s.getNumeroSinistre().toLowerCase(Locale.ROOT).contains(q)
                 || s.getContrat().getNumContrat().toLowerCase(Locale.ROOT).contains(q)
                 || s.getContrat().getUtilisateur().getNom().toLowerCase(Locale.ROOT).contains(q)
                 || s.getContrat().getUtilisateur().getPrenom().toLowerCase(Locale.ROOT).contains(q))
                .toList();
        }
        model.addAttribute("sinistres", sinistres);
        model.addAttribute("statuts", STATUTS);
        return "views/gestion/sinistres/liste";
    }

    @PostMapping({"/agent/sinistres", "/admin/sinistres"})
    public String traiter(HttpServletRequest req) {
        String base = req.getServletPath();
        Integer id = WebUtil.parseId(req.getParameter("id"));
        if (id == null) {
            return "redirect:" + base;
        }

        String action = req.getParameter("action");
        String statutBouton = null;
        if (action != null && action.startsWith("statut:")) {
            // un seul formulaire, plusieurs boutons : value="statut:ACCEPTE", "statut:REFUSE"...
            statutBouton = action.substring("statut:".length());
            action = "statut";
        }
        try {
            if ("statut".equals(action)) {
                String nouveauStatut = statutBouton != null ? statutBouton : req.getParameter("nouveauStatut");
                String commentaire = req.getParameter("commentaire");
                if (nouveauStatut == null || !STATUTS.contains(nouveauStatut)) {
                    throw new IllegalArgumentException("Statut invalide.");
                }
                if (commentaire != null && commentaire.length() > 2000) {
                    throw new IllegalArgumentException("Commentaire trop long (2000 caractères maximum).");
                }
                if ("REFUSE".equals(nouveauStatut) && (commentaire == null || commentaire.isBlank())) {
                    throw new IllegalArgumentException("Un refus doit être justifié par un commentaire.");
                }
                sinistreService.changerStatut(id, nouveauStatut, commentaire);
                WebUtil.flash(req, "succes", "Dossier mis à jour : " + WebUtil.libelle(nouveauStatut).toLowerCase() + ".");
            } else if ("commenter".equals(action)) {
                String commentaire = req.getParameter("commentaire");
                if (commentaire == null || commentaire.isBlank()) {
                    throw new IllegalArgumentException("Le commentaire est vide.");
                }
                if (commentaire.length() > 2000) {
                    throw new IllegalArgumentException("Commentaire trop long (2000 caractères maximum).");
                }
                Sinistre s = sinistreRepository.findById(id).orElse(null);
                if (s == null) throw new IllegalArgumentException("Sinistre introuvable.");
                if ("REFUSE".equals(s.getStatut()) || "INDEMNISE".equals(s.getStatut())) {
                    throw new IllegalArgumentException("Ce dossier est clos.");
                }
                s.setCommentaireAgent(commentaire.trim());
                sinistreRepository.save(s);
                WebUtil.flash(req, "succes", "Commentaire enregistré : le client le voit dans son espace.");
            } else if ("accepterIndemniser".equals(action)) {
                // Raccourci : accepter puis indemniser en une seule action
                BigDecimal montant = WebUtil.parseMontant(req.getParameter("montant"));
                if (montant == null) {
                    throw new IllegalArgumentException("Montant d'indemnisation invalide.");
                }
                Sinistre s = sinistreRepository.findById(id).orElse(null);
                if (s == null) throw new IllegalArgumentException("Sinistre introuvable.");
                if (montant.compareTo(s.getMontantEstime()) > 0) {
                    throw new IllegalArgumentException("Le montant ne peut pas dépasser l'estimation ("
                            + WebUtil.euros(s.getMontantEstime()) + ").");
                }
                sinistreService.changerStatut(id, "ACCEPTE", req.getParameter("commentaire"));
                sinistreService.indemniserSinistre(id, montant);
                WebUtil.flash(req, "succes", "Sinistre accepté et indemnisé de " + WebUtil.euros(montant) + ". Le dossier est clos.");
            } else if ("indemniser".equals(action)) {
                BigDecimal montant = WebUtil.parseMontant(req.getParameter("montant"));
                if (montant == null) {
                    throw new IllegalArgumentException("Montant d'indemnisation invalide.");
                }
                String commentaire = req.getParameter("commentaire");
                if (commentaire != null && !commentaire.isBlank() && commentaire.length() <= 2000) {
                    Sinistre s = sinistreRepository.findById(id).orElse(null);
                    if (s != null) {
                        s.setCommentaireAgent(commentaire.trim());
                        sinistreRepository.save(s);
                    }
                }
                sinistreService.indemniserSinistre(id, montant);
                WebUtil.flash(req, "succes", "Indemnisation de " + WebUtil.euros(montant) + " enregistrée. Le dossier est clos.");
            } else {
                throw new IllegalArgumentException("Action inconnue.");
            }
        } catch (Exception e) {
            WebUtil.flash(req, "erreur", e.getMessage() != null ? e.getMessage() : "Opération impossible.");
        }
        return "redirect:" + base + "?id=" + id;
    }
}
