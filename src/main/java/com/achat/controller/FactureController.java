package com.achat.controller;

import com.achat.repository.FournisseurRepository;
import com.achat.repository.UtilisateurRepository;
import com.achat.service.FactureService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
@RequestMapping("/factures")
public class FactureController {
    private final FactureService factureService;
    private final FournisseurRepository fournisseurRepo;
    private final UtilisateurRepository userRepo;
    public FactureController(FactureService factureService, FournisseurRepository fournisseurRepo, UtilisateurRepository userRepo) {
        this.factureService = factureService; this.fournisseurRepo = fournisseurRepo; this.userRepo = userRepo;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("factures", factureService.getAll());
        model.addAttribute("fournisseurs", fournisseurRepo.findAll());
        model.addAttribute("utilisateurs", userRepo.findAll());
        return "factures/list";
    }

    @PostMapping("/creer")
    public String creer(@RequestParam Long fournisseurId, @RequestParam Long saisieParId,
                        @RequestParam String numeroFournisseur, @RequestParam String dateFacture,
                        @RequestParam String dateEcheance) {
        var f = factureService.creerFacture(fournisseurId, saisieParId, numeroFournisseur, LocalDate.parse(dateFacture), LocalDate.parse(dateEcheance));
        return "redirect:/factures/" + f.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        var f = factureService.getById(id);
        if (f == null) return "redirect:/factures";
        model.addAttribute("f", f);
        model.addAttribute("lignes", factureService.getLignes(id));
        model.addAttribute("lignesBc", factureService.getToutesLignesBc());
        return "factures/detail";
    }

    @PostMapping("/{id}/lignes")
    public String ajouterLigne(@PathVariable Long id, @RequestParam Long ligneBcId,
                               @RequestParam BigDecimal quantite, @RequestParam Long prixUnitaire,
                               @RequestParam BigDecimal tauxTva, RedirectAttributes ra) {
        String err = factureService.ajouterLigne(id, ligneBcId, quantite, prixUnitaire, tauxTva);
        if (err != null) ra.addFlashAttribute("erreur", err);
        return "redirect:/factures/" + id;
    }

    @PostMapping("/{id}/apayer")
    public String apayer(@PathVariable Long id) {
        factureService.marquerAPayer(id);
        return "redirect:/factures/" + id;
    }
}
