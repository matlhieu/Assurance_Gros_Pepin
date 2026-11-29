package fr.grouped.projet_assurance;

import fr.grouped.projet_assurance.model.Utilisateur;
import fr.grouped.projet_assurance.repository.UtilisateurRepository;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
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
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class GenericDAOTest {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private static int idCree;

    @Test
    @Order(1)
    void saveInsereEnBase() {
        Utilisateur u = new Utilisateur();
        u.setEmail("test-" + System.currentTimeMillis() + "@test.fr");
        u.setMotDePasse("$2a$12$fakehashforTestOnly1234567890abcdefghij");
        u.setNom("Test");
        u.setPrenom("JUnit");
        u.setRole("CLIENT");

        u = utilisateurRepository.save(u);
        assertTrue(u.getIdUtilisateur() > 0, "L'id doit être généré après save");
        idCree = u.getIdUtilisateur();
    }

    @Test
    @Order(2)
    void findByIdRetourneLUtilisateur() {
        assertTrue(idCree > 0, "Le test 1 doit avoir réussi");
        Utilisateur u = utilisateurRepository.findById(idCree).orElse(null);
        assertNotNull(u);
        assertEquals("Test", u.getNom());
        assertEquals("CLIENT", u.getRole());
    }

    @Test
    @Order(3)
    void findAllRetourneLesUtilisateurs() {
        List<Utilisateur> tous = utilisateurRepository.findAll();
        assertNotNull(tous);
        assertFalse(tous.isEmpty());
    }

    @Test
    @Order(4)
    void updateModifieEnBase() {
        Utilisateur u = utilisateurRepository.findById(idCree).orElseThrow();
        u.setNom("Modifie");
        utilisateurRepository.save(u);

        Utilisateur relu = utilisateurRepository.findById(idCree).orElseThrow();
        assertEquals("Modifie", relu.getNom());
    }

    @Test
    @Order(5)
    void deleteSupprimeEnBase() {
        utilisateurRepository.deleteById(idCree);
        assertNull(utilisateurRepository.findById(idCree).orElse(null));
    }
}
