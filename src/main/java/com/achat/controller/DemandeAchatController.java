package com.achat.controller;

import com.achat.model.DemandeAchat;
import com.achat.model.LigneDemandeAchat;
import com.achat.repository.ArticleRepository;
import com.achat.repository.ServiceDeptRepository;
import com.achat.repository.UtilisateurRepository;
import com.achat.service.DemandeAchatService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequestMapping("/demandes")
public class DemandeAchatController {

    private final DemandeAchatService demandeAchatService;
    private final ArticleRepository articleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ServiceDeptRepository serviceDeptRepository;

    public DemandeAchatController(DemandeAchatService demandeAchatService,
                                  ArticleRepository articleRepository,
                                  UtilisateurRepository utilisateurRepository,
                                  ServiceDeptRepository serviceDeptRepository) {
        this.demandeAchatService = demandeAchatService;
        this.articleRepository = articleRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.serviceDeptRepository = serviceDeptRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("demandes", demandeAchatService.getAll());
        return "demandes/list";
    }

    @GetMapping("/nouveau")
    public String form(Model model) {
        model.addAttribute("utilisateurs", utilisateurRepository.findAll());
        model.addAttribute("services", serviceDeptRepository.findAll());
        return "demandes/form";
    }

    @PostMapping("/creer")
    public String creer(@RequestParam Long demandeurId, @RequestParam Long serviceId) {
        DemandeAchat da = demandeAchatService.creerBrouillon(demandeurId, serviceId);
        if (da == null || da.getId() == null) {
            return "redirect:/demandes/nouveau";
        }
        return "redirect:/demandes/" + da.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        DemandeAchat da = demandeAchatService.getById(id);
        if (da == null) {
            return "redirect:/demandes";
        }
        model.addAttribute("da", da);
        model.addAttribute("lignes", demandeAchatService.getLignes(id));
        model.addAttribute("articles", articleRepository.findAll());
        model.addAttribute("nouvelleLigne", new LigneDemandeAchat());
        return "demandes/detail";
    }

    @PostMapping("/{id}/lignes")
    public String ajouterLigne(@PathVariable Long id,
                               @RequestParam Long articleId,
                               @RequestParam BigDecimal quantite,
                               @RequestParam String dateSouhaitee,
                               @RequestParam String justification) {
        DemandeAchat da = demandeAchatService.getById(id);
        if (da == null || !"BROUILLON".equals(da.getStatut())) {
            return "redirect:/demandes";
        }
        LigneDemandeAchat ligne = new LigneDemandeAchat();
        ligne.setDemandeAchat(da);
        ligne.setArticle(articleRepository.findById(articleId).orElse(null));
        ligne.setQuantite(quantite);
        ligne.setDateSouhaitee(java.time.LocalDate.parse(dateSouhaitee));
        ligne.setJustification(justification);
        ligne.setCentreDeCout(da.getService() != null ? da.getService().getCentreDeCout() : "");
        demandeAchatService.ajouterLigne(ligne);
        return "redirect:/demandes/" + id;
    }

    @PostMapping("/{id}/soumettre")
    public String soumettre(@PathVariable Long id) {
        demandeAchatService.soumettre(id);
        return "redirect:/demandes/" + id;
    }

    @GetMapping("/{id}/lignes/{ligneId}/supprimer")
    public String supprimerLigne(@PathVariable Long id, @PathVariable Long ligneId) {
        DemandeAchat da = demandeAchatService.getById(id);
        if (da != null && "BROUILLON".equals(da.getStatut())) {
            demandeAchatService.supprimerLigne(ligneId);
        }
        return "redirect:/demandes/" + id;
    }
}
