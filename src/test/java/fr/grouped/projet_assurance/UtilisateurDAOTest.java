package fr.grouped.projet_assurance;

import fr.grouped.projet_assurance.model.Utilisateur;
import fr.grouped.projet_assurance.repository.UtilisateurRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UtilisateurDAOTest {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private static final String EMAIL_TEST = "auth-test@assurance.fr";

    @BeforeAll
    void init() {
        Utilisateur ancien = utilisateurRepository.findByEmail(EMAIL_TEST);
        if (ancien != null) utilisateurRepository.deleteById(ancien.getIdUtilisateur());
    }

    @AfterAll
    void cleanup() {
        Utilisateur u = utilisateurRepository.findByEmail(EMAIL_TEST);
        if (u != null) utilisateurRepository.deleteById(u.getIdUtilisateur());
    }

    @Test
    @Order(1)
    void emailExistsFauxPourEmailInconnu() {
        assertFalse(utilisateurRepository.existsByEmail("inexistant-" + System.currentTimeMillis() + "@nope.fr"));
    }

    @Test
    @Order(2)
    void savePuisEmailExistsVrai() {
        Utilisateur u = new Utilisateur();
        u.setEmail(EMAIL_TEST);
        u.setMotDePasse("$2a$12$fakehashfakehashfakehashfakehashfakehashfake");
        u.setNom("Auth");
        u.setPrenom("Test");
        u.setRole("CLIENT");
        utilisateurRepository.save(u);

        assertTrue(utilisateurRepository.existsByEmail(EMAIL_TEST));
    }

    @Test
    @Order(3)
    void findByEmailRetourneLeBonUtilisateur() {
        Utilisateur u = utilisateurRepository.findByEmail(EMAIL_TEST);
        assertNotNull(u);
        assertEquals(EMAIL_TEST, u.getEmail());
        assertEquals("Auth", u.getNom());
    }

    @Test
    @Order(4)
    void findByEmailRetourneNullSiAbsent() {
        assertNull(utilisateurRepository.findByEmail("vraiment-inexistant@nope.fr"));
    }

    @Test
    @Order(5)
    void findByRoleRetourneLesClients() {
        List<Utilisateur> clients = utilisateurRepository.findByRole("CLIENT");
        assertNotNull(clients);
        assertFalse(clients.isEmpty());
        for (Utilisateur c : clients) {
            assertEquals("CLIENT", c.getRole());
        }
    }
}
