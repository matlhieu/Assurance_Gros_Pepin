package fr.grouped.projet_assurance.controller.admin;

import fr.grouped.projet_assurance.model.Garantie;
import fr.grouped.projet_assurance.repository.GarantieRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/admin/garanties")
public class GarantieController {

    private final GarantieRepository garantieRepository;

    public GarantieController(GarantieRepository garantieRepository) {
        this.garantieRepository = garantieRepository;
    }

    @GetMapping
    public String afficher(@RequestParam(defaultValue = "list") String action,
                           @RequestParam(required = false) Integer id,
                           Model model) {
        switch (action) {
            case "form" -> {
                if (id != null) {
                    model.addAttribute("garantie", garantieRepository.findById(id).orElse(null));
                }
                return "views/admin/garanties/form";
            }
            case "delete" -> {
                if (id != null) {
                    garantieRepository.deleteById(id);
                }
                return "redirect:/admin/garanties?action=list";
            }
            default -> {
                List<Garantie> garanties = garantieRepository.findAll();
                model.addAttribute("garanties", garanties);
                return "views/admin/garanties/liste";
            }
        }
    }

    @PostMapping
    public String enregistrer(@RequestParam(required = false) String action,
                              @RequestParam(required = false) String id,
                              @RequestParam(required = false) String nom,
                              @RequestParam(required = false) String description) {
        if ("save".equals(action)) {
            Garantie garantie = new Garantie();
            if (id != null && !id.isEmpty()) {
                garantie.setIdGarantie(Integer.parseInt(id));
            }
            garantie.setNom(nom);
            garantie.setDescription(description);
            garantieRepository.save(garantie);
        }
        return "redirect:/admin/garanties?action=list";
    }
}
