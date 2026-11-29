package fr.grouped.projet_assurance.service;

import fr.grouped.projet_assurance.model.Utilisateur;
import fr.grouped.projet_assurance.repository.UtilisateurRepository;
import fr.grouped.projet_assurance.util.PasswordUtil;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;

    public AuthService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional
    public Utilisateur inscrire(String nom, String prenom, String email, String telephone, String adresse, String motDePasse) {
        String emailNormalise = email.trim().toLowerCase(Locale.ROOT);
        if (utilisateurRepository.existsByEmail(emailNormalise)) {
            throw new IllegalArgumentException("Cet email est déjà utilisé.");
        }

        Utilisateur u = new Utilisateur();
        u.setNom(nom.trim());
        u.setPrenom(prenom.trim());
        u.setEmail(emailNormalise);
        u.setTelephone(telephone != null && !telephone.isBlank() ? telephone.trim() : null);
        u.setAdresse(adresse != null && !adresse.isBlank() ? adresse.trim() : null);
        u.setMotDePasse(PasswordUtil.hash(motDePasse));
        u.setRole("CLIENT");

        try {
            utilisateurRepository.saveAndFlush(u);
        } catch (RuntimeException e) {
            if (isEmailAlreadyUsed(e)) {
                throw new IllegalArgumentException("Cet email est déjà utilisé.", e);
            }
            throw e;
        }
        return u;
    }

    private boolean isEmailAlreadyUsed(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation) {
                String constraintName = violation.getConstraintName();
                if (constraintName != null
                        && constraintName.toLowerCase(Locale.ROOT).contains("email")) {
                    return true;
                }

                java.sql.SQLException sqlException = violation.getSQLException();
                String message = sqlException != null
                        ? sqlException.getMessage()
                        : violation.getMessage();
                return message != null
                        && message.toLowerCase(Locale.ROOT).contains("email");
            }
        }
        return false;
    }

    @Transactional(readOnly = true)
    public Utilisateur authentifier(String email, String motDePasse) {
        if (email == null || motDePasse == null) return null;
        Utilisateur u = utilisateurRepository.findByEmail(email.trim());
        if (u == null) return null;
        if (!PasswordUtil.check(motDePasse, u.getMotDePasse())) return null;
        return u;
    }
}
