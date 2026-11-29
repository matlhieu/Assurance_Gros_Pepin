package fr.grouped.projet_assurance.controller.client;

import fr.grouped.projet_assurance.model.Contrat;
import fr.grouped.projet_assurance.model.PieceJointe;
import fr.grouped.projet_assurance.model.Sinistre;
import fr.grouped.projet_assurance.model.Utilisateur;
import fr.grouped.projet_assurance.model.enums.StatutContrat;
import fr.grouped.projet_assurance.repository.ContratRepository;
import fr.grouped.projet_assurance.repository.PieceJointeRepository;
import fr.grouped.projet_assurance.repository.SinistreRepository;
import fr.grouped.projet_assurance.service.SinistreService;
import fr.grouped.projet_assurance.util.FichierUtil;
import fr.grouped.projet_assurance.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Year;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

// Déclaration et suivi des sinistres côté client
@Controller
public class SinistreClientController {

    private static final Logger log = LoggerFactory.getLogger(SinistreClientController.class);

    public static final List<String> TYPES_SINISTRE = List.of(
            "Accident", "Vol", "Incendie", "Dégât des eaux", "Bris de glace",
            "Catastrophe naturelle", "Santé", "Autre");
    private static final int MAX_FICHIERS = 5;

    private final SinistreRepository sinistreRepository;
    private final ContratRepository contratRepository;
    private final PieceJointeRepository pieceJointeRepository;
    private final SinistreService sinistreService;

    public SinistreClientController(SinistreRepository sinistreRepository,
                                    ContratRepository contratRepository,
                                    PieceJointeRepository pieceJointeRepository,
                                    SinistreService sinistreService) {
        this.sinistreRepository = sinistreRepository;
        this.contratRepository = contratRepository;
        this.pieceJointeRepository = pieceJointeRepository;
        this.sinistreService = sinistreService;
    }

    @GetMapping("/client/sinistres")
    public String listerOuDetail(HttpServletRequest req, HttpServletResponse resp, Model model) throws IOException {
        Utilisateur u = WebUtil.utilisateurConnecte(req);
        WebUtil.consommerFlash(req);

        Integer id = WebUtil.parseId(req.getParameter("id"));
        if (id == null) {
            model.addAttribute("sinistres", sinistreRepository.findByClientAvecDetails(u.getIdUtilisateur()));
            return "views/client/sinistres/liste";
        }

        Sinistre s = sinistreRepository.findByIdAvecDetails(id);
        if (s == null || s.getContrat().getUtilisateur().getIdUtilisateur() != u.getIdUtilisateur()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
        model.addAttribute("sinistre", s);
        return "views/client/sinistres/detail";
    }

    @GetMapping("/client/sinistres/declarer")
    public String afficherFormulaire(HttpServletRequest req, Model model) {
        WebUtil.consommerFlash(req);
        return preparerFormulaire(WebUtil.utilisateurConnecte(req), model);
    }

    @PostMapping("/client/sinistres/declarer")
    public String declarer(@RequestParam(required = false) String idContrat,
                           @RequestParam(required = false) String typeSinistre,
                           @RequestParam(required = false) String description,
                           @RequestParam(required = false) String montantEstime,
                           @RequestParam(value = "piecesJointes", required = false) MultipartFile[] piecesJointes,
                           HttpServletRequest req,
                           Model model) throws IOException {
        Utilisateur u = WebUtil.utilisateurConnecte(req);
        Map<String, String> erreurs = new LinkedHashMap<>();

        Contrat contrat = null;
        Integer idContratVal = WebUtil.parseId(idContrat);
        if (idContratVal != null) {
            contrat = contratRepository.findByIdAvecDetails(idContratVal);
        }
        if (contrat == null || contrat.getUtilisateur().getIdUtilisateur() != u.getIdUtilisateur()) {
            erreurs.put("idContrat", "Veuillez choisir un de vos contrats.");
            contrat = null;
        } else if (contrat.getStatut() != StatutContrat.ACTIF) {
            erreurs.put("idContrat", "Ce contrat n'est pas actif : impossible d'y déclarer un sinistre.");
        }

        if (typeSinistre == null || !TYPES_SINISTRE.contains(typeSinistre)) {
            erreurs.put("typeSinistre", "Veuillez choisir un type de sinistre.");
        }
        if (description == null || description.trim().length() < 10) {
            erreurs.put("description", "Décrivez le sinistre (10 caractères minimum).");
        } else if (description.length() > 2000) {
            erreurs.put("description", "Description trop longue (2000 caractères maximum).");
        }
        BigDecimal montant = WebUtil.parseMontant(montantEstime);
        if (montant == null) {
            erreurs.put("montantEstime", "Indiquez un montant estimé supérieur à 0.");
        } else if (montant.compareTo(new BigDecimal("1000000")) > 0) {
            erreurs.put("montantEstime", "Montant trop élevé.");
        }

        List<MultipartFile> fichiers = filtrerFichiers(piecesJointes);
        if (fichiers.isEmpty()) {
            erreurs.put("piecesJointes", "Au moins une pièce justificative est obligatoire (photo, facture, constat…).");
        } else if (fichiers.size() > MAX_FICHIERS) {
            erreurs.put("piecesJointes", "5 fichiers maximum.");
        } else {
            for (MultipartFile f : fichiers) {
                String err = FichierUtil.verifier(f);
                if (err != null) {
                    erreurs.put("piecesJointes", err);
                    break;
                }
            }
        }

        if (!erreurs.isEmpty()) {
            model.addAttribute("erreurs", erreurs);
            return preparerFormulaire(u, model);
        }

        Sinistre s = new Sinistre();
        s.setNumeroSinistre("SIN-" + Year.now() + "-"
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT));
        s.setContrat(contrat);
        s.setTypeSinistre(typeSinistre);
        s.setDescription(description.trim());
        s.setMontantEstime(montant);

        List<String> fichiersEcrits = new ArrayList<>();
        try {
            for (MultipartFile f : fichiers) {
                String nomStocke = FichierUtil.enregistrer(f);
                fichiersEcrits.add(nomStocke);
                PieceJointe pj = new PieceJointe();
                pj.setNomFichier(FichierUtil.nomAffichable(f));
                pj.setCheminFichier(nomStocke);
                pj.setSinistre(s);
                s.getPiecesJointes().add(pj);
            }
            sinistreService.declarerSinistre(s);
        } catch (Exception e) {
            // En cas d'échec, on ne laisse pas de fichiers orphelins sur le disque
            fichiersEcrits.forEach(FichierUtil::supprimerSilencieusement);
            log.error("Échec de la déclaration de sinistre", e);
            erreurs.put("global", "La déclaration n'a pas pu être enregistrée. Réessayez plus tard.");
            model.addAttribute("erreurs", erreurs);
            return preparerFormulaire(u, model);
        }

        WebUtil.flash(req, "succes", "Votre sinistre " + s.getNumeroSinistre()
                + " a bien été déclaré. Un agent va l'examiner.");
        return "redirect:/client/sinistres?id=" + s.getIdSinistre();
    }

