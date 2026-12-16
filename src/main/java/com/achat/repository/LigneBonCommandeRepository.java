package com.achat.repository;
import com.achat.model.LigneBonCommande;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface LigneBonCommandeRepository extends JpaRepository<LigneBonCommande, Long> {
    List<LigneBonCommande> findByBonCommandeId(Long bonCommandeId);
}
