package fr.grouped.projet_assurance.dao;

import fr.grouped.projet_assurance.model.Contrat;
import fr.grouped.projet_assurance.model.Paiement;
import fr.grouped.projet_assurance.repository.ContratRepository;
import fr.grouped.projet_assurance.repository.PaiementRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@SpringBootTest
public class PaiementDaoTest {

    @Autowired
    private PaiementRepository paiementRepository;

    @Autowired
    private ContratRepository contratRepository;

    @Test
    public void testFindAll() {
        List<Paiement> list = paiementRepository.findAllAvecContrat();
        Assertions.assertNotNull(list);
    }

    @Test
    public void testSaveUpdateDelete() {
        Paiement p = new Paiement();
        p.setMontant(new BigDecimal("120.50"));
        p.setDatePaiement(LocalDate.now());
        p.setModePaiement("CARTE");
        p.setStatut("EN_ATTENTE");

        Contrat c = contratRepository.findById(1).orElseThrow();
        p.setContrat(c);

        p = paiementRepository.save(p);
        Assertions.assertNotNull(p.getIdPaiement());

        Paiement found = paiementRepository.findById(p.getIdPaiement()).orElse(null);
        Assertions.assertNotNull(found);
        Assertions.assertEquals("EN_ATTENTE", found.getStatut());

        found.setStatut("EFFECTUE");
        paiementRepository.save(found);

        Paiement updated = paiementRepository.findById(p.getIdPaiement()).orElse(null);
        Assertions.assertNotNull(updated);
        Assertions.assertEquals("EFFECTUE", updated.getStatut());

        paiementRepository.deleteById(updated.getIdPaiement());
        Assertions.assertNull(paiementRepository.findById(updated.getIdPaiement()).orElse(null));
    }

    @Test
    public void testStatsDao() {
        BigDecimal rev = paiementRepository.sumMontantEffectue();
        BigDecimal pending = paiementRepository.sumMontantEnAttente();
        Assertions.assertNotNull(rev);
        Assertions.assertNotNull(pending);
    }
}
