package fr.grouped.projet_assurance.util;

import fr.grouped.projet_assurance.model.enums.StatutContrat;
import fr.grouped.projet_assurance.repository.ContratRepository;
import jakarta.servlet.ServletContext;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class ExpirationContratsListener {

    private final ContratRepository contratRepository;
    private final ServletContext servletContext;

    public ExpirationContratsListener(ContratRepository contratRepository, ServletContext servletContext) {
        this.contratRepository = contratRepository;
        this.servletContext = servletContext;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(fixedRate = 6 * 60 * 60 * 1000L)
    public void expirerContratsEchus() {
        try {
            int n = contratRepository.expirerContratsEchus(
                    StatutContrat.EXPIRE, StatutContrat.ACTIF, LocalDate.now());
            if (n > 0) servletContext.log(n + " contrat(s) passé(s) en EXPIRE");
        } catch (RuntimeException e) {
            servletContext.log("Expiration des contrats impossible : " + e.getMessage());
        }
    }
}
