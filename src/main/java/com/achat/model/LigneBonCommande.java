package com.achat.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ligne_bon_commande")
public class LigneBonCommande {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne @JoinColumn(name = "bc_id", nullable = false) private BonCommande bonCommande;
    @ManyToOne @JoinColumn(name = "ligne_da_id", nullable = false) private LigneDemandeAchat ligneDemandeAchat;
    @ManyToOne @JoinColumn(name = "article_id", nullable = false) private Article article;
    @Column(nullable = false) private BigDecimal quantite;
    @Column(name = "prix_unitaire", nullable = false) private Long prixUnitaire;
    @Column(name = "taux_tva", nullable = false) private BigDecimal tauxTva;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BonCommande getBonCommande() { return bonCommande; }
    public void setBonCommande(BonCommande bonCommande) { this.bonCommande = bonCommande; }
    public LigneDemandeAchat getLigneDemandeAchat() { return ligneDemandeAchat; }
    public void setLigneDemandeAchat(LigneDemandeAchat ligneDemandeAchat) { this.ligneDemandeAchat = ligneDemandeAchat; }
    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }
    public BigDecimal getQuantite() { return quantite; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }
    public Long getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(Long prixUnitaire) { this.prixUnitaire = prixUnitaire; }
    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal tauxTva) { this.tauxTva = tauxTva; }
}
