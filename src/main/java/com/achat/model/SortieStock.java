package com.achat.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "sortie_stock")
public class SortieStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ligne_da_id", nullable = false)
    private LigneDemandeAchat ligneDemandeAchat;

    @ManyToOne
    @JoinColumn(name = "magasinier_id", nullable = false)
    private Utilisateur magasinier;

    @Column(nullable = false)
    private BigDecimal quantite;

    @Column(name = "date_sortie", nullable = false)
    private OffsetDateTime dateSortie = OffsetDateTime.now();

    @Column(name = "date_confirmation")
    private OffsetDateTime dateConfirmation;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LigneDemandeAchat getLigneDemandeAchat() { return ligneDemandeAchat; }
    public void setLigneDemandeAchat(LigneDemandeAchat ligneDemandeAchat) { this.ligneDemandeAchat = ligneDemandeAchat; }

    public Utilisateur getMagasinier() { return magasinier; }
    public void setMagasinier(Utilisateur magasinier) { this.magasinier = magasinier; }

    public BigDecimal getQuantite() { return quantite; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }

    public OffsetDateTime getDateSortie() { return dateSortie; }
    public void setDateSortie(OffsetDateTime dateSortie) { this.dateSortie = dateSortie; }

    public OffsetDateTime getDateConfirmation() { return dateConfirmation; }
    public void setDateConfirmation(OffsetDateTime dateConfirmation) { this.dateConfirmation = dateConfirmation; }
}
