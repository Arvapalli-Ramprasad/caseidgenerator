package org.example.payorder.service;

import jakarta.transaction.Transactional;
import org.example.payorder.repo.CaseRepository;
import org.springframework.stereotype.Service;

@Service
public class CaseService {

    private final CaseRepository caseRepository;

    public CaseService(CaseRepository caseRepository) {
        this.caseRepository = caseRepository;
    }

    @Transactional
    public String createCase(String caseType,
                             String customerName) {

        String sequenceName;

        if ("PO".equalsIgnoreCase(caseType)) {
            sequenceName = "PO";
        } else if ("DD".equalsIgnoreCase(caseType)) {
            sequenceName = "DD";
        } else {
            throw new IllegalArgumentException(
                    "Invalid case type"
            );
        }

        String caseId =
                caseRepository.generateCaseId(sequenceName);

        caseRepository.saveCase(
                caseId,
                caseType,
                customerName
        );

        return caseId;
    }
}