package fr.grouped.projet_assurance.controller.auth;

import fr.grouped.projet_assurance.model.Utilisateur;
import fr.grouped.projet_assurance.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/login")
public class LoginController {

    private final AuthService authService;

    public LoginController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping
    public String afficher() {
        return "views/auth/login";
    }

    @PostMapping
    public String connecter(@RequestParam(required = false) String email,
                            @RequestParam(required = false) String motDePasse,
                            HttpServletRequest req,
                            Model model) {
        if (email == null || email.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            model.addAttribute("erreur", "Email et mot de passe sont obligatoires.");
            return "views/auth/login";
        }

        Utilisateur u = authService.authentifier(email, motDePasse);
        if (u == null) {
            model.addAttribute("erreur", "Identifiants incorrects.");
            return "views/auth/login";
        }

        req.getSession().setAttribute("utilisateur", u);
        req.getSession().setAttribute("role", u.getRole());

        return switch (u.getRole()) {
            case "ADMIN" -> "redirect:/admin/dashboard";
            case "AGENT" -> "redirect:/agent/dashboard";
            default -> "redirect:/client/dashboard";
        };
    }
}
