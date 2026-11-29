package fr.grouped.projet_assurance.controller.admin;

import fr.grouped.projet_assurance.model.TypeAssurance;
import fr.grouped.projet_assurance.repository.TypeAssuranceRepository;
import fr.grouped.projet_assurance.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/admin/types")
public class TypeAssuranceController {

    private final TypeAssuranceRepository typeRepository;

    public TypeAssuranceController(TypeAssuranceRepository typeRepository) {
        this.typeRepository = typeRepository;
    }

    @GetMapping
    public String afficher(@RequestParam(defaultValue = "list") String action,
                           @RequestParam(required = false) Integer id,
                           HttpServletRequest request,
                           Model model) {
        WebUtil.consommerFlash(request);
        switch (action) {
            case "form" -> {
                if (id != null) {
                    model.addAttribute("type", typeRepository.findById(id).orElse(null));
                }
                return "views/admin/types/form";
            }
            case "delete" -> {
                if (id != null) {
                    try {
                        typeRepository.deleteById(id);
                        WebUtil.flash(request, "succes", "Type d'assurance supprimé.");
                    } catch (RuntimeException e) {
                        WebUtil.flash(request, "erreur", "Impossible de supprimer ce type d'assurance car il est utilisé par des contrats.");
                    }
                }
                return "redirect:/admin/types?action=list";
            }
            default -> {
                List<TypeAssurance> types = typeRepository.findAll();
                model.addAttribute("types", types);
                return "views/admin/types/liste";
            }
        }
    }

    @PostMapping
    public String enregistrer(@RequestParam(required = false) String action,
                              @RequestParam(required = false) String id,
                              @RequestParam(required = false) String nom,
                              @RequestParam(required = false) String description,
                              @RequestParam(required = false) String prixBase,
                              HttpServletRequest request) {
        if ("save".equals(action)) {
            TypeAssurance type = new TypeAssurance();
            if (id != null && !id.isEmpty()) {
                type = typeRepository.findById(Integer.parseInt(id)).orElse(new TypeAssurance());
            }
            type.setNom(nom);
            type.setDescription(description);
            type.setPrixBase(new BigDecimal(prixBase));
            typeRepository.save(type);
            WebUtil.flash(request, "succes", "Type d'assurance enregistré.");
        }
        return "redirect:/admin/types?action=list";
    }
}
