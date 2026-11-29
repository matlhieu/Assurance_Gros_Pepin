package fr.grouped.projet_assurance.controller.admin;

import fr.grouped.projet_assurance.repository.ContratRepository;
import fr.grouped.projet_assurance.repository.PaiementRepository;
import fr.grouped.projet_assurance.repository.SinistreRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;

@Controller
public class DashboardController {

    private final PaiementRepository paiementRepository;
    private final SinistreRepository sinistreRepository;
    private final ContratRepository contratRepository;

    public DashboardController(PaiementRepository paiementRepository,
                               SinistreRepository sinistreRepository,
                               ContratRepository contratRepository) {
        this.paiementRepository = paiementRepository;
        this.sinistreRepository = sinistreRepository;
        this.contratRepository = contratRepository;
    }

    @GetMapping("/admin/dashboard")
    public String afficher(Model model) {
        BigDecimal totalRevenue = paiementRepository.sumMontantEffectue();
        BigDecimal pendingPayments = paiementRepository.sumMontantEnAttente();
        BigDecimal totalIndemnities = sinistreRepository.sumMontantIndemnise();

        model.addAttribute("totalRevenue", totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        model.addAttribute("pendingPayments", pendingPayments != null ? pendingPayments : BigDecimal.ZERO);
        model.addAttribute("totalIndemnities", totalIndemnities != null ? totalIndemnities : BigDecimal.ZERO);
        model.addAttribute("contractsByStatus", contratRepository.countContratsParStatut());

        return "dashboard";
    }
}
