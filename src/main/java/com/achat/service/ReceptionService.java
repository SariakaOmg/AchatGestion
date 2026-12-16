package com.achat.service;

import com.achat.model.*;
import com.achat.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class ReceptionService {
    private final ReceptionRepository receptionRepo;
    private final LigneReceptionRepository ligneReceptionRepo;
    private final BonCommandeRepository bcRepo;
    private final LigneBonCommandeRepository ligneBcRepo;
    private final UtilisateurRepository userRepo;
    private final ArticleRepository articleRepo;
    private final MouvementStockRepository mouvementRepo;

    public ReceptionService(ReceptionRepository receptionRepo, LigneReceptionRepository ligneReceptionRepo,
                            BonCommandeRepository bcRepo, LigneBonCommandeRepository ligneBcRepo,
                            UtilisateurRepository userRepo, ArticleRepository articleRepo,
                            MouvementStockRepository mouvementRepo) {
        this.receptionRepo = receptionRepo; this.ligneReceptionRepo = ligneReceptionRepo; this.bcRepo = bcRepo;
        this.ligneBcRepo = ligneBcRepo; this.userRepo = userRepo; this.articleRepo = articleRepo; this.mouvementRepo = mouvementRepo;
    }

    public List<Reception> getAll() { return receptionRepo.findAll(); }
    public Reception getById(Long id) { return receptionRepo.findById(id).orElse(null); }
    public List<LigneReception> getLignes(Long receptionId) { return ligneReceptionRepo.findByReceptionId(receptionId); }
    public List<BonCommande> getBonsCommandeRecevables() {
        return bcRepo.findAll().stream().filter(b -> "APPROUVE".equals(b.getStatut()) || "PARTIELLEMENT_RECU".equals(b.getStatut())).toList();
    }

    public Reception creerReception(Long bcId, Long magasinierId, String numeroBl) {
        BonCommande bc = bcRepo.findById(bcId).orElse(null);
        Utilisateur mag = userRepo.findById(magasinierId).orElse(null);
        if (bc == null || mag == null) return null;
        Reception r = new Reception();
        r.setBonCommande(bc); r.setMagasinier(mag); r.setNumeroBl(numeroBl); r.setDateReception(LocalDate.now()); r.setStatut("BROUILLON");
        return receptionRepo.save(r);
    }

    public void ajouterLigne(Long receptionId, Long ligneBcId, BigDecimal qteRecue, BigDecimal qteAcceptee, BigDecimal qteRefusee) {
        Reception r = receptionRepo.findById(receptionId).orElse(null);
        LigneBonCommande lbc = ligneBcRepo.findById(ligneBcId).orElse(null);
        if (r == null || lbc == null) return;
        LigneReception lr = new LigneReception();
        lr.setReception(r); lr.setLigneBonCommande(lbc);
        lr.setQteRecue(qteRecue); lr.setQteAcceptee(qteAcceptee); lr.setQteRefusee(qteRefusee == null ? BigDecimal.ZERO : qteRefusee);
        ligneReceptionRepo.save(lr);
    }

    @Transactional
    public String validerReception(Long receptionId) {
        Reception r = receptionRepo.findById(receptionId).orElse(null);
        if (r == null) return "Réception introuvable.";
        if ("VALIDEE".equals(r.getStatut())) return "Déjà validée.";
        List<LigneReception> lignes = getLignes(receptionId);
        if (lignes.isEmpty()) return "Ajoutez au moins une ligne.";

        for (LigneReception lr : lignes) {
            if (lr.getQteRecue().compareTo(lr.getQteAcceptee().add(lr.getQteRefusee())) != 0) {
                return "Quantités incohérentes (reçue = acceptée + refusée).";
            }
            Article article = lr.getLigneBonCommande().getArticle();
            // mouvement entrée (protégé aussi par index unique en base)
            MouvementStock mvt = new MouvementStock();
            mvt.setArticle(article);
            mvt.setType("ENTREE");
            mvt.setQuantite(lr.getQteAcceptee());
            mvt.setDocumentType("LIGNE_RECEPTION");
            mvt.setDocumentId(lr.getId());
            mvt.setDateMouvement(OffsetDateTime.now());
            mouvementRepo.save(mvt);

            article.setStockDisponible(article.getStockDisponible().add(lr.getQteAcceptee()));
            articleRepo.save(article);
        }
        r.setStatut("VALIDEE");
        receptionRepo.save(r);

        BonCommande bc = r.getBonCommande();
        bc.setStatut("RECU");
        bcRepo.save(bc);
        return null;
    }
}
