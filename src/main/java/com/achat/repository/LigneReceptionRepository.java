package com.achat.repository;
import com.achat.model.LigneReception;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface LigneReceptionRepository extends JpaRepository<LigneReception, Long> {
    List<LigneReception> findByReceptionId(Long receptionId);
    List<LigneReception> findByLigneBonCommandeId(Long ligneBonCommandeId);
}
