package fr.grouped.projet_assurance.controller;

import fr.grouped.projet_assurance.model.PieceJointe;
import fr.grouped.projet_assurance.model.Utilisateur;
import fr.grouped.projet_assurance.repository.PieceJointeRepository;
import fr.grouped.projet_assurance.util.FichierUtil;
import fr.grouped.projet_assurance.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

// Téléchargement sécurisé d'une pièce jointe (agent/admin ou propriétaire)
@Controller
public class PieceJointeController {

    private final PieceJointeRepository pieceJointeRepository;

    public PieceJointeController(PieceJointeRepository pieceJointeRepository) {
        this.pieceJointeRepository = pieceJointeRepository;
    }

    @GetMapping("/pieces-jointes")
    public void telecharger(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Utilisateur u = WebUtil.utilisateurConnecte(req);
        Integer id = WebUtil.parseId(req.getParameter("id"));
        PieceJointe pj = (id == null) ? null : pieceJointeRepository.findPieceJointeAvecProprietaire(id);

        boolean autorise = pj != null && ("AGENT".equals(u.getRole()) || "ADMIN".equals(u.getRole())
                || pj.getSinistre().getContrat().getUtilisateur().getIdUtilisateur() == u.getIdUtilisateur());
        if (!autorise) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Path fichier = FichierUtil.resoudre(pj.getCheminFichier());
        if (!Files.isRegularFile(fichier)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Fichier introuvable sur le serveur");
            return;
        }

        String type = FichierUtil.TYPES_AUTORISES.getOrDefault(
                FichierUtil.extension(pj.getCheminFichier()), "application/octet-stream");
        String nomEncode = URLEncoder.encode(pj.getNomFichier(), StandardCharsets.UTF_8).replace("+", "%20");

        resp.setContentType(type);
        resp.setContentLengthLong(Files.size(fichier));
        // inline : PDF et images s'ouvrent dans le navigateur ; nosniff : pas d'interprétation en HTML
        resp.setHeader("Content-Disposition", "inline; filename*=UTF-8''" + nomEncode);
        resp.setHeader("X-Content-Type-Options", "nosniff");
        Files.copy(fichier, resp.getOutputStream());
    }
}
