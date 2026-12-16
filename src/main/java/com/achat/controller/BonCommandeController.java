package com.achat.controller;

import com.achat.repository.UtilisateurRepository;
import com.achat.service.BonCommandeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/bons-commande")
public class BonCommandeController {
    private final BonCommandeService bcService;
    private final UtilisateurRepository userRepo;

    public BonCommandeController(BonCommandeService bcService, UtilisateurRepository userRepo) {
        this.bcService = bcService; this.userRepo = userRepo;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("bcs", bcService.getAll());
        model.addAttribute("demandesApprouvees", bcService.getDemandesApprouvees());
        model.addAttribute("utilisateurs", userRepo.findAll());
        return "bons-commande/list";
    }

    @PostMapping("/generer")
    public String generer(@RequestParam Long demandeId, @RequestParam Long creeParId, RedirectAttributes ra) {
        String err = bcService.genererDepuisDemande(demandeId, creeParId);
        if (err != null) ra.addFlashAttribute("erreur", err);
        else ra.addFlashAttribute("succes", "Bon(s) de commande généré(s).");
        return "redirect:/bons-commande";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        var bc = bcService.getById(id);
        if (bc == null) return "redirect:/bons-commande";
        model.addAttribute("bc", bc);
        model.addAttribute("lignes", bcService.getLignes(id));
        return "bons-commande/detail";
    }
}
