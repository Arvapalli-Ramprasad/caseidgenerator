package org.example.payorder.service;

import org.example.payorder.entity.CaseDetails;
import org.example.payorder.repo.CaseJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CaseUpdateService {

    private final CaseJpaRepository caseRepository;

    public CaseUpdateService(CaseJpaRepository caseRepository) {
        this.caseRepository = caseRepository;
    }

    @Transactional
    public String updateCaseStatus(String caseId, String newStatus) {

        CaseDetails caseDetails =
                caseRepository.findByCaseIdForUpdate(caseId)
                        .orElseThrow(() ->
                                new RuntimeException("Case not found"));

        // TEMPORARY: Keep the lock for 15 seconds
        try {
            Thread.sleep(15000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }

        caseDetails.setCaseStatus(newStatus);

        return "Case updated successfully";
    }
}
