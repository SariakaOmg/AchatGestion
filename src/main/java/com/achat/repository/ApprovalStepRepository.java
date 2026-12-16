package com.achat.repository;

import com.achat.model.ApprovalStep;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApprovalStepRepository extends JpaRepository<ApprovalStep, Long> {
    List<ApprovalStep> findByDocumentTypeAndDocumentIdOrderByIdDesc(String documentType, Long documentId);
}
