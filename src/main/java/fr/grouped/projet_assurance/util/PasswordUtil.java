package fr.grouped.projet_assurance.util;


import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {

    private static final int ROUNDS = 12;

    private PasswordUtil() {}

    public static String hash(String motDePasseClair) {
        if (motDePasseClair == null || motDePasseClair.isEmpty()) {
            throw new IllegalArgumentException("Mot de passe vide");
        }
        return BCrypt.hashpw(motDePasseClair, BCrypt.gensalt(ROUNDS));
    }

    public static boolean check(String motDePasseClair, String hash) {
        if (motDePasseClair == null || hash == null) return false;
        try {
            return BCrypt.checkpw(motDePasseClair, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
