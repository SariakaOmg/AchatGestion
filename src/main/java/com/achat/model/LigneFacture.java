package com.achat.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="ligne_facture")
public class LigneFacture {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne @JoinColumn(name="facture_id", nullable=false) private Facture facture;
    @ManyToOne @JoinColumn(name="ligne_bc_id", nullable=false) private LigneBonCommande ligneBonCommande;
    @Column(nullable=false) private BigDecimal quantite;
    @Column(name="prix_unitaire", nullable=false) private Long prixUnitaire;
    @Column(name="taux_tva", nullable=false) private BigDecimal tauxTva;
    @Column(name="montant_tva", nullable=false) private Long montantTva;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Facture getFacture(){return facture;} public void setFacture(Facture facture){this.facture=facture;}
    public LigneBonCommande getLigneBonCommande(){return ligneBonCommande;} public void setLigneBonCommande(LigneBonCommande l){this.ligneBonCommande=l;}
    public BigDecimal getQuantite(){return quantite;} public void setQuantite(BigDecimal q){this.quantite=q;}
    public Long getPrixUnitaire(){return prixUnitaire;} public void setPrixUnitaire(Long p){this.prixUnitaire=p;}
    public BigDecimal getTauxTva(){return tauxTva;} public void setTauxTva(BigDecimal t){this.tauxTva=t;}
    public Long getMontantTva(){return montantTva;} public void setMontantTva(Long m){this.montantTva=m;}
}
