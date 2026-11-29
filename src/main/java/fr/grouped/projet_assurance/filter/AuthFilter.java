package fr.grouped.projet_assurance.filter;

import fr.grouped.projet_assurance.model.Utilisateur;
import fr.grouped.projet_assurance.repository.SinistreRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

import java.io.IOException;

// Contrôle d'accès par rôle sur les espaces privés
@Component
public class AuthFilter extends HttpFilter {

    private final SinistreRepository sinistreRepository;

    public AuthFilter(SinistreRepository sinistreRepository) {
        this.sinistreRepository = sinistreRepository;
    }

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {

        String chemin = req.getServletPath();
        if (chemin == null || chemin.isEmpty()) {
            chemin = req.getRequestURI().substring(req.getContextPath().length());
        }

        if ("/".equals(chemin) || "/index.jsp".equals(chemin)
                || "/login".equals(chemin) || "/register".equals(chemin) || "/logout".equals(chemin)
                || chemin.startsWith("/css/") || chemin.startsWith("/image/")) {
            chain.doFilter(req, resp);
            return;
        }

        boolean protege = chemin.startsWith("/client/")
                || chemin.startsWith("/agent/")
                || chemin.startsWith("/admin/")
                || "/pieces-jointes".equals(chemin);
        if (!protege) {
            chain.doFilter(req, resp);
            return;
        }

        HttpSession session = req.getSession(false);
        Utilisateur u = (session != null) ? (Utilisateur) session.getAttribute("utilisateur") : null;

        if (u == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String role = u.getRole();
        boolean autorise;
        if (chemin.startsWith("/client/")) {
            autorise = "CLIENT".equals(role);
        } else if (chemin.startsWith("/agent/")) {
            autorise = "AGENT".equals(role) || "ADMIN".equals(role);
        } else if (chemin.startsWith("/admin/")) {
            autorise = "ADMIN".equals(role);
        } else {
            autorise = true;
        }

        if (!autorise) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès refusé");
            return;
        }

        // Badge du menu "Sinistres" : nombre de nouvelles déclarations à prendre en charge
        if ("AGENT".equals(role) || "ADMIN".equals(role)) {
            try {
                req.setAttribute("nbNouveauxSinistres",
                        sinistreRepository.findByStatutOrderByDateDeclarationAsc("DECLARE").size());
            } catch (RuntimeException e) {
                // le badge est un confort : une erreur ici ne doit jamais bloquer la page
            }
        }

        resp.setHeader("Cache-Control", "no-store");
        chain.doFilter(req, resp);
    }
}
