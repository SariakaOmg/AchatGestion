package com.achat.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "article")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String libelle;

    @Column(nullable = false)
    private String unite;

    @Column(name = "stock_disponible", nullable = false)
    private BigDecimal stockDisponible = BigDecimal.ZERO;

    @Column(name = "stock_quarantaine", nullable = false)
    private BigDecimal stockQuarantaine = BigDecimal.ZERO;

    @Column(name = "exonere_tva", nullable = false)
    private boolean exonereTva = false;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public String getUnite() { return unite; }
    public void setUnite(String unite) { this.unite = unite; }

    public BigDecimal getStockDisponible() { return stockDisponible; }
    public void setStockDisponible(BigDecimal stockDisponible) { this.stockDisponible = stockDisponible; }

    public BigDecimal getStockQuarantaine() { return stockQuarantaine; }
    public void setStockQuarantaine(BigDecimal stockQuarantaine) { this.stockQuarantaine = stockQuarantaine; }

    public boolean isExonereTva() { return exonereTva; }
    public void setExonereTva(boolean exonereTva) { this.exonereTva = exonereTva; }
}
