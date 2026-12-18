
package org.example.payorder.controller;

import org.example.payorder.service.CaseUpdateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cases")
public class CaseUpdateController {

    private final CaseUpdateService caseUpdateService;

    public CaseUpdateController(CaseUpdateService caseUpdateService) {
        this.caseUpdateService = caseUpdateService;
    }

    @PutMapping("/{caseId}/status")
    public ResponseEntity<String> updateCaseStatus(
            @PathVariable String caseId,
            @RequestParam String status) {

        String response = caseUpdateService.updateCaseStatus(
                caseId, status
        );

        return ResponseEntity.ok(response);
    }
}
