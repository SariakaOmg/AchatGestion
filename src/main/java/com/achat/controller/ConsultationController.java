package com.achat.controller;

import com.achat.model.OffreFournisseur;
import com.achat.repository.FournisseurRepository;
import com.achat.repository.UtilisateurRepository;
import com.achat.service.ConsultationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;
    private final FournisseurRepository fournisseurRepository;
    private final UtilisateurRepository utilisateurRepository;

    public ConsultationController(ConsultationService consultationService,
                                  FournisseurRepository fournisseurRepository,
                                  UtilisateurRepository utilisateurRepository) {
        this.consultationService = consultationService;
        this.fournisseurRepository = fournisseurRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("consultations", consultationService.getAll());
        model.addAttribute("lignes", consultationService.getLignesAAcheter());
        model.addAttribute("utilisateurs", utilisateurRepository.findAll());
        return "consultations/list";
    }

    @PostMapping("/creer")
    public String creer(@RequestParam Long ligneId, @RequestParam Long acheteurId) {
        consultationService.creerConsultation(ligneId, acheteurId);
        return "redirect:/consultations";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        var c = consultationService.getById(id);
        if (c == null) return "redirect:/consultations";
        model.addAttribute("c", c);
        model.addAttribute("offres", consultationService.getOffres(id));
        model.addAttribute("proposition", consultationService.proposerMoinsDisant(id));
        model.addAttribute("fournisseurs", fournisseurRepository.findAll());
        model.addAttribute("utilisateurs", utilisateurRepository.findAll());
        return "consultations/detail";
    }

    @PostMapping("/{id}/offres")
    public String ajouterOffre(@PathVariable Long id,
                               @RequestParam Long fournisseurId,
                               @RequestParam BigDecimal quantite,
                               @RequestParam Long prixUnitaire,
                               @RequestParam BigDecimal tauxTva,
                               @RequestParam Integer delaiLivraisonJ,
                               @RequestParam Integer delaiPaiementJ,
                               @RequestParam(required = false) String conditions) {
        OffreFournisseur o = new OffreFournisseur();
        o.setQuantite(quantite);
        o.setPrixUnitaire(prixUnitaire);
        o.setTauxTva(tauxTva);
        o.setDelaiLivraisonJ(delaiLivraisonJ);
        o.setDelaiPaiementJ(delaiPaiementJ);
        o.setConditions(conditions);
        consultationService.ajouterOffre(id, fournisseurId, o);
        return "redirect:/consultations/" + id;
    }

    @PostMapping("/{id}/derogation")
    public String derogation(@PathVariable Long id, @RequestParam String motif) {
        consultationService.enregistrerDerogation(id, motif);
        return "redirect:/consultations/" + id;
    }

    @PostMapping("/{id}/choisir")
    public String choisir(@PathVariable Long id,
                          @RequestParam Long offreId,
                          @RequestParam Long choisiParId,
                          @RequestParam(required = false) String justification,
                          RedirectAttributes ra) {
        String err = consultationService.choisirOffre(id, offreId, choisiParId, justification);
        if (err != null) ra.addFlashAttribute("erreur", err);
        else ra.addFlashAttribute("succes", "Fournisseur retenu.");
        return "redirect:/consultations/" + id;
    }
}
