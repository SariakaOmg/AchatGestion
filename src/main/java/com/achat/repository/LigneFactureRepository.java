package com.achat.repository;
import com.achat.model.LigneFacture;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface LigneFactureRepository extends JpaRepository<LigneFacture, Long> {
    List<LigneFacture> findByFactureId(Long factureId);
    List<LigneFacture> findByLigneBonCommandeId(Long ligneBonCommandeId);
}