    // Ajout de justificatifs sur un sinistre non clos
    @PostMapping("/client/sinistres/pieces")
    public String ajouterPieces(@RequestParam(required = false) String id,
                                @RequestParam(value = "piecesJointes", required = false) MultipartFile[] piecesJointes,
                                HttpServletRequest req,
                                HttpServletResponse resp) throws IOException {
        Utilisateur u = WebUtil.utilisateurConnecte(req);
        Integer sinistreId = WebUtil.parseId(id);
        Sinistre s = (sinistreId == null) ? null : sinistreRepository.findByIdAvecDetails(sinistreId);
        if (s == null || s.getContrat().getUtilisateur().getIdUtilisateur() != u.getIdUtilisateur()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
        String retour = "redirect:/client/sinistres?id=" + sinistreId;
        if ("REFUSE".equals(s.getStatut()) || "INDEMNISE".equals(s.getStatut())) {
            WebUtil.flash(req, "erreur", "Ce dossier est clos : il n'est plus possible d'ajouter de justificatif.");
            return retour;
        }

        List<MultipartFile> fichiers = filtrerFichiers(piecesJointes);
        String erreur = null;
        if (fichiers.isEmpty()) erreur = "Choisissez au moins un fichier.";
        else if (s.getPiecesJointes().size() + fichiers.size() > 10) erreur = "10 justificatifs maximum par sinistre.";
        else {
            for (MultipartFile f : fichiers) {
                erreur = FichierUtil.verifier(f);
                if (erreur != null) break;
            }
        }
        if (erreur != null) {
            WebUtil.flash(req, "erreur", erreur);
            return retour;
        }

        List<String> ecrits = new ArrayList<>();
        List<PieceJointe> pieces = new ArrayList<>();
        try {
            for (MultipartFile f : fichiers) {
                String nomStocke = FichierUtil.enregistrer(f);
                ecrits.add(nomStocke);
                PieceJointe pj = new PieceJointe();
                pj.setNomFichier(FichierUtil.nomAffichable(f));
                pj.setCheminFichier(nomStocke);
                pj.setSinistre(s);
                pieces.add(pj);
            }
            pieceJointeRepository.saveAll(pieces);
        } catch (Exception e) {
            ecrits.forEach(FichierUtil::supprimerSilencieusement);
            log.error("Échec de l'ajout de pièces jointes", e);
            WebUtil.flash(req, "erreur", "Les fichiers n'ont pas pu être enregistrés. Réessayez plus tard.");
            return retour;
        }
        WebUtil.flash(req, "succes", pieces.size() + " justificatif(s) ajouté(s). L'agent en charge du dossier les verra tout de suite.");
        return retour;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String fichierTropVolumineux(HttpServletRequest req, Model model) {
        if (req.getServletPath().endsWith("/pieces")) {
            WebUtil.flash(req, "erreur", "Fichiers trop volumineux : 5 Mo maximum par fichier.");
            Integer id = WebUtil.parseId(req.getParameter("id"));
            return id == null ? "redirect:/client/sinistres" : "redirect:/client/sinistres?id=" + id;
        }
        Map<String, String> erreurs = new LinkedHashMap<>();
        erreurs.put("piecesJointes", "Fichiers trop volumineux : 5 Mo maximum par fichier.");
        model.addAttribute("erreurs", erreurs);
        return preparerFormulaire(WebUtil.utilisateurConnecte(req), model);
    }

    private static List<MultipartFile> filtrerFichiers(MultipartFile[] piecesJointes) {
        List<MultipartFile> fichiers = new ArrayList<>();
        if (piecesJointes == null) return fichiers;
        for (MultipartFile f : piecesJointes) {
            if (f != null && !f.isEmpty() && f.getOriginalFilename() != null && !f.getOriginalFilename().isBlank()) {
                fichiers.add(f);
            }
        }
        return fichiers;
    }

    private String preparerFormulaire(Utilisateur u, Model model) {
        List<Contrat> contratsActifs = contratRepository.findByClientAvecDetails(u.getIdUtilisateur()).stream()
                .filter(c -> c.getStatut() == StatutContrat.ACTIF)
                .toList();
        model.addAttribute("contratsActifs", contratsActifs);
        model.addAttribute("typesSinistre", TYPES_SINISTRE);
        return "views/client/sinistres/declarer";
    }
}
