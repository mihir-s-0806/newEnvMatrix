package com.amex.identityops.prr.controller;

import com.amex.identityops.prr.model.PRR;
import com.amex.identityops.prr.service.PRRService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prr")
public class PRRController {
    private static final Logger logger = LoggerFactory.getLogger(PRRController.class);

    @Autowired
    private PRRService prrService;

    @GetMapping
    public ResponseEntity<List<PRR>> getAllPRRs() {
        logger.info("Fetching all PRRs");
        List<PRR> prrs = prrService.getAllPRRs();
        return ResponseEntity.ok(prrs);
    }

    @GetMapping("/{aimId}")
    public ResponseEntity<Object> getPRRByAimId(@PathVariable String aimId) {
        logger.info("Fetching PRR with aimId: {}", aimId);
        PRR prr = prrService.getPRRByAimId(aimId);
        if (prr != null) {
            return ResponseEntity.ok(prr);
        }
        return ResponseEntity.status(404).body("PRR not found for AIM ID: " + aimId);
    }
    @GetMapping("/{aimId}/approval-status")
    public ResponseEntity<Object> getApprovalStatus(@PathVariable String aimId) {
        logger.info("Fetching approval status for aimId: {}", aimId);
        PRR prr = prrService.getPRRByAimId(aimId);
        if (prr != null && prr.getApprovalStatus() != null) {
            return ResponseEntity.ok(prr.getApprovalStatus());
        }
        return ResponseEntity.status(404).body("Approval status not found for AIM ID: " + aimId);
    }

    @GetMapping("/{aimId}/custom-fields")
    public ResponseEntity<Object> getCustomFields(@PathVariable String aimId) {
        logger.info("Fetching custom fields for aimId: {}", aimId);
        PRR prr = prrService.getPRRByAimId(aimId);
        if (prr != null && prr.getCustomFields() != null) {
            return ResponseEntity.ok(prr.getCustomFields());
        }
        return ResponseEntity.status(404).body("Custom fields not found for AIM ID: " + aimId);
    }

    @PostMapping
    public ResponseEntity<Object> createPRR(@RequestBody PRR prr) {
        logger.info("Creating PRR: {}", prr);
        Object result = prrService.createPRR(prr);
        if (result instanceof String && ((String) result).startsWith("PRR created successfully")) {
            return ResponseEntity.status(201).body(result);
        }
        return ResponseEntity.status(409).body(result);
    }

    @PutMapping("/{aimId}")
    public ResponseEntity<Object> updatePRR(@PathVariable String aimId, @RequestBody PRR updatedPRR) {
        logger.info("Updating PRR with aimId: {}", aimId);
        PRR result = prrService.updatePRR(aimId, updatedPRR);
        if (result != null) {
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.status(404).body("PRR not found for AIM ID: " + aimId);
    }

    @DeleteMapping("/{aimId}")
    public ResponseEntity<Object> deletePRR(@PathVariable String aimId) {
        logger.info("Deleting PRR with aimId: {}", aimId);
        String result = prrService.deletePRR(aimId);
        if (result.startsWith("PRR deleted successfully")) {
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.status(404).body(result);
    }
}
