package fr.grouped.projet_assurance;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class ConnexionTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private DataSource dataSource;

    @Test
    void sessionFactoryEstInitialisee() {
        assertNotNull(entityManager, "EntityManager null → vérifier application.properties");
    }

    @Test
    void sessionPeutEtreOuverte() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertFalse(connection.isClosed(), "Connexion fermée → vérifier MySQL + config");
        }
    }
}
