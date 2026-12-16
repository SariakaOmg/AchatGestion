package com.achat.service;

import com.achat.model.*;
import com.achat.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class FactureService {
    private final FactureRepository factureRepo;
    private final LigneFactureRepository ligneFactureRepo;
    private final FournisseurRepository fournisseurRepo;
    private final UtilisateurRepository userRepo;
    private final LigneBonCommandeRepository ligneBcRepo;
    private final LigneReceptionRepository ligneReceptionRepo;

    public FactureService(FactureRepository factureRepo, LigneFactureRepository ligneFactureRepo,
                          FournisseurRepository fournisseurRepo, UtilisateurRepository userRepo,
                          LigneBonCommandeRepository ligneBcRepo, LigneReceptionRepository ligneReceptionRepo) {
        this.factureRepo = factureRepo; this.ligneFactureRepo = ligneFactureRepo; this.fournisseurRepo = fournisseurRepo;
        this.userRepo = userRepo; this.ligneBcRepo = ligneBcRepo; this.ligneReceptionRepo = ligneReceptionRepo;
    }

    public List<Facture> getAll() { return factureRepo.findAll(); }
    public Facture getById(Long id) { return factureRepo.findById(id).orElse(null); }
    public List<LigneFacture> getLignes(Long factureId) { return ligneFactureRepo.findByFactureId(factureId); }
    public List<LigneBonCommande> getToutesLignesBc() { return ligneBcRepo.findAll(); }

    public Facture creerFacture(Long fournisseurId, Long saisieParId, String numero, LocalDate dateFacture, LocalDate echeance) {
        Facture f = new Facture();
        f.setFournisseur(fournisseurRepo.findById(fournisseurId).orElse(null));
        f.setSaisiePar(userRepo.findById(saisieParId).orElse(null));
        f.setNumeroFournisseur(numero); f.setDateFacture(dateFacture); f.setDateEcheance(echeance);
        f.setStatut("SAISIE"); f.setTotalHt(0L); f.setTotalTva(0L); f.setTotalTtc(0L);
        return factureRepo.save(f);
    }

    public String ajouterLigne(Long factureId, Long ligneBcId, BigDecimal quantite, Long prixUnitaire, BigDecimal tauxTva) {
        Facture f = factureRepo.findById(factureId).orElse(null);
        LigneBonCommande lbc = ligneBcRepo.findById(ligneBcId).orElse(null);
        if (f == null || lbc == null) return "Données introuvables.";

        // controle simple : ne pas facturer plus que accepté cumulé
        BigDecimal accepte = ligneReceptionRepo.findByLigneBonCommandeId(ligneBcId).stream()
                .map(LigneReception::getQteAcceptee).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal dejaFacture = ligneFactureRepo.findByLigneBonCommandeId(ligneBcId).stream()
                .map(LigneFacture::getQuantite).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (accepte.compareTo(BigDecimal.ZERO) > 0 && dejaFacture.add(quantite).compareTo(accepte) > 0) {
            return "Quantité facturée supérieure à la quantité acceptée (" + accepte + ").";
        }

        long ht = Math.round(prixUnitaire * quantite.doubleValue());
        long tva = Math.round(ht * (tauxTva.doubleValue() / 100.0));
        LigneFacture lf = new LigneFacture();
        lf.setFacture(f); lf.setLigneBonCommande(lbc); lf.setQuantite(quantite);
        lf.setPrixUnitaire(prixUnitaire); lf.setTauxTva(tauxTva); lf.setMontantTva(tva);
        ligneFactureRepo.save(lf);
        recalculerTotaux(f.getId());
        return null;
    }

    public void marquerAPayer(Long factureId) {
        Facture f = factureRepo.findById(factureId).orElse(null);
        if (f == null) return;
        f.setStatut("A_PAYER");
        factureRepo.save(f);
    }

    private void recalculerTotaux(Long factureId) {
        Facture f = factureRepo.findById(factureId).orElse(null);
        if (f == null) return;
        long ht = 0; long tva = 0;
        for (LigneFacture lf : ligneFactureRepo.findByFactureId(factureId)) {
            ht += Math.round(lf.getPrixUnitaire() * lf.getQuantite().doubleValue());
            tva += lf.getMontantTva();
        }
        f.setTotalHt(ht); f.setTotalTva(tva); f.setTotalTtc(ht + tva);
        factureRepo.save(f);
    }
}
