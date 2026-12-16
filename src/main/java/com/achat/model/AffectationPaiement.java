package com.achat.model;
import jakarta.persistence.*;
import java.io.Serializable;
@Entity @Table(name="affectation_paiement")
@IdClass(AffectationPaiement.PK.class)
public class AffectationPaiement {
    @Id @Column(name="paiement_id") private Long paiementId;
    @Id @Column(name="facture_id") private Long factureId;
    @Column(nullable=false) private Long montant;
    public Long getPaiementId(){return paiementId;} public void setPaiementId(Long v){this.paiementId=v;}
    public Long getFactureId(){return factureId;} public void setFactureId(Long v){this.factureId=v;}
    public Long getMontant(){return montant;} public void setMontant(Long v){this.montant=v;}
    public static class PK implements Serializable { public Long paiementId; public Long factureId; }
}
