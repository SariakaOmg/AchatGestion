package com.achat.service;

import com.achat.model.*;
import com.achat.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class StockService {

    private final LigneDemandeAchatRepository ligneRepository;
    private final DemandeAchatRepository demandeAchatRepository;
    private final ArticleRepository articleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final SortieStockRepository sortieStockRepository;
    private final MouvementStockRepository mouvementStockRepository;

    public StockService(LigneDemandeAchatRepository ligneRepository,
                        DemandeAchatRepository demandeAchatRepository,
                        ArticleRepository articleRepository,
                        UtilisateurRepository utilisateurRepository,
                        SortieStockRepository sortieStockRepository,
                        MouvementStockRepository mouvementStockRepository) {
        this.ligneRepository = ligneRepository;
        this.demandeAchatRepository = demandeAchatRepository;
        this.articleRepository = articleRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.sortieStockRepository = sortieStockRepository;
        this.mouvementStockRepository = mouvementStockRepository;
    }

    public List<DemandeAchat> getDemandesSoumises() {
        return demandeAchatRepository.findAll().stream()
                .filter(d -> "SOUMISE".equals(d.getStatut()) || "EN_CONSULTATION".equals(d.getStatut()))
                .toList();
    }

    public List<LigneDemandeAchat> getLignesAServir() {
        return ligneRepository.findAll().stream()
                .filter(l -> l.getDemandeAchat() != null)
                .filter(l -> "SOUMISE".equals(l.getDemandeAchat().getStatut()))
                .filter(l -> "EN_ATTENTE".equals(l.getStatut()) || "PARTIELLEMENT_SERVIE".equals(l.getStatut()) || "A_ACHETER".equals(l.getStatut()))
                .toList();
    }

    public List<SortieStock> getSorties() {
        return sortieStockRepository.findAll();
    }

    @Transactional
    public String servirDepuisStock(Long ligneId, BigDecimal quantite, Long magasinierId) {
        LigneDemandeAchat ligne = ligneRepository.findById(ligneId).orElse(null);
        if (ligne == null) return "Ligne introuvable.";
        if (quantite == null || quantite.compareTo(BigDecimal.ZERO) <= 0) return "Quantité invalide.";

        Article article = ligne.getArticle();
        if (article == null) return "Article introuvable.";

        BigDecimal reste = ligne.getQuantite().subtract(ligne.getQteServieStock());
        if (quantite.compareTo(reste) > 0) return "Quantité supérieure au reste à servir.";
        if (article.getStockDisponible().compareTo(quantite) < 0) return "Stock insuffisant.";

        Utilisateur magasinier = utilisateurRepository.findById(magasinierId).orElse(null);
        if (magasinier == null) return "Magasinier introuvable.";

        SortieStock sortie = new SortieStock();
        sortie.setLigneDemandeAchat(ligne);
        sortie.setMagasinier(magasinier);
        sortie.setQuantite(quantite);
        sortie.setDateSortie(OffsetDateTime.now());
        sortieStockRepository.save(sortie);

        MouvementStock mvt = new MouvementStock();
        mvt.setArticle(article);
        mvt.setType("SORTIE");
        mvt.setQuantite(quantite);
        mvt.setDocumentType("SORTIE_STOCK");
        mvt.setDocumentId(sortie.getId());
        mvt.setDateMouvement(OffsetDateTime.now());
        mouvementStockRepository.save(mvt);

        article.setStockDisponible(article.getStockDisponible().subtract(quantite));
        articleRepository.save(article);

        ligne.setQteServieStock(ligne.getQteServieStock().add(quantite));
        if (ligne.getQteServieStock().compareTo(ligne.getQuantite()) >= 0) {
            ligne.setStatut("SERVIE");
        } else {
            ligne.setStatut("PARTIELLEMENT_SERVIE");
        }
        ligneRepository.save(ligne);

        mettreAJourStatutDemande(ligne.getDemandeAchat().getId());
        return null;
    }

    @Transactional
    public void confirmerRemise(Long sortieId) {
        SortieStock sortie = sortieStockRepository.findById(sortieId).orElse(null);
        if (sortie == null) return;
        sortie.setDateConfirmation(OffsetDateTime.now());
        sortieStockRepository.save(sortie);
    }

    private void mettreAJourStatutDemande(Long demandeId) {
        DemandeAchat da = demandeAchatRepository.findById(demandeId).orElse(null);
        if (da == null) return;
        List<LigneDemandeAchat> lignes = ligneRepository.findByDemandeAchatId(demandeId);
        boolean toutesServies = !lignes.isEmpty() && lignes.stream().allMatch(l -> "SERVIE".equals(l.getStatut()));
        boolean aucuneServie = lignes.stream().allMatch(l -> "EN_ATTENTE".equals(l.getStatut()) || "A_ACHETER".equals(l.getStatut()));

        if (toutesServies) {
            da.setStatut("SERVIE");
        } else if (!aucuneServie && "SOUMISE".equals(da.getStatut())) {
            // reste SOUMISE mais certaines lignes partiellement servies; on garde SOUMISE pour simplicité
            da.setStatut("SOUMISE");
        }
        demandeAchatRepository.save(da);
    }
}
