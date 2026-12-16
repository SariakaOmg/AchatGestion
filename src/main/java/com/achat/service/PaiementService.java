package com.achat.service;

import com.achat.model.*;
import com.achat.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PaiementService {
    private final PaiementRepository paiementRepo;
    private final AffectationPaiementRepository affRepo;
    private final FactureRepository factureRepo;

    public PaiementService(PaiementRepository paiementRepo, AffectationPaiementRepository affRepo, FactureRepository factureRepo) {
        this.paiementRepo = paiementRepo; this.affRepo = affRepo; this.factureRepo = factureRepo;
    }

    public List<Paiement> getAll() { return paiementRepo.findAll(); }
    public List<Facture> getFacturesAPayer() {
        return factureRepo.findAll().stream()
                .filter(f -> "A_PAYER".equals(f.getStatut()) || "PARTIELLEMENT_PAYEE".equals(f.getStatut()))
                .sorted((a,b) -> a.getDateEcheance().compareTo(b.getDateEcheance()))
                .toList();
    }

    public long getDejaPaye(Long factureId) {
        return affRepo.findByFactureId(factureId).stream().mapToLong(AffectationPaiement::getMontant).sum();
    }

    public String payer(Long factureId, Long montant, String mode, String reference) {
        Facture f = factureRepo.findById(factureId).orElse(null);
        if (f == null) return "Facture introuvable.";
        if (montant == null || montant <= 0) return "Montant invalide.";
        long reste = f.getTotalTtc() - getDejaPaye(factureId);
        if (montant > reste) return "Montant supérieur au reste à payer (" + reste + " Ar).";

        Paiement p = new Paiement();
        p.setDatePaiement(LocalDate.now());
        p.setMontant(montant);
        p.setMode(mode);
        p.setReference(reference);
        paiementRepo.save(p);

        AffectationPaiement a = new AffectationPaiement();
        a.setPaiementId(p.getId());
        a.setFactureId(f.getId());
        a.setMontant(montant);
        affRepo.save(a);

        long paye = getDejaPaye(factureId);
        if (paye >= f.getTotalTtc()) f.setStatut("SOLDEE");
        else f.setStatut("PARTIELLEMENT_PAYEE");
        factureRepo.save(f);
        return null;
    }
}
