package com.achat.controller;

import com.achat.repository.UtilisateurRepository;
import com.achat.service.BonCommandeService;
import com.achat.service.ReceptionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;

@Controller
@RequestMapping("/receptions")
public class ReceptionController {
    private final ReceptionService receptionService;
    private final BonCommandeService bcService;
    private final UtilisateurRepository userRepo;
    public ReceptionController(ReceptionService receptionService, BonCommandeService bcService, UtilisateurRepository userRepo) {
        this.receptionService = receptionService; this.bcService = bcService; this.userRepo = userRepo;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("receptions", receptionService.getAll());
        model.addAttribute("bcs", receptionService.getBonsCommandeRecevables());
        model.addAttribute("utilisateurs", userRepo.findAll());
        return "receptions/list";
    }

    @PostMapping("/creer")
    public String creer(@RequestParam Long bcId, @RequestParam Long magasinierId, @RequestParam String numeroBl) {
        var r = receptionService.creerReception(bcId, magasinierId, numeroBl);
        return r == null ? "redirect:/receptions" : "redirect:/receptions/" + r.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        var r = receptionService.getById(id);
        if (r == null) return "redirect:/receptions";
        model.addAttribute("r", r);
        model.addAttribute("lignes", receptionService.getLignes(id));
        model.addAttribute("lignesBc", bcService.getLignes(r.getBonCommande().getId()));
        return "receptions/detail";
    }

    @PostMapping("/{id}/lignes")
    public String ajouterLigne(@PathVariable Long id, @RequestParam Long ligneBcId,
                               @RequestParam BigDecimal qteRecue, @RequestParam BigDecimal qteAcceptee,
                               @RequestParam(defaultValue = "0") BigDecimal qteRefusee) {
        receptionService.ajouterLigne(id, ligneBcId, qteRecue, qteAcceptee, qteRefusee);
        return "redirect:/receptions/" + id;
    }

    @PostMapping("/{id}/valider")
    public String valider(@PathVariable Long id, RedirectAttributes ra) {
        String err = receptionService.validerReception(id);
        if (err != null) ra.addFlashAttribute("erreur", err);
        else ra.addFlashAttribute("succes", "Réception validée, stock mis à jour.");
        return "redirect:/receptions/" + id;
    }
}
