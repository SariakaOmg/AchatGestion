package com.achat.controller;

import com.achat.repository.UtilisateurRepository;
import com.achat.service.StockService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/stock")
public class StockController {

    private final StockService stockService;
    private final UtilisateurRepository utilisateurRepository;

    public StockController(StockService stockService, UtilisateurRepository utilisateurRepository) {
        this.stockService = stockService;
        this.utilisateurRepository = utilisateurRepository;
    }

    @GetMapping
    public String page(Model model) {
        model.addAttribute("lignes", stockService.getLignesAServir());
        model.addAttribute("sorties", stockService.getSorties());
        model.addAttribute("utilisateurs", utilisateurRepository.findAll());
        return "stock/index";
    }

    @PostMapping("/servir")
    public String servir(@RequestParam Long ligneId,
                         @RequestParam BigDecimal quantite,
                         @RequestParam Long magasinierId,
                         RedirectAttributes redirectAttributes) {
        String erreur = stockService.servirDepuisStock(ligneId, quantite, magasinierId);
        if (erreur != null) {
            redirectAttributes.addFlashAttribute("erreur", erreur);
        } else {
            redirectAttributes.addFlashAttribute("succes", "Sortie de stock enregistrée.");
        }
        return "redirect:/stock";
    }

    @PostMapping("/sorties/{id}/confirmer")
    public String confirmer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        stockService.confirmerRemise(id);
        redirectAttributes.addFlashAttribute("succes", "Remise confirmée par le demandeur.");
        return "redirect:/stock";
    }
}
