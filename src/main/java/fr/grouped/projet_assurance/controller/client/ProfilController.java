package fr.grouped.projet_assurance.controller.client;

import fr.grouped.projet_assurance.model.Utilisateur;
import fr.grouped.projet_assurance.repository.UtilisateurRepository;
import fr.grouped.projet_assurance.util.PasswordUtil;
import fr.grouped.projet_assurance.util.Validator;
import fr.grouped.projet_assurance.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

// Profil de l'utilisateur connecté (infos et changement de mot de passe)
@Controller
public class ProfilController {

    private final UtilisateurRepository utilisateurRepository;

    public ProfilController(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @GetMapping({"/client/profil", "/agent/profil", "/admin/profil"})
    public String afficher(HttpServletRequest req, Model model) {
        WebUtil.consommerFlash(req);
        return preparerVue(req, model);
    }

    @PostMapping({"/client/profil", "/agent/profil", "/admin/profil"})
    public String modifier(HttpServletRequest req, HttpServletResponse resp, Model model) throws IOException {
        Utilisateur session = WebUtil.utilisateurConnecte(req);
        // On repart toujours de la base : jamais de l'objet en session, ni d'un id envoyé par le formulaire
        Utilisateur u = utilisateurRepository.findById(session.getIdUtilisateur()).orElse(null);
        if (u == null) {
            req.getSession().invalidate();
            return "redirect:/login";
        }

        String action = req.getParameter("action");
        Map<String, String> erreurs = new LinkedHashMap<>();

        if ("infos".equals(action)) {
            String prenom = nettoyer(req.getParameter("prenom"));
            String nom = nettoyer(req.getParameter("nom"));
            String email = nettoyer(req.getParameter("email")).toLowerCase(Locale.ROOT);
            String telephone = nettoyer(req.getParameter("telephone"));
            String adresse = nettoyer(req.getParameter("adresse"));

            if (!Validator.isNonVide(prenom) || prenom.length() > 50) erreurs.put("prenom", "Indiquez votre prénom (50 caractères maximum).");
            if (!Validator.isNonVide(nom) || nom.length() > 50) erreurs.put("nom", "Indiquez votre nom (50 caractères maximum).");
            if (!Validator.isEmailValide(email) || email.length() > 100) {
                erreurs.put("email", "Adresse e-mail invalide.");
            } else {
                Utilisateur existant = utilisateurRepository.findByEmail(email);
                if (existant != null && existant.getIdUtilisateur() != u.getIdUtilisateur()) {
                    erreurs.put("email", "Cette adresse est déjà utilisée par un autre compte.");
                }
            }
            if (!telephone.isEmpty() && !Validator.isTelephoneValide(telephone)) {
                erreurs.put("telephone", "Format de téléphone invalide.");
            }
            if (adresse.length() > 255) {
                erreurs.put("adresse", "L'adresse ne doit pas dépasser 255 caractères.");
            }

            if (erreurs.isEmpty()) {
                u.setPrenom(prenom);
                u.setNom(nom);
                u.setEmail(email);
                u.setTelephone(telephone.isEmpty() ? null : telephone);
                u.setAdresse(adresse.isEmpty() ? null : adresse);
                utilisateurRepository.save(u);
                req.getSession().setAttribute("utilisateur", u);   // le header affiche les nouvelles infos
                WebUtil.flash(req, "succes", "Vos informations ont bien été mises à jour.");
                return "redirect:" + req.getServletPath();
            }

        } else if ("motDePasse".equals(action)) {
            String actuel = req.getParameter("motDePasseActuel");
            String nouveau = req.getParameter("nouveauMotDePasse");
            String confirmation = req.getParameter("confirmation");

            if (!PasswordUtil.check(actuel, u.getMotDePasse())) {
                erreurs.put("motDePasseActuel", "Mot de passe actuel incorrect.");
            }
            if (!Validator.isMotDePasseValide(nouveau)) {
                erreurs.put("nouveauMotDePasse", "Le nouveau mot de passe doit contenir au moins 6 caractères.");
            } else if (nouveau.equals(actuel)) {
                erreurs.put("nouveauMotDePasse", "Le nouveau mot de passe doit être différent de l'actuel.");
            }
            if (nouveau == null || !nouveau.equals(confirmation)) {
                erreurs.put("confirmation", "Les deux mots de passe ne correspondent pas.");
            }

            if (erreurs.isEmpty()) {
                u.setMotDePasse(PasswordUtil.hash(nouveau));
                utilisateurRepository.save(u);
                req.getSession().setAttribute("utilisateur", u);
                req.changeSessionId();   // nouvel identifiant de session après un changement d'identifiants
                WebUtil.flash(req, "succes", "Votre mot de passe a bien été modifié.");
                return "redirect:" + req.getServletPath();
            }
            model.addAttribute("ongletMotDePasse", true);

        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }

        model.addAttribute("erreurs", erreurs);
        return preparerVue(req, model);
    }

    private String preparerVue(HttpServletRequest req, Model model) {
        // Données à jour depuis la base (et non la copie en session)
        Utilisateur u = utilisateurRepository.findById(WebUtil.utilisateurConnecte(req).getIdUtilisateur()).orElse(null);
        model.addAttribute("profil", u);
        // Liens propres à l'espace courant : /client/..., /agent/... ou /admin/...
        String espace = req.getServletPath().replace("/profil", "");
        model.addAttribute("baseUrl", req.getContextPath() + req.getServletPath());
        model.addAttribute("accueilUrl", req.getContextPath() + espace + "/dashboard");
        return "views/commun/profil";
    }

    private static String nettoyer(String s) {
        return s == null ? "" : s.trim();
    }
}
