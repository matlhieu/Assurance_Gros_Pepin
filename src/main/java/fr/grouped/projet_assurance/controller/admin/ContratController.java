package fr.grouped.projet_assurance.controller.admin;

import fr.grouped.projet_assurance.model.Contrat;
import fr.grouped.projet_assurance.model.Garantie;
import fr.grouped.projet_assurance.model.TypeAssurance;
import fr.grouped.projet_assurance.model.Utilisateur;
import fr.grouped.projet_assurance.model.enums.StatutContrat;
import fr.grouped.projet_assurance.repository.ContratRepository;
import fr.grouped.projet_assurance.repository.GarantieRepository;
import fr.grouped.projet_assurance.repository.TypeAssuranceRepository;
import fr.grouped.projet_assurance.repository.UtilisateurRepository;
import fr.grouped.projet_assurance.service.PaiementService;
import fr.grouped.projet_assurance.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Gestion des contrats partagée entre /agent/contrats et /admin/contrats
@Controller
public class ContratController {

    private final ContratRepository contratRepository;
    private final TypeAssuranceRepository typeAssuranceRepository;
    private final GarantieRepository garantieRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PaiementService paiementService;

    public ContratController(ContratRepository contratRepository,
                             TypeAssuranceRepository typeAssuranceRepository,
                             GarantieRepository garantieRepository,
                             UtilisateurRepository utilisateurRepository,
                             PaiementService paiementService) {
        this.contratRepository = contratRepository;
        this.typeAssuranceRepository = typeAssuranceRepository;
        this.garantieRepository = garantieRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.paiementService = paiementService;
    }

