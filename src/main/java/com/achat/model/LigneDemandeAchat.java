package com.achat.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "ligne_demande_achat")
public class LigneDemandeAchat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "da_id", nullable = false)
    private DemandeAchat demandeAchat;

    @ManyToOne
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @Column(nullable = false)
    private BigDecimal quantite;

    @Column(name = "date_souhaitee", nullable = false)
    private LocalDate dateSouhaitee;

    @Column(name = "centre_de_cout", nullable = false)
    private String centreDeCout;

    @Column(nullable = false)
    private String justification;

    @Column(name = "qte_servie_stock", nullable = false)
    private BigDecimal qteServieStock = BigDecimal.ZERO;

    @Column(nullable = false)
    private String statut = "EN_ATTENTE";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public DemandeAchat getDemandeAchat() { return demandeAchat; }
    public void setDemandeAchat(DemandeAchat demandeAchat) { this.demandeAchat = demandeAchat; }

    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }

    public BigDecimal getQuantite() { return quantite; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }

    public LocalDate getDateSouhaitee() { return dateSouhaitee; }
    public void setDateSouhaitee(LocalDate dateSouhaitee) { this.dateSouhaitee = dateSouhaitee; }

    public String getCentreDeCout() { return centreDeCout; }
    public void setCentreDeCout(String centreDeCout) { this.centreDeCout = centreDeCout; }

    public String getJustification() { return justification; }
    public void setJustification(String justification) { this.justification = justification; }

    public BigDecimal getQteServieStock() { return qteServieStock; }
    public void setQteServieStock(BigDecimal qteServieStock) { this.qteServieStock = qteServieStock; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
