package com.achat.controller;

import com.achat.repository.UtilisateurRepository;
import com.achat.service.ApprobationService;
import com.achat.service.DemandeAchatService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/approbations")
public class ApprobationController {

    private final ApprobationService approbationService;
    private final DemandeAchatService demandeAchatService;
    private final UtilisateurRepository utilisateurRepository;

    public ApprobationController(ApprobationService approbationService,
                                 DemandeAchatService demandeAchatService,
                                 UtilisateurRepository utilisateurRepository) {
        this.approbationService = approbationService;
        this.demandeAchatService = demandeAchatService;
        this.utilisateurRepository = utilisateurRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("demandes", approbationService.getDemandesAAppouver());
        model.addAttribute("approbationService", approbationService);
        return "approbations/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        var da = demandeAchatService.getById(id);
        if (da == null) return "redirect:/approbations";
        model.addAttribute("da", da);
        model.addAttribute("lignes", demandeAchatService.getLignes(id));
        model.addAttribute("historique", approbationService.getHistorique(id));
        model.addAttribute("roleRequis", approbationService.getRoleRequis(da.getMontantTotal() == null ? 0 : da.getMontantTotal()));
        model.addAttribute("utilisateurs", utilisateurRepository.findAll());
        return "approbations/detail";
    }

    @PostMapping("/{id}/approuver")
    public String approuver(@PathVariable Long id, @RequestParam Long approbateurId,
                            @RequestParam(required = false) String commentaire, RedirectAttributes ra) {
        String err = approbationService.approuver(id, approbateurId, commentaire);
        if (err != null) ra.addFlashAttribute("erreur", err);
        else ra.addFlashAttribute("succes", "Demande approuvée.");
        return "redirect:/approbations/" + id;
    }

    @PostMapping("/{id}/rejeter")
    public String rejeter(@PathVariable Long id, @RequestParam Long approbateurId,
                          @RequestParam(required = false) String commentaire, RedirectAttributes ra) {
        String err = approbationService.rejeter(id, approbateurId, commentaire);
        if (err != null) ra.addFlashAttribute("erreur", err);
        else ra.addFlashAttribute("succes", "Demande rejetée.");
        return "redirect:/approbations/" + id;
    }
}