    @GetMapping({"/admin/contrats", "/agent/contrats"})
    public String afficher(HttpServletRequest request, HttpServletResponse response, Model model) throws IOException {
        WebUtil.consommerFlash(request);
        String base = request.getContextPath() + request.getServletPath();
        model.addAttribute("baseUrl", base);
        model.addAttribute("estAdmin", "ADMIN".equals(WebUtil.utilisateurConnecte(request).getRole()));

        String action = request.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "form" -> {
                Integer id = WebUtil.parseId(request.getParameter("id"));
                if (id != null) {
                    Contrat contrat = contratRepository.findByIdAvecDetails(id);
                    if (contrat == null) { response.sendError(HttpServletResponse.SC_NOT_FOUND); return null; }
                    model.addAttribute("contrat", contrat);
                }
                return preparerFormulaire(model);
            }
            case "detail" -> {
                Integer id = WebUtil.parseId(request.getParameter("id"));
                Contrat contrat = (id == null) ? null : contratRepository.findByIdAvecDetails(id);
                if (contrat == null) { response.sendError(HttpServletResponse.SC_NOT_FOUND); return null; }
                model.addAttribute("contrat", contrat);
                return "views/gestion/contrats/detail";
            }
            case "delete" -> {
                // La suppression est réservée à l'administrateur
                if (!"ADMIN".equals(WebUtil.utilisateurConnecte(request).getRole())) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return null;
                }
                Integer id = WebUtil.parseId(request.getParameter("id"));
                try {
                    if (id != null) contratRepository.deleteById(id);
                    WebUtil.flash(request, "succes", "Contrat supprimé.");
                } catch (RuntimeException e) {
                    // Contrat référencé par des sinistres ou des paiements (clé étrangère)
                    WebUtil.flash(request, "erreur", "Ce contrat a des sinistres ou des paiements : résiliez-le plutôt que de le supprimer.");
                }
                return "redirect:" + request.getServletPath();
            }
            default -> {
                return preparerListe(request, model);
            }
        }
    }

    private String preparerListe(HttpServletRequest request, Model model) {
        List<Contrat> contrats = contratRepository.findAllAvecDetails();

        Map<String, Long> compteurs = new LinkedHashMap<>();
        for (StatutContrat st : StatutContrat.values()) {
            compteurs.put(st.name(), contrats.stream().filter(c -> c.getStatut() == st).count());
        }
        model.addAttribute("compteurs", compteurs);
        model.addAttribute("nbTotal", contrats.size());
        model.addAttribute("statuts", StatutContrat.values());

        String filtre = request.getParameter("statut");
        if (filtre != null && compteurs.containsKey(filtre)) {
            StatutContrat st = StatutContrat.valueOf(filtre);
            contrats = contrats.stream().filter(c -> c.getStatut() == st).toList();
            model.addAttribute("filtreStatut", filtre);
        }
        String q = request.getParameter("q");
        if (q != null && !q.isBlank()) {
            String r = q.trim().toLowerCase(Locale.ROOT);
            contrats = contrats.stream().filter(c ->
                    c.getNumContrat().toLowerCase(Locale.ROOT).contains(r)
                 || c.getUtilisateur().getNom().toLowerCase(Locale.ROOT).contains(r)
                 || c.getUtilisateur().getPrenom().toLowerCase(Locale.ROOT).contains(r)
                 || c.getTypeAssurance().getNom().toLowerCase(Locale.ROOT).contains(r))
                .toList();
        }
        model.addAttribute("contrats", contrats);
        return "views/gestion/contrats/liste";
    }

    private String preparerFormulaire(Model model) {
        // Types avec leurs garanties : le formulaire pré-remplit la prime et coche les garanties du produit choisi
        model.addAttribute("typesAssurance", typeAssuranceRepository.findAllAvecGaranties());
        if (!model.containsAttribute("contrat")) {
            // Valeurs proposées pour un nouveau contrat (modifiables)
            model.addAttribute("numeroPropose", "CTR-" + LocalDate.now().getYear() + "-"
                    + java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT));
            model.addAttribute("debutPropose", LocalDate.now());
            model.addAttribute("finProposee", LocalDate.now().plusYears(1).minusDays(1));
        }
        model.addAttribute("toutesLesGaranties", garantieRepository.findAll());
        model.addAttribute("clients", utilisateurRepository.findByRole("CLIENT"));
        model.addAttribute("statuts", StatutContrat.values());
        return "views/gestion/contrats/form";
    }

    @PostMapping({"/admin/contrats", "/agent/contrats"})
    public String enregistrer(HttpServletRequest request, HttpServletResponse response, Model model) throws IOException {
        String servletPath = request.getServletPath();
        String base = request.getContextPath() + servletPath;
        model.addAttribute("baseUrl", base);
        model.addAttribute("estAdmin", "ADMIN".equals(WebUtil.utilisateurConnecte(request).getRole()));

        if (!"save".equals(request.getParameter("action"))) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }

        Map<String, String> erreurs = new LinkedHashMap<>();
        Integer id = WebUtil.parseId(request.getParameter("id"));
        String numContrat = request.getParameter("numContrat") == null ? "" : request.getParameter("numContrat").trim();
        Integer idClient = WebUtil.parseId(request.getParameter("idUtilisateur"));
        Integer idType = WebUtil.parseId(request.getParameter("idTypeAssurance"));
        BigDecimal prime = WebUtil.parseMontant(request.getParameter("prime"));
        LocalDate debut = parseDate(request.getParameter("dateDebut"));
        LocalDate fin = parseDate(request.getParameter("dateFin"));
        StatutContrat statut;
        try {
            statut = StatutContrat.valueOf(request.getParameter("statut"));
        } catch (RuntimeException e) {
            statut = StatutContrat.EN_ATTENTE;
        }

        if (numContrat.isEmpty() || numContrat.length() > 50) erreurs.put("numContrat", "Numéro de contrat obligatoire (50 caractères maximum).");
        Utilisateur client = (idClient == null) ? null : utilisateurRepository.findById(idClient).orElse(null);
        if (client == null || !"CLIENT".equals(client.getRole())) erreurs.put("idUtilisateur", "Choisissez un client.");
        TypeAssurance type = (idType == null) ? null : typeAssuranceRepository.findById(idType).orElse(null);
        if (type == null) erreurs.put("idTypeAssurance", "Choisissez un type d'assurance.");
        if (prime == null) erreurs.put("prime", "Prime invalide.");
        if (debut == null) erreurs.put("dateDebut", "Date d'effet invalide.");
        if (fin == null) erreurs.put("dateFin", "Date d'échéance invalide.");
        else if (debut != null && !fin.isAfter(debut)) erreurs.put("dateFin", "L'échéance doit être après la date d'effet.");

        List<Garantie> garanties = new ArrayList<>();
        String[] ids = request.getParameterValues("garanties");
        if (ids != null) {
            for (String g : ids) {
                Integer gid = WebUtil.parseId(g);
                Garantie garantie = (gid == null) ? null : garantieRepository.findById(gid).orElse(null);
                if (garantie != null) garanties.add(garantie);
            }
        }

        if (!erreurs.isEmpty()) {
            model.addAttribute("erreurs", erreurs);
            if (id != null) model.addAttribute("contrat", contratRepository.findByIdAvecDetails(id));
            return preparerFormulaire(model);
        }

        Contrat contrat = new Contrat();
        contrat.setIdContrat(id);
        contrat.setNumContrat(numContrat);
        contrat.setUtilisateur(client);
        contrat.setTypeAssurance(type);
        contrat.setPrime(prime);
        contrat.setDateDebut(debut);
        contrat.setDateFin(fin);
        contrat.setStatut(statut);
        contrat.setGaranties(garanties);

        try {
            contrat = contratRepository.save(contrat);
            if (id == null) {
                String message = "Contrat " + numContrat + " créé.";
                if (statut == StatutContrat.ACTIF) {
                    int n = paiementService.genererEcheancier(contrat, nbEcheances(request),
                            debut.isAfter(LocalDate.now()) ? debut : LocalDate.now());
                    if (n > 0) message += " " + n + " échéance(s) de paiement générée(s).";
                }
                WebUtil.flash(request, "succes", message);
            } else {
                WebUtil.flash(request, "succes", "Contrat " + numContrat + " mis à jour.");
            }
        } catch (RuntimeException e) {
            // le plus souvent : numéro de contrat déjà utilisé (colonne UNIQUE)
            erreurs.put("numContrat", "Ce numéro de contrat existe déjà.");
            model.addAttribute("erreurs", erreurs);
            if (id != null) model.addAttribute("contrat", contratRepository.findByIdAvecDetails(id));
            return preparerFormulaire(model);
        }
        return "redirect:" + servletPath + "?action=detail&id=" + contrat.getIdContrat();
    }

    // 12 (mensuel), 4 (trimestriel) ou 1 (annuel)
    public static int nbEcheances(HttpServletRequest request) {
        String v = request.getParameter("echeances");
        return "1".equals(v) ? 1 : "4".equals(v) ? 4 : 12;
    }

    private static LocalDate parseDate(String s) {
        try {
            return (s == null || s.isBlank()) ? null : LocalDate.parse(s);
        } catch (RuntimeException e) {
            return null;
        }
    }
}
