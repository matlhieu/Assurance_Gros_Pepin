package fr.grouped.projet_assurance.controller.auth;

import fr.grouped.projet_assurance.model.Utilisateur;
import fr.grouped.projet_assurance.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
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
    public String afficher(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        Utilisateur u = (session != null) ? (Utilisateur) session.getAttribute("utilisateur") : null;
        if (u != null) {
            return redirectionParRole(u);
        }
        return "views/auth/login";
    }

    @PostMapping
    public String connecter(@RequestParam(required = false) String email,
                            @RequestParam(required = false) String motDePasse,
                            HttpServletRequest req,
                            Model model) {
        String emailPropre = email != null ? email.trim() : null;
        if (emailPropre == null || emailPropre.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            model.addAttribute("erreur", "Email et mot de passe sont obligatoires.");
            return "views/auth/login";
        }

        Utilisateur u = authService.authentifier(emailPropre, motDePasse);
        if (u == null) {
            model.addAttribute("erreur", "Identifiants incorrects.");
            return "views/auth/login";
        }

        HttpSession session = req.getSession();
        req.changeSessionId();
        session.setAttribute("utilisateur", u);
        session.setAttribute("role", u.getRole());

        return redirectionParRole(u);
    }

    private String redirectionParRole(Utilisateur u) {
        return switch (u.getRole()) {
            case "ADMIN" -> "redirect:/admin/dashboard";
            case "AGENT" -> "redirect:/agent/dashboard";
            default -> "redirect:/client/dashboard";
        };
    }
}
