package com.achat.controller;

import com.achat.model.Fournisseur;
import com.achat.service.FournisseurService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/fournisseurs")
public class FournisseurController {

    private final FournisseurService fournisseurService;

    public FournisseurController(FournisseurService fournisseurService) {
        this.fournisseurService = fournisseurService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("fournisseurs", fournisseurService.getAll());
        return "fournisseurs/list";
    }

    @GetMapping("/nouveau")
    public String form(Model model) {
        model.addAttribute("fournisseur", new Fournisseur());
        return "fournisseurs/form";
    }

    @PostMapping("/enregistrer")
    public String save(@ModelAttribute Fournisseur fournisseur) {
        fournisseurService.save(fournisseur);
        return "redirect:/fournisseurs";
    }

    @GetMapping("/modifier/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Fournisseur fournisseur = fournisseurService.getById(id);
        if (fournisseur == null) {
            return "redirect:/fournisseurs";
        }
        model.addAttribute("fournisseur", fournisseur);
        return "fournisseurs/form";
    }

    @GetMapping("/supprimer/{id}")
    public String delete(@PathVariable Long id) {
        fournisseurService.delete(id);
        return "redirect:/fournisseurs";
    }
}
