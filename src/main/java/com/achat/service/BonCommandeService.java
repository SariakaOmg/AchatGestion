package com.achat.service;

import com.achat.model.*;
import com.achat.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class BonCommandeService {
    private final BonCommandeRepository bcRepo;
    private final LigneBonCommandeRepository ligneBcRepo;
    private final DemandeAchatRepository daRepo;
    private final LigneDemandeAchatRepository ligneDaRepo;
    private final ConsultationRepository consultationRepo;
    private final OffreFournisseurRepository offreRepo;
    private final UtilisateurRepository userRepo;

    public BonCommandeService(BonCommandeRepository bcRepo, LigneBonCommandeRepository ligneBcRepo,
                              DemandeAchatRepository daRepo, LigneDemandeAchatRepository ligneDaRepo,
                              ConsultationRepository consultationRepo, OffreFournisseurRepository offreRepo,
                              UtilisateurRepository userRepo) {
        this.bcRepo = bcRepo; this.ligneBcRepo = ligneBcRepo; this.daRepo = daRepo; this.ligneDaRepo = ligneDaRepo;
        this.consultationRepo = consultationRepo; this.offreRepo = offreRepo; this.userRepo = userRepo;
    }

    public List<BonCommande> getAll() { return bcRepo.findAll(); }
    public BonCommande getById(Long id) { return bcRepo.findById(id).orElse(null); }
    public List<LigneBonCommande> getLignes(Long bcId) { return ligneBcRepo.findByBonCommandeId(bcId); }
    public List<DemandeAchat> getDemandesApprouvees() {
        return daRepo.findAll().stream().filter(d -> "APPROUVEE".equals(d.getStatut())).toList();
    }

    public String genererDepuisDemande(Long demandeId, Long creeParId) {
        DemandeAchat da = daRepo.findById(demandeId).orElse(null);
        Utilisateur creePar = userRepo.findById(creeParId).orElse(null);
        if (da == null || creePar == null) return "Données introuvables.";
        if (!"APPROUVEE".equals(da.getStatut())) return "La demande doit être approuvée.";

        // pour simplicité: un BC par fournisseur retenu trouvé dans consultations clôturées
        List<Consultation> consultations = consultationRepo.findAll().stream()
                .filter(c -> c.getLigneDemandeAchat() != null && c.getLigneDemandeAchat().getDemandeAchat() != null)
                .filter(c -> da.getId().equals(c.getLigneDemandeAchat().getDemandeAchat().getId()))
                .filter(c -> "CLOTUREE".equals(c.getStatut()) && c.getFournisseurRetenu() != null)
                .toList();
        if (consultations.isEmpty()) return "Aucune consultation clôturée pour cette demande.";

        // groupe simple: créer un BC par consultation (simple niveau L2)
        int count = 0;
        for (Consultation c : consultations) {
            OffreFournisseur offre = offreRepo.findByConsultationId(c.getId()).stream()
                    .filter(o -> o.getFournisseur().getId().equals(c.getFournisseurRetenu().getId()))
                    .findFirst().orElse(null);
            if (offre == null) continue;
            BonCommande bc = new BonCommande();
            bc.setNumero("BC-" + LocalDate.now().getYear() + "-" + String.format("%04d", bcRepo.count() + 1 + count));
            bc.setVersion(1);
            bc.setFournisseur(c.getFournisseurRetenu());
            bc.setCreePar(creePar);
            bc.setStatut("APPROUVE"); // simplifié: approuvé directement pour avancer le flux
            bc.setDateCreation(OffsetDateTime.now());
            bc.setDateLivraisonPrevue(LocalDate.now().plusDays(offre.getDelaiLivraisonJ() != null ? offre.getDelaiLivraisonJ() : 7));
            bc.setEcheancePaiement(LocalDate.now().plusDays(offre.getDelaiPaiementJ() != null ? offre.getDelaiPaiementJ() : 30));
            bc.setConditionsPaiement(offre.getConditions());
            bcRepo.save(bc);

            LigneDemandeAchat lda = c.getLigneDemandeAchat();
            LigneBonCommande lbc = new LigneBonCommande();
            lbc.setBonCommande(bc);
            lbc.setLigneDemandeAchat(lda);
            lbc.setArticle(lda.getArticle());
            lbc.setQuantite(lda.getQuantite().subtract(lda.getQteServieStock()));
            lbc.setPrixUnitaire(offre.getPrixUnitaire());
            lbc.setTauxTva(offre.getTauxTva());
            ligneBcRepo.save(lbc);

            lda.setStatut("COMMANDEE");
            ligneDaRepo.save(lda);
            count++;
        }
        if (count == 0) return "Aucune offre retenue trouvée.";
        da.setStatut("COMMANDEE");
        daRepo.save(da);
        return null;
    }
}
