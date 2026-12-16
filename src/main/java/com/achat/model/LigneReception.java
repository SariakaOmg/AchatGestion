package com.achat.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="ligne_reception")
public class LigneReception {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne @JoinColumn(name="reception_id", nullable=false) private Reception reception;
    @ManyToOne @JoinColumn(name="ligne_bc_id", nullable=false) private LigneBonCommande ligneBonCommande;
    @Column(name="qte_recue", nullable=false) private BigDecimal qteRecue;
    @Column(name="qte_acceptee", nullable=false) private BigDecimal qteAcceptee;
    @Column(name="qte_refusee", nullable=false) private BigDecimal qteRefusee = BigDecimal.ZERO;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Reception getReception(){return reception;} public void setReception(Reception reception){this.reception=reception;}
    public LigneBonCommande getLigneBonCommande(){return ligneBonCommande;} public void setLigneBonCommande(LigneBonCommande ligneBonCommande){this.ligneBonCommande=ligneBonCommande;}
    public BigDecimal getQteRecue(){return qteRecue;} public void setQteRecue(BigDecimal qteRecue){this.qteRecue=qteRecue;}
    public BigDecimal getQteAcceptee(){return qteAcceptee;} public void setQteAcceptee(BigDecimal qteAcceptee){this.qteAcceptee=qteAcceptee;}
    public BigDecimal getQteRefusee(){return qteRefusee;} public void setQteRefusee(BigDecimal qteRefusee){this.qteRefusee=qteRefusee;}
}
