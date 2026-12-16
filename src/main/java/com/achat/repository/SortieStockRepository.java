package com.achat.repository;

import com.achat.model.SortieStock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SortieStockRepository extends JpaRepository<SortieStock, Long> {
}
