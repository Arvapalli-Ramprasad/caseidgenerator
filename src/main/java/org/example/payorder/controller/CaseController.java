package org.example.payorder.controller;

import org.example.payorder.service.CaseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cases")
public class CaseController {

    private final CaseService caseService;

    public CaseController(CaseService caseService) {
        this.caseService = caseService;
    }

    @PostMapping("/create")
    public ResponseEntity<String> createCase(
            @RequestParam String caseType,
            @RequestParam String customerName) {

        String caseId =
                caseService.createCase(caseType, customerName);

        return ResponseEntity.ok(caseId);
    }
}