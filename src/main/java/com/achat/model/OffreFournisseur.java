package com.achat.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "offre_fournisseur")
public class OffreFournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "consultation_id", nullable = false)
    private Consultation consultation;

    @ManyToOne
    @JoinColumn(name = "fournisseur_id", nullable = false)
    private Fournisseur fournisseur;

    @Column(nullable = false)
    private BigDecimal quantite;

    @Column(name = "prix_unitaire", nullable = false)
    private Long prixUnitaire;

    @Column(name = "taux_tva", nullable = false)
    private BigDecimal tauxTva = new BigDecimal("20");

    @Column(name = "delai_livraison_j", nullable = false)
    private Integer delaiLivraisonJ;

    @Column(name = "delai_paiement_j", nullable = false)
    private Integer delaiPaiementJ;

    private String conditions;

    @Column(name = "fichier_proforma")
    private String fichierProforma;

    @Column(name = "fichier_devis")
    private String fichierDevis;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Consultation getConsultation() { return consultation; }
    public void setConsultation(Consultation consultation) { this.consultation = consultation; }
    public Fournisseur getFournisseur() { return fournisseur; }
    public void setFournisseur(Fournisseur fournisseur) { this.fournisseur = fournisseur; }
    public BigDecimal getQuantite() { return quantite; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }
    public Long getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(Long prixUnitaire) { this.prixUnitaire = prixUnitaire; }
    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal tauxTva) { this.tauxTva = tauxTva; }
    public Integer getDelaiLivraisonJ() { return delaiLivraisonJ; }
    public void setDelaiLivraisonJ(Integer delaiLivraisonJ) { this.delaiLivraisonJ = delaiLivraisonJ; }
    public Integer getDelaiPaiementJ() { return delaiPaiementJ; }
    public void setDelaiPaiementJ(Integer delaiPaiementJ) { this.delaiPaiementJ = delaiPaiementJ; }
    public String getConditions() { return conditions; }
    public void setConditions(String conditions) { this.conditions = conditions; }
    public String getFichierProforma() { return fichierProforma; }
    public void setFichierProforma(String fichierProforma) { this.fichierProforma = fichierProforma; }
    public String getFichierDevis() { return fichierDevis; }
    public void setFichierDevis(String fichierDevis) { this.fichierDevis = fichierDevis; }

    public long getMontantTotalTtc() {
        long ht = Math.round(prixUnitaire * quantite.doubleValue());
        long tva = Math.round(ht * (tauxTva.doubleValue() / 100.0));
        return ht + tva;
    }
}
