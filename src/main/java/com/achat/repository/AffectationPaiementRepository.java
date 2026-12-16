package com.achat.repository;
import com.achat.model.AffectationPaiement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AffectationPaiementRepository extends JpaRepository<AffectationPaiement, AffectationPaiement.PK> {
    List<AffectationPaiement> findByFactureId(Long factureId);
}
