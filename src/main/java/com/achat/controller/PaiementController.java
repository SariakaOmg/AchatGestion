package com.achat.controller;

import com.achat.service.PaiementService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/paiements")
public class PaiementController {
    private final PaiementService paiementService;
    public PaiementController(PaiementService paiementService) { this.paiementService = paiementService; }

    @GetMapping
    public String page(Model model) {
        model.addAttribute("factures", paiementService.getFacturesAPayer());
        model.addAttribute("paiements", paiementService.getAll());
        model.addAttribute("paiementService", paiementService);
        return "paiements/list";
    }

    @PostMapping("/payer")
    public String payer(@RequestParam Long factureId, @RequestParam Long montant,
                        @RequestParam String mode, @RequestParam(required = false) String reference,
                        RedirectAttributes ra) {
        String err = paiementService.payer(factureId, montant, mode, reference);
        if (err != null) ra.addFlashAttribute("erreur", err);
        else ra.addFlashAttribute("succes", "Paiement enregistré.");
        return "redirect:/paiements";
    }
}
