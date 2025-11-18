package com.amex.identityops.prr.service;

import com.amex.identityops.prr.model.PRR;
import com.amex.identityops.prr.repository.PRRRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PRRService {
    private static final Logger logger = LoggerFactory.getLogger(PRRService.class);

    @Autowired
    private PRRRepository prrRepository;


    public List<PRR> getAllPRRs() {
        logger.info("Fetching all PRRs");
        return prrRepository.findAll();
    }

    public PRR getPRRByAimId(String aimId) {
        logger.info("Fetching PRR with aimId: {}", aimId);
        return prrRepository.findByAimId(aimId).orElse(null);
    }

    public Object createPRR(PRR prr) {
        logger.info("Creating PRR: {}", prr);
        Optional<PRR> existingPRR = prrRepository.findByAimId(prr.getAimId());
        if (existingPRR.isPresent()) {
            String msg = "PRR with AIM ID " + prr.getAimId() + " already exists.";
            logger.warn(msg);
            return msg;
        }

        // Ensure the ID is null so MongoDB generates a new _id
        prr.setId(null);

        // Set default values for new fields if not provided
        if (prr.getApprovalStatus() == null) {
            PRR.ApprovalStatus approvalStatus = new PRR.ApprovalStatus();
            approvalStatus.setStatus(PRR.ApprovalStatus.StatusEnum.SUBMITTED);
            PRR.ApprovalStatus.UpdatedBy updatedBy = new PRR.ApprovalStatus.UpdatedBy();
            updatedBy.setName("System");
            updatedBy.setEmailId("system@example.com");
            approvalStatus.setUpdatedBy(updatedBy);
            prr.setApprovalStatus(approvalStatus);
        }

        if (prr.getCustomFields() == null) {
            prr.setCustomFields(Map.of()); // Default to an empty map
        }

        prrRepository.save(prr);
        String successMsg = "PRR created successfully with AIM ID: " + prr.getAimId();
        logger.info(successMsg);
        return successMsg;
    }

    public PRR updatePRR(String aimId, PRR updatedPRR) {
        logger.info("Updating PRR with aimId: {}", aimId);
        Optional<PRR> existingPRR = prrRepository.findByAimId(aimId);
        if (existingPRR.isPresent()) {
            PRR prr = existingPRR.get();

            // Preserve the original ID and AIM ID
            updatedPRR.setId(prr.getId());
            updatedPRR.setAimId(prr.getAimId());

            // Update all fields, including the new ones
            prr.setBasicInformation(updatedPRR.getBasicInformation());
            prr.setFeatureAndDesignDetails(updatedPRR.getFeatureAndDesignDetails());
            prr.setPlatformConfiguration(updatedPRR.getPlatformConfiguration());
            prr.setDeploymentAndGTMConfiguration(updatedPRR.getDeploymentAndGTMConfiguration());
            prr.setObservabilityAndMonitoring(updatedPRR.getObservabilityAndMonitoring());
            prr.setTestingReadiness(updatedPRR.getTestingReadiness());
            prr.setOnboardingAndIntegrations(updatedPRR.getOnboardingAndIntegrations());
            prr.setDocumentation(updatedPRR.getDocumentation());
            prr.setApprovalsAndSignOff(updatedPRR.getApprovalsAndSignOff());
            prr.setApprovalStatus(updatedPRR.getApprovalStatus());
            prr.setCustomFields(updatedPRR.getCustomFields());

            logger.info("PRR updated successfully for aimId: {}", aimId);
            return prrRepository.save(prr);
        }
        logger.warn("PRR not found for aimId: {}", aimId);
        return null;
    }

    public String deletePRR(String aimId) {
        logger.info("Deleting PRR with aimId: {}", aimId);
        Optional<PRR> existingPRR = prrRepository.findByAimId(aimId);
        if (existingPRR.isPresent()) {
            prrRepository.delete(existingPRR.get());
            String successMessage = "PRR deleted successfully with aimId: " + aimId;
            logger.info(successMessage);
            return successMessage;
        } else {
            String errorMessage = "PRR not found for aimId: " + aimId;
            logger.warn(errorMessage);
            return errorMessage;
        }
    }
}