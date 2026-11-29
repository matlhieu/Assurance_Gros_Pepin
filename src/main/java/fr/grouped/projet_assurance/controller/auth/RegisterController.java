package fr.grouped.projet_assurance.controller.auth;

import fr.grouped.projet_assurance.model.Utilisateur;
import fr.grouped.projet_assurance.service.AuthService;
import fr.grouped.projet_assurance.util.Validator;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/register")
public class RegisterController {

    private final AuthService authService;

    public RegisterController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping
    public String afficher(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Utilisateur u = (session != null) ? (Utilisateur) session.getAttribute("utilisateur") : null;
        if (u != null) {
            return switch (u.getRole()) {
                case "ADMIN" -> "redirect:/admin/dashboard";
                case "AGENT" -> "redirect:/agent/dashboard";
                default -> "redirect:/client/dashboard";
            };
        }
        return "views/auth/register";
    }

    @PostMapping
    public String inscrire(@RequestParam(required = false) String nom,
                           @RequestParam(required = false) String prenom,
                           @RequestParam(required = false) String email,
                           @RequestParam(required = false) String telephone,
                           @RequestParam(required = false) String adresse,
                           @RequestParam(required = false) String motDePasse,
                           @RequestParam(required = false) String confirmation,
                           HttpServletRequest request,
                           Model model) {

        nom = nom != null ? nom.trim() : null;
        prenom = prenom != null ? prenom.trim() : null;
        email = email != null ? email.trim() : null;
        telephone = telephone != null ? telephone.trim() : null;
        adresse = adresse != null ? adresse.trim() : null;

        Map<String, String> erreurs = new HashMap<>();

        if (!Validator.isNonVide(nom)) {
            erreurs.put("nom", "Le nom est obligatoire.");
        } else if (nom.length() > 50) {
            erreurs.put("nom", "Le nom ne doit pas dépasser 50 caractères.");
        }

        if (!Validator.isNonVide(prenom)) {
            erreurs.put("prenom", "Le prénom est obligatoire.");
        } else if (prenom.length() > 50) {
            erreurs.put("prenom", "Le prénom ne doit pas dépasser 50 caractères.");
        }

        if (!Validator.isNonVide(email)) {
            erreurs.put("email", "L'email est obligatoire.");
        } else if (!Validator.isEmailValide(email)) {
            erreurs.put("email", "Format d'email invalide.");
        }

        if (!Validator.isNonVide(telephone)) {
            erreurs.put("telephone", "Le téléphone est obligatoire.");
        } else if (!Validator.isTelephoneValide(telephone)) {
            erreurs.put("telephone", "Format de téléphone invalide.");
        }

        if (!Validator.isNonVide(adresse)) {
            erreurs.put("adresse", "L'adresse est obligatoire.");
        } else if (adresse.length() > 255) {
            erreurs.put("adresse", "L'adresse ne doit pas dépasser 255 caractères.");
        }

        if (!Validator.isNonVide(motDePasse)) {
            erreurs.put("motDePasse", "Le mot de passe est obligatoire.");
        } else if (!Validator.isMotDePasseValide(motDePasse)) {
            erreurs.put("motDePasse", "Le mot de passe doit contenir au moins 6 caractères.");
        }

        if (motDePasse == null || !motDePasse.equals(confirmation)) {
            erreurs.put("confirmation", "Les mots de passe ne correspondent pas.");
        }

        if (!erreurs.isEmpty()) {
            remplirSaisie(model, erreurs, nom, prenom, email, telephone, adresse);
            return "views/auth/register";
        }

        try {
            Utilisateur utilisateur = authService.inscrire(nom, prenom, email, telephone, adresse, motDePasse);
            HttpSession session = request.getSession();
            request.changeSessionId();
            session.setAttribute("utilisateur", utilisateur);
            session.setAttribute("role", utilisateur.getRole());
            return "redirect:/client/dashboard";
        } catch (IllegalArgumentException e) {
            erreurs.put("email", e.getMessage());
            remplirSaisie(model, erreurs, nom, prenom, email, telephone, adresse);
            return "views/auth/register";
        }
    }

    private static void remplirSaisie(Model model, Map<String, String> erreurs,
                                      String nom, String prenom, String email,
                                      String telephone, String adresse) {
        model.addAttribute("erreurs", erreurs);
        model.addAttribute("nom", nom);
        model.addAttribute("prenom", prenom);
        model.addAttribute("email", email);
        model.addAttribute("telephone", telephone);
        model.addAttribute("adresse", adresse);
    }
}
